export type PolicyType = 'HEALTH' | 'LIFE' | 'MOTOR' | 'HOME' | 'TRAVEL';
export type PolicyStatus = 'ACTIVE' | 'CANCELLED' | 'EXPIRED';

export const POLICY_TYPES: PolicyType[] = ['HEALTH', 'LIFE', 'MOTOR', 'HOME', 'TRAVEL'];
export const POLICY_STATUSES: PolicyStatus[] = ['ACTIVE', 'CANCELLED', 'EXPIRED'];

export interface Policy {
  id: number;
  policyNumber: string;
  holderName: string;
  holderEmail: string;
  holderPhone: string | null;
  policyType: PolicyType;
  sumInsured: number;
  premium: number;
  startDate: string; // yyyy-MM-dd
  endDate: string;
  status: PolicyStatus;
  createdAt: string;
  updatedAt: string;
}

export interface PolicyRequest {
  holderName: string;
  holderEmail: string;
  holderPhone: string;
  policyType: PolicyType;
  sumInsured: number;
  startDate: string;
  endDate: string;
}

export interface PolicySearch {
  q: string;
  type: string;
  status: string;
  page: number;
  size: number;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PremiumQuote {
  policyType: PolicyType;
  sumInsured: number;
  premium: number;
}

export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}