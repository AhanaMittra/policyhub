import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, debounceTime, distinctUntilChanged, map, of, startWith, switchMap } from 'rxjs';
import { ApiError, POLICY_TYPES, PolicyRequest, PolicyType } from '../../../core/models/policy.model';
import { PolicyService } from '../../../core/services/policy.service';

/** Cross-field validator: end date must be after start date. */
const dateRangeValidator: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const start = group.get('startDate')?.value;
  const end = group.get('endDate')?.value;
  return start && end && end <= start ? { dateRange: true } : null;
};

function toIsoDate(d: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

const MESSAGES: Record<string, string> = {
  holderName: 'Holder name is required (max 100 characters).',
  holderEmail: 'Enter a valid email address.',
  holderPhone: 'Phone must be exactly 10 digits.',
  policyType: 'Select a policy type.',
  sumInsured: 'Sum insured must be at least ₹10,000.',
  startDate: 'Start date is required.',
  endDate: 'End date is required.',
};

@Component({
  selector: 'app-policy-form',
  imports: [ReactiveFormsModule, RouterLink, CurrencyPipe],
  templateUrl: './policy-form.component.html',
})
export class PolicyFormComponent implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly policyService = inject(PolicyService);
  private readonly destroyRef = inject(DestroyRef);

  readonly types = POLICY_TYPES;
  readonly premium = signal<number | null>(null);
  readonly saving = signal(false);
  readonly serverErrors = signal<Record<string, string>>({});
  policyId: number | null = null;

  readonly form = this.fb.group(
    {
      holderName: ['', [Validators.required, Validators.maxLength(100)]],
      holderEmail: ['', [Validators.required, Validators.email]],
      holderPhone: ['', [Validators.pattern(/^\d{10}$/)]],
      policyType: ['HEALTH' as PolicyType, Validators.required],
      sumInsured: [500000, [Validators.required, Validators.min(10000)]],
      startDate: ['', Validators.required],
      endDate: ['', Validators.required],
    },
    { validators: dateRangeValidator }
  );

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.policyId = Number(id);
      this.policyService.getById(this.policyId).subscribe((p) =>
        this.form.patchValue({
          holderName: p.holderName,
          holderEmail: p.holderEmail,
          holderPhone: p.holderPhone ?? '',
          policyType: p.policyType,
          sumInsured: p.sumInsured,
          startDate: p.startDate,
          endDate: p.endDate,
        })
      );
    } else {
      const today = new Date();
      const nextYear = new Date(today);
      nextYear.setFullYear(today.getFullYear() + 1);
      this.form.patchValue({ startDate: toIsoDate(today), endDate: toIsoDate(nextYear) });
    }
    this.watchPremium();
  }

  /** Live premium preview: re-quote when type or sum insured changes (debounced). */
  private watchPremium(): void {
    this.form.valueChanges
      .pipe(
        startWith(null),
        map(() => this.form.getRawValue()),
        map((v) => ({ type: v.policyType, sum: Number(v.sumInsured) })),
        distinctUntilChanged((a, b) => a.type === b.type && a.sum === b.sum),
        debounceTime(400),
        switchMap(({ type, sum }) =>
          sum >= 10000
            ? this.policyService.quote(type, sum).pipe(
                map((q) => q.premium),
                catchError(() => of(null))
              )
            : of(null)
        ),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((p) => this.premium.set(p));
  }

  /** Server error for the field if there is one, otherwise the client-side message once touched. */
  errorFor(field: string): string | null {
    const server = this.serverErrors()[field];
    if (server) return server;
    const control = this.form.get(field);
    if (control && control.invalid && (control.touched || control.dirty)) {
      return MESSAGES[field] ?? 'Invalid value.';
    }
    return null;
  }

  get dateRangeError(): boolean {
    return !!this.form.errors?.['dateRange'] && this.form.controls.endDate.touched;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.serverErrors.set({});
    const request: PolicyRequest = this.form.getRawValue();
    const call = this.policyId
      ? this.policyService.update(this.policyId, request)
      : this.policyService.create(request);

    call.subscribe({
      next: (p) => this.router.navigate(['/policies', p.id]),
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.serverErrors.set((err.error as ApiError | null)?.fieldErrors ?? {});
      },
    });
  }
}