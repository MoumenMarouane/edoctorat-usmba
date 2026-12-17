import { useMemo, useSyncExternalStore } from 'react';
import { apiRequest } from './api';
import {
  clearAuth,
  getAuthSnapshot,
  hasAuthTokens,
  saveSession,
  subscribeToAuth,
} from './session';

export { clearAuth, getAuthSnapshot, hasAuthTokens, subscribeToAuth };

export const ROLE_GROUPS = {
  candidat: ['candidat'],
  professeur: ['professeur'],
  labo: ['directeur_labo'],
  ced: ['directeur_ced'],
  pole: ['directeur_pole'],
  scolarite: ['directeur_scolarite', 'scolarite'],
} as const;

export type AppRole = keyof typeof ROLE_GROUPS;

export interface UserInfo {
  nom: string;
  prenom: string;
  email: string;
  pathPhoto?: string | null;
  groups: string[];
  misc?: Record<string, unknown>;
}

interface TokenResponse {
  access: string;
  refresh: string;
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function userFromUnknown(value: unknown): UserInfo | undefined {
  if (
    !isRecord(value)
    || typeof value.email !== 'string'
    || !value.email.trim()
    || !Array.isArray(value.groups)
    || !value.groups.every((group) => typeof group === 'string')
    || value.is_active === false
    || value.isActive === false
  ) {
    return undefined;
  }

  return {
    nom: typeof value.nom === 'string' ? value.nom : '',
    prenom: typeof value.prenom === 'string' ? value.prenom : '',
    email: value.email,
    pathPhoto: typeof value.pathPhoto === 'string' ? value.pathPhoto : null,
    groups: value.groups,
    misc: isRecord(value.misc) ? value.misc : undefined,
  };
}

function readTokenResponse(value: unknown): TokenResponse {
  if (
    !isRecord(value)
    || typeof value.access !== 'string'
    || !value.access
    || typeof value.refresh !== 'string'
    || !value.refresh
  ) {
    throw new Error('Le serveur a renvoyé une réponse de connexion invalide.');
  }

  return { access: value.access, refresh: value.refresh };
}

export function getCurrentUser(): UserInfo | undefined {
  const serializedUser = getAuthSnapshot();
  if (!serializedUser) return undefined;

  try {
    const user = userFromUnknown(JSON.parse(serializedUser));
    if (user) return user;
  } catch {
    // Discard malformed local session data and require a fresh sign-in.
  }

  clearAuth();
  return undefined;
}

export function useCurrentUser(): UserInfo | undefined {
  const snapshot = useSyncExternalStore(subscribeToAuth, getAuthSnapshot, () => null);
  return useMemo(() => {
    if (!snapshot) return undefined;
    try {
      return userFromUnknown(JSON.parse(snapshot));
    } catch {
      return undefined;
    }
  }, [snapshot]);
}

function normalizeGroup(group: string): string {
  return group.trim().toLocaleLowerCase().replace(/^role_/, '');
}

export function userHasRole(user: UserInfo | undefined, role: AppRole): boolean {
  if (!user) return false;
  const actualGroups = new Set(user.groups.map(normalizeGroup));
  return ROLE_GROUPS[role].some((group) => actualGroups.has(normalizeGroup(group)));
}

export async function loginCandidate(email: string, password: string): Promise<UserInfo> {
  clearAuth();
  const rawTokens: unknown = await apiRequest('/api/public/auth/candidat/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });
  const tokens = readTokenResponse(rawTokens);

  try {
    const rawUser: unknown = await apiRequest('/api/get-user-info/', {
      headers: { Authorization: `Bearer ${tokens.access}` },
    });
    const user = userFromUnknown(rawUser);
    if (!user) throw new Error('Le serveur n’a pas renvoyé un profil utilisateur valide.');
    saveSession(tokens, user);
    return user;
  } catch (error) {
    clearAuth();
    throw error;
  }
}

export async function loginWithGoogle(idToken: string): Promise<UserInfo> {
  clearAuth();
  const endpoint = import.meta.env.VITE_STAFF_GOOGLE_AUTH_ENDPOINT ?? '/api/public/auth/google';
  const rawResponse: unknown = await apiRequest(endpoint, {
    method: 'POST',
    body: JSON.stringify({ token: idToken }),
  }, { skipAuthentication: true });
  const tokens = readTokenResponse(rawResponse);

  try {
    const rawUser: unknown = await apiRequest('/api/get-user-info/', {
      headers: { Authorization: `Bearer ${tokens.access}` },
    });
    const user = userFromUnknown(rawUser);
    if (!user) throw new Error('Le serveur n’a pas confirmé le profil et les rôles de ce compte.');
    saveSession(tokens, user);
    return user;
  } catch (error) {
    clearAuth();
    throw error;
  }
}

export async function verifyCurrentUser(): Promise<UserInfo> {
  if (!hasAuthTokens()) {
    throw new Error('Votre session a expiré. Veuillez vous reconnecter.');
  }

  const rawUser: unknown = await apiRequest('/api/get-user-info/');
  const user = userFromUnknown(rawUser);
  if (!user) {
    clearAuth();
    throw new Error('Le serveur n’a pas confirmé votre identité.');
  }

  localStorage.setItem('uinfo', JSON.stringify(user));
  return user;
}

export function logout(): void {
  clearAuth();
}
