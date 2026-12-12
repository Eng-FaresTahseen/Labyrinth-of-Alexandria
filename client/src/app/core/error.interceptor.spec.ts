import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ErrorBody } from '../models';
import { errorInterceptor } from './error.interceptor';

describe('errorInterceptor', () => {
  let client: HttpClient;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function serverBody(status: number, error: string, message: string): ErrorBody {
    return {
      timestamp: '2026-01-01T00:00:00Z',
      status,
      error,
      message,
      path: '/api/games/g1/moves',
    };
  }

  it('passes a 400 ErrorBody through with status and message', () => {
    const body = serverBody(400, 'Bad Request', 'Cannot move into a wall');
    let caught: ErrorBody | undefined;
    client.get('/api/x').subscribe({ error: (e: ErrorBody) => (caught = e) });
    http.expectOne('/api/x').flush(body, { status: 400, statusText: 'Bad Request' });
    expect(caught).toEqual(body);
  });

  it('passes a 409 ErrorBody through with status and message', () => {
    const body = serverBody(409, 'Conflict', 'Game is already finished');
    let caught: ErrorBody | undefined;
    client.get('/api/x').subscribe({ error: (e: ErrorBody) => (caught = e) });
    http.expectOne('/api/x').flush(body, { status: 409, statusText: 'Conflict' });
    expect(caught?.status).toBe(409);
    expect(caught?.message).toBe('Game is already finished');
  });

  it('turns a network error into a useful ErrorBody with status 0', () => {
    let caught: ErrorBody | undefined;
    client.get('/api/x').subscribe({ error: (e: ErrorBody) => (caught = e) });
    http.expectOne('/api/x').error(new ProgressEvent('error'));
    expect(caught?.status).toBe(0);
    expect(caught?.message).toContain('Cannot reach the server');
    expect(caught?.path).toContain('/api/x');
  });

  it('turns an unstructured error body into a fallback ErrorBody keeping the status', () => {
    let caught: ErrorBody | undefined;
    client.get('/api/x').subscribe({ error: (e: ErrorBody) => (caught = e) });
    http
      .expectOne('/api/x')
      .flush('<html>boom</html>', { status: 500, statusText: 'Server Error' });
    expect(caught?.status).toBe(500);
    expect(caught?.message).toContain('500');
    expect(typeof caught?.timestamp).toBe('string');
  });

  it('does not retry: exactly one request is made', () => {
    client.get('/api/x').subscribe({ error: () => undefined });
    http.expectOne('/api/x').flush(serverBody(404, 'Not Found', 'No game'), {
      status: 404,
      statusText: 'Not Found',
    });
    http.expectNone('/api/x'); // verify() in afterEach also checks this
  });
});
