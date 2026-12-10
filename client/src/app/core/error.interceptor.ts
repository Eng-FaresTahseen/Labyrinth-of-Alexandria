import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ErrorBody } from '../models';

/** True when the server body already has the ErrorBody shape. */
function isErrorBody(value: unknown): value is ErrorBody {
  if (typeof value !== 'object' || value === null) return false;
  const v = value as Record<string, unknown>;
  return (
    typeof v['timestamp'] === 'string' &&
    typeof v['status'] === 'number' &&
    typeof v['error'] === 'string' &&
    typeof v['message'] === 'string' &&
    typeof v['path'] === 'string'
  );
}

function fallbackMessage(status: number): string {
  return status === 0
    ? 'Cannot reach the server. Check that it is running on port 8080.'
    : `Request failed with status ${status}.`;
}

function toErrorBody(err: HttpErrorResponse, requestUrl: string): ErrorBody {
  if (isErrorBody(err.error)) return err.error;
  return {
    timestamp: new Date().toISOString(),
    status: err.status,
    error: err.statusText || (err.status === 0 ? 'Network Error' : 'Error'),
    message: fallbackMessage(err.status),
    path: err.url ?? requestUrl,
  };
}

/**
 * Turns every HTTP error into an ErrorBody and rethrows it.
 * Status and message are kept. No retry, no swallowing: the store decides what to show.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse) {
        return throwError(() => toErrorBody(err, req.url));
      }
      return throwError(
        () =>
          ({
            timestamp: new Date().toISOString(),
            status: 0,
            error: 'Unknown Error',
            message: 'Unexpected error while calling the server.',
            path: req.url,
          }) satisfies ErrorBody,
      );
    }),
  );
