import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ApiError } from '../models/policy.model';
import { NotificationService } from '../services/notification.service';

/** Shows the backend's ErrorResponse message as a toast, then re-throws so components can react too. */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      const apiError = typeof err.error === 'object' ? (err.error as ApiError | null) : null;
      const message =
        apiError?.message ??
        (err.status === 0 || err.status >= 500
          ? 'Cannot reach the server. Is the backend running on port 8080?'
          : `Request failed (${err.status})`);
      notifications.show(message);
      return throwError(() => err);
    })
  );
};