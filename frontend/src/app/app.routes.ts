import { Routes } from '@angular/router';
import { PolicyListComponent } from './features/policies/policy-list/policy-list.component';
import { PolicyFormComponent } from './features/policies/policy-form/policy-form.component';
import { PolicyDetailComponent } from './features/policies/policy-detail/policy-detail.component';

export const routes: Routes = [
  { path: '', redirectTo: 'policies', pathMatch: 'full' },
  { path: 'policies', component: PolicyListComponent, title: 'Policies | PolicyHub' },
  { path: 'policies/new', component: PolicyFormComponent, title: 'New policy | PolicyHub' },
  { path: 'policies/:id', component: PolicyDetailComponent, title: 'Policy | PolicyHub' },
  { path: 'policies/:id/edit', component: PolicyFormComponent, title: 'Edit policy | PolicyHub' },
  { path: '**', redirectTo: 'policies' },
];