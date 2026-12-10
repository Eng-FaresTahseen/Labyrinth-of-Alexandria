import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ErrorBody } from '../models';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {

  return next(req).pipe(
    catchError((err: unknown) => {

      if (!(err instanceof HttpErrorResponse)) {
        return throwError(() => err);
      }

      const body = err.error as Partial<ErrorBody> | null;

      const normalizedError: ErrorBody = {
        timestamp: body?.timestamp ?? new Date().toISOString(),
        status: err.status,
        error: body?.error ?? err.statusText ?? 'HTTP Error',
        message: body?.message ?? (
          err.status === 0
            ? 'Cannot reach the server. Is the backend running on port 8080?'
            : err.message
        ),
        path: body?.path ?? req.urlWithParams
      };

      return throwError(() => normalizedError);
    })
  );
};
