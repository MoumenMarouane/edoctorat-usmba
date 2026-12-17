import type { UserInfo } from './auth';

const ACCESS_TOKEN_KEY = 'tk';
const REFRESH_TOKEN_KEY = 'rtk';
const USER_INFO_KEY = 'uinfo';
const TOKEN_INSERTED_AT_KEY = 'tkdt';

const listeners = new Set<() => void>();
let refreshInProgress: Promise<string> | undefined;

function notifyAuthChanged(): void {
  listeners.forEach((listener) => listener());
}

export function subscribeToAuth(listener: () => void): () => void {
  listeners.add(listener);
  window.addEventListener('storage', listener);
  return () => {
    listeners.delete(listener);
    window.removeEventListener('storage', listener);
  };
}

export function getAuthSnapshot(): string | null {
  return localStorage.getItem(USER_INFO_KEY);
}

export function saveSession(tokens: { access: string; refresh: string }, user: UserInfo): void {
  localStorage.setItem(ACCESS_TOKEN_KEY, tokens.access);
  localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refresh);
  localStorage.setItem(TOKEN_INSERTED_AT_KEY, new Date().toISOString());
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(user));
  notifyAuthChanged();
}

export function clearAuth(): void {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
  localStorage.removeItem(USER_INFO_KEY);
  localStorage.removeItem(TOKEN_INSERTED_AT_KEY);
  notifyAuthChanged();
}

export function hasAuthTokens(): boolean {
  return Boolean(localStorage.getItem(ACCESS_TOKEN_KEY) && localStorage.getItem(REFRESH_TOKEN_KEY));
}

function readJwtExpiry(token: string): number | undefined {
  try {
    const payload = token.split('.')[1];
    if (!payload) return undefined;
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const binary = atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '='));
    const bytes = Uint8Array.from(binary, (character) => character.charCodeAt(0));
    const decoded = new TextDecoder().decode(bytes);
    const claims: unknown = JSON.parse(decoded);
    if (typeof claims !== 'object' || claims === null || !('exp' in claims)) return undefined;
    const expiresAt = (claims as { exp?: unknown }).exp;
    return typeof expiresAt === 'number' ? expiresAt : undefined;
  } catch {
    return undefined;
  }
}

export async function refreshAccessToken(): Promise<string> {
  if (refreshInProgress) return refreshInProgress;

  const refresh = localStorage.getItem(REFRESH_TOKEN_KEY);
  if (!refresh) {
    clearAuth();
    throw new Error('Votre session a expiré. Veuillez vous reconnecter.');
  }

  refreshInProgress = (async () => {
    let response: Response;
    try {
      response = await fetch(`${import.meta.env.VITE_API_URL ?? 'http://localhost:8080'}/api/token/refresh/`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refresh }),
      });
    } catch {
      throw new Error('Impossible de vérifier votre session. Vérifiez votre connexion puis réessayez.');
    }

    const responseText = await response.text();
    let payload: unknown;
    try {
      payload = responseText ? JSON.parse(responseText) : undefined;
    } catch {
      throw new Error('Le serveur a renvoyé une réponse de session illisible.');
    }

    if (!response.ok) {
      if (response.status === 401 || response.status === 400) clearAuth();
      throw new Error(
        response.status === 401 || response.status === 400
          ? 'Votre session a expiré. Veuillez vous reconnecter.'
          : 'La session n’a pas pu être renouvelée. Réessayez.',
      );
    }

    if (typeof payload !== 'object' || payload === null || !('access' in payload)) {
      clearAuth();
      throw new Error('Le serveur n’a pas renvoyé de jeton de session valide.');
    }

    const responseTokens = payload as { access?: unknown; refresh?: unknown };
    if (typeof responseTokens.access !== 'string' || !responseTokens.access) {
      clearAuth();
      throw new Error('Le serveur n’a pas renvoyé de jeton de session valide.');
    }

    localStorage.setItem(ACCESS_TOKEN_KEY, responseTokens.access);
    if (typeof responseTokens.refresh === 'string' && responseTokens.refresh) {
      localStorage.setItem(REFRESH_TOKEN_KEY, responseTokens.refresh);
    }
    localStorage.setItem(TOKEN_INSERTED_AT_KEY, new Date().toISOString());
    return responseTokens.access;
  })().finally(() => {
    refreshInProgress = undefined;
  });

  return refreshInProgress;
}

export async function getAccessToken(): Promise<string | undefined> {
  const accessToken = localStorage.getItem(ACCESS_TOKEN_KEY) ?? undefined;
  if (!accessToken) return undefined;

  const expiresAt = readJwtExpiry(accessToken);
  if (expiresAt !== undefined && expiresAt * 1000 <= Date.now() + 30_000) {
    return refreshAccessToken();
  }
  return accessToken;
}
