import { clearAuth, getAccessToken, hasAuthTokens, refreshAccessToken } from './session';

const apiBaseUrl = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

function messageFromPayload(payload: unknown): string | undefined {
  if (typeof payload === 'string') return payload;
  if (!payload || typeof payload !== 'object') return undefined;

  const record = payload as Record<string, unknown>;
  if (typeof record.error === 'string') return record.error;
  if (typeof record.detail === 'string') return record.detail;
  if (typeof record.message === 'string') return record.message;
  if (Array.isArray(record.non_field_errors)) {
    return record.non_field_errors.filter((item): item is string => typeof item === 'string').join(' ');
  }

  return undefined;
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
  requestOptions: { skipAuthentication?: boolean } = {},
): Promise<T> {
  const headers = new Headers(options.headers);
  if (options.body && !(options.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  const isPublicAuthRequest = requestOptions.skipAuthentication || [
    '/api/public/auth/',
    '/api/token/',
    '/api/token/refresh/',
    '/api/verify-is-prof/',
    '/api/login_scolarite/',
    '/api/confirm-email/',
    '/api/verify-token/',
    '/api/register/',
    '/api/request-password-reset/',
    '/api/perform-password-reset/',
  ].some((prefix) => path.startsWith(prefix));

  if (!isPublicAuthRequest) {
    const accessToken = await getAccessToken();
    if (accessToken && !headers.has('Authorization')) {
      headers.set('Authorization', `Bearer ${accessToken}`);
    }
  }

  const request = () => fetch(`${apiBaseUrl}${path}`, {
    ...options,
    headers,
  });

  let response: Response;
  try {
    response = await request();
  } catch {
    throw new ApiError('Impossible de joindre le serveur. Vérifiez votre connexion puis réessayez.', 0);
  }

  if (response.status === 401 && !isPublicAuthRequest) {
    if (hasAuthTokens()) {
      const refreshedToken = await refreshAccessToken();
      headers.set('Authorization', `Bearer ${refreshedToken}`);
      try {
        response = await request();
      } catch {
        throw new ApiError('Impossible de joindre le serveur. Vérifiez votre connexion puis réessayez.', 0);
      }
      if (response.status === 401) clearAuth();
    } else {
      clearAuth();
    }
  }

  const responseText = await response.text();
  let payload: unknown;
  try {
    payload = responseText ? JSON.parse(responseText) : undefined;
  } catch {
    throw new ApiError('Le serveur a renvoyé une réponse illisible.', response.status);
  }

  if (!response.ok) {
    throw new ApiError(
      messageFromPayload(payload) ?? `La requête a échoué (${response.status}).`,
      response.status,
    );
  }

  return payload as T;
}

export interface ApiList<T> {
  results: T[];
}

export interface CalendarEntry {
  action: string;
  dateDebut: string;
  dateFin: string;
  pour: string;
}

export interface DoctoralProgram {
  id?: number;
  titre: string;
  initiale?: string;
}

export interface Laboratory {
  id?: number;
  nom: string;
  etablissementId: string;
}
