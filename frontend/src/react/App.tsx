import { GoogleOAuthProvider } from '@react-oauth/google';
import { useEffect, useState, useSyncExternalStore } from 'react';
import { BrowserRouter, Link, Navigate, Outlet, Route, Routes, useLocation } from 'react-router-dom';
import {
  getAuthSnapshot,
  hasAuthTokens,
  subscribeToAuth,
  userHasRole,
  verifyCurrentUser,
  type AppRole,
} from './auth';
import { LocaleProvider } from './i18n';
import {
  AuthPage,
  ConnectionPage,
  PasswordRecoveryPage,
  PreRegistrationPage,
  RegistrationPage,
  ResetPasswordPage,
} from './pages/AuthPages';
import { HomePage } from './pages/HomePage';
import { PortalPage } from './pages/PortalPages';
import { SiteLayout } from './components/SiteLayout';

const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID
  ?? '375949833803-th0k09f1fsascdous7gtm72emppuqd12.apps.googleusercontent.com';

function RequireRole({ role }: { role: AppRole }) {
  const authSnapshot = useSyncExternalStore(subscribeToAuth, getAuthSnapshot, () => null);
  const location = useLocation();
  const [attempt, setAttempt] = useState(0);
  const [state, setState] = useState<
    { status: 'checking' }
    | { status: 'allowed' }
    | { status: 'signed-out' }
    | { status: 'forbidden' }
    | { status: 'error'; message: string }
  >({ status: 'checking' });

  useEffect(() => {
    let active = true;
    if (!authSnapshot || !hasAuthTokens()) {
      setState({ status: 'signed-out' });
      return () => { active = false; };
    }

    setState({ status: 'checking' });
    verifyCurrentUser()
      .then((user) => {
        if (active) setState({ status: userHasRole(user, role) ? 'allowed' : 'forbidden' });
      })
      .catch((cause: unknown) => {
        if (!active) return;
        if (!hasAuthTokens()) {
          setState({ status: 'signed-out' });
          return;
        }
        setState({
          status: 'error',
          message: cause instanceof Error ? cause.message : 'La session n’a pas pu être vérifiée.',
        });
      });

    return () => { active = false; };
  }, [attempt, authSnapshot, role]);

  if (state.status === 'signed-out') {
    return <Navigate to={role === 'candidat' ? '/home/candidat/login' : '/home/connexion'} replace state={{ from: location.pathname }} />;
  }
  if (state.status === 'forbidden') {
    return (
      <main className="portal-placeholder section-wrap" role="alert">
        <span className="eyebrow">403 · ACCÈS REFUSÉ</span>
        <h1>Ce profil n’a pas accès à cet espace.</h1>
        <p>Votre connexion est valide, mais le serveur ne vous a pas accordé le rôle nécessaire.</p>
        <Link className="button button-primary" to="/home/connexion">Choisir un autre espace</Link>
      </main>
    );
  }
  if (state.status === 'checking') {
    return <main className="portal-placeholder section-wrap" role="status"><p>Vérification de vos accès…</p></main>;
  }
  if (state.status === 'error') {
    return (
      <main className="portal-placeholder section-wrap" role="alert">
        <span className="eyebrow">SESSION NON VÉRIFIÉE</span>
        <h1>Impossible de confirmer votre accès.</h1>
        <p>{state.message}</p>
        <button className="button button-primary" onClick={() => setAttempt((current) => current + 1)} type="button">Réessayer</button>
        <Link className="underlined-link" to="/home/connexion">Retour à la connexion</Link>
      </main>
    );
  }
  return <Outlet />;
}

function InterimPortal() {
  return (
    <main className="portal-placeholder section-wrap">
      <span className="eyebrow">E-DOCTORAT · USMBA</span>
      <h1>Votre espace sécurisé</h1>
      <p>Votre connexion est active. Les fonctionnalités de cet espace sont en cours de migration vers React.</p>
      <a className="button button-primary" href="/home/infos">Retour à l’accueil</a>
    </main>
  );
}

function NotFound() {
  return (
    <main className="not-found section-wrap">
      <span className="eyebrow">404 · PAGE INTROUVABLE</span>
      <h1>Cette page n’existe pas.</h1>
      <a className="button button-primary" href="/home/infos">Retour à l’accueil</a>
    </main>
  );
}

export function App() {
  return (
    <LocaleProvider>
      <GoogleOAuthProvider clientId={googleClientId}>
        <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
          <Routes>
            <Route element={<SiteLayout />}>
              <Route index element={<Navigate to="/home/infos" replace />} />
              <Route path="/home" element={<Navigate to="/home/infos" replace />} />
              <Route path="/home/infos" element={<HomePage />} />
              <Route path="/home/description" element={<HomePage showDescription />} />
              <Route path="/home/connexion" element={<ConnectionPage />} />
              <Route path="/home/:role/login" element={<AuthPage />} />
              <Route path="/home/candidat/pre-register" element={<PreRegistrationPage />} />
              <Route path="/home/candidat/register" element={<RegistrationPage />} />
              <Route path="/home/candidat/recover_password" element={<PasswordRecoveryPage />} />
              <Route path="/home/candidat/perform-reset" element={<ResetPasswordPage />} />
              <Route path="/candidat/*" element={<RequireRole role="candidat" />}>
                <Route index element={<PortalPage role="candidat" />} />
                <Route path="*" element={<PortalPage role="candidat" />} />
              </Route>
              <Route path="/scolarite/*" element={<RequireRole role="scolarite" />}>
                <Route index element={<InterimPortal />} />
                <Route path="*" element={<InterimPortal />} />
              </Route>
              <Route path="/professeur/*" element={<RequireRole role="professeur" />}>
                <Route index element={<PortalPage role="professeur" />} />
                <Route path="*" element={<PortalPage role="professeur" />} />
              </Route>
              <Route path="/ced/*" element={<RequireRole role="ced" />}>
                <Route index element={<InterimPortal />} />
                <Route path="*" element={<InterimPortal />} />
              </Route>
              <Route path="/labo/*" element={<RequireRole role="labo" />}>
                <Route index element={<PortalPage role="labo" />} />
                <Route path="*" element={<PortalPage role="labo" />} />
              </Route>
              <Route path="/pole/*" element={<RequireRole role="pole" />}>
                <Route index element={<PortalPage role="pole" />} />
                <Route path="*" element={<PortalPage role="pole" />} />
              </Route>
              <Route path="*" element={<NotFound />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </GoogleOAuthProvider>
    </LocaleProvider>
  );
}
