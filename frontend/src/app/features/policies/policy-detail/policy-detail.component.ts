import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Policy } from '../../../core/models/policy.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PolicyService } from '../../../core/services/policy.service';

@Component({
  selector: 'app-policy-detail',
  imports: [RouterLink, CurrencyPipe, DatePipe],
  templateUrl: './policy-detail.component.html',
})
export class PolicyDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly policyService = inject(PolicyService);
  private readonly notifications = inject(NotificationService);

  readonly policy = signal<Policy | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.policyService.getById(id).subscribe({
      next: (p) => this.policy.set(p),
      error: () => this.router.navigate(['/policies']),
    });
  }

  cancelPolicy(p: Policy): void {
    if (!confirm(`Cancel policy ${p.policyNumber}?`)) return;
    this.policyService.cancel(p.id).subscribe((updated) => {
      this.policy.set(updated);
      this.notifications.show(`Policy ${updated.policyNumber} cancelled`);
    });
  }

  deletePolicy(p: Policy): void {
    if (!confirm(`Delete policy ${p.policyNumber}? This cannot be undone.`)) return;
    this.policyService.delete(p.id).subscribe(() => {
      this.notifications.show(`Policy ${p.policyNumber} deleted`);
      this.router.navigate(['/policies']);
    });
  }
}