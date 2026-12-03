import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  PageResponse,
  Policy,
  PolicyRequest,
  PolicySearch,
  PolicyType,
  PremiumQuote,
} from '../models/policy.model';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/policies';

  search(filters: PolicySearch): Observable<PageResponse<Policy>> {
    let params = new HttpParams()
      .set('page', filters.page)
      .set('size', filters.size)
      .set('sort', 'createdAt,desc');
    if (filters.q.trim()) params = params.set('q', filters.q.trim());
    if (filters.type) params = params.set('type', filters.type);
    if (filters.status) params = params.set('status', filters.status);
    return this.http.get<PageResponse<Policy>>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Policy> {
    return this.http.get<Policy>(`${this.baseUrl}/${id}`);
  }

  create(request: PolicyRequest): Observable<Policy> {
    return this.http.post<Policy>(this.baseUrl, request);
  }

  update(id: number, request: PolicyRequest): Observable<Policy> {
    return this.http.put<Policy>(`${this.baseUrl}/${id}`, request);
  }

  cancel(id: number): Observable<Policy> {
    return this.http.patch<Policy>(`${this.baseUrl}/${id}/cancel`, {});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  quote(type: PolicyType, sumInsured: number): Observable<PremiumQuote> {
    const params = new HttpParams().set('type', type).set('sumInsured', sumInsured);
    return this.http.get<PremiumQuote>(`${this.baseUrl}/premium-quote`, { params });
  }
}