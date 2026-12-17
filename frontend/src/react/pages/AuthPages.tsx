import { GoogleLogin, type CredentialResponse } from '@react-oauth/google';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  FileCheck2,
  LockKeyhole,
  Mail,
  UserRound,
} from 'lucide-react';
import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react';
import { Link, Navigate, useLocation, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { apiRequest } from '../api';
import { clearAuth, loginCandidate, loginWithGoogle, userHasRole, type AppRole } from '../auth';
import { useLocale } from '../i18n';

interface LoginRole {
  role: AppRole;
  label: string;
  description: string;
  path: string;
  google: boolean;
}

const roles: Record<string, LoginRole> = {
  candidat: {
    role: 'candidat',
    label: 'Candidat / Doctorant',
    description: 'Candidature, dossier et suivi de parcours doctoral.',
    path: '/candidat',
    google: false,
  },
  scolarite: {
    role: 'scolarite',
    label: 'Scolarité',
    description: 'Gestion des dossiers et inscriptions.',
    path: '/scolarite',
    google: true,
  },
  professeur: {
    role: 'professeur',
    label: 'Professeur',
    description: 'Sujets, candidatures et commissions.',
    path: '/professeur',
    google: true,
  },
  ced: {
    role: 'ced',
    label: 'Direction du CED',
    description: 'Suivi des sujets, candidats et résultats.',
    path: '/ced',
    google: true,
  },
  labo: {
    role: 'labo',
    label: 'Direction de laboratoire',
    description: 'Gestion des sujets et des commissions du laboratoire.',
    path: '/labo',
    google: true,
  },
  pole: {
    role: 'pole',
    label: 'Direction du pôle',
    description: 'Coordination des candidatures et du calendrier doctoral.',
    path: '/pole',
    google: true,
  },
};

function RoleIcon({ role }: { role: string }) {
  return role === 'candidat' ? <GraduationMark /> : <UserRound size={20} />;
}

function GraduationMark() {
  return <FileCheck2 size={20} />;
}

export function ConnectionPage() {
  const { t } = useLocale();
  return (
    <main className="auth-page">
      <div className="auth-container">
        <div className="auth-heading">
          <span className="eyebrow"><LockKeyhole size={15} /> Accès sécurisé</span>
          <h1>Bienvenue dans<br /><em>votre espace.</em></h1>
          <p>Choisissez votre profil pour continuer vers les services qui vous sont destinés.</p>
        </div>
        <div className="role-grid">
          {Object.entries(roles).map(([key, role]) => (
            <Link className="role-card" key={key} to={`/home/${key}/login`}>
              <span className="role-card-icon"><RoleIcon role={key} /></span>
              <span className="role-card-copy"><strong>{role.label}</strong><small>{role.description}</small></span>
              <ArrowRight className="role-card-arrow" size={18} />
            </Link>
          ))}
        </div>
        <div className="auth-back-row">
          <Link className="underlined-link" to="/home/infos"><ArrowLeft size={16} /> {t('home.welcome.doctorat', 'Retour à l’accueil')}</Link>
          <span>Besoin d’un compte candidat ? <Link to="/home/candidat/pre-register">Créer un compte</Link></span>
        </div>
      </div>
    </main>
  );
}

export function AuthPage() {
  const { role: roleName = '' } = useParams();
  const role = roles[roleName];
  if (!role) return <Navigate to="/home/connexion" replace />;
  return <LoginForm role={role} roleName={roleName} />;
}

function LoginForm({ role, roleName }: { role: LoginRole; roleName: string }) {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(
    searchParams.get('registered') === '1' ? 'Votre compte a été créé. Vous pouvez maintenant vous connecter.' : '',
  );

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const user = await loginCandidate(username, password);
      if (!userHasRole(user, role.role)) {
        clearAuth();
        throw new Error('Ce compte ne dispose pas des droits pour cet espace.');
      }
      navigate(role.path, { replace: true });
    } catch (cause) {
      setError(cause instanceof Error
        ? cause.message
        : 'La connexion a échoué. Vérifiez vos identifiants puis réessayez.');
    } finally {
      setLoading(false);
    }
  }

  async function onGoogleSuccess(response: CredentialResponse) {
    if (!response.credential) {
      setError('Google n’a pas renvoyé de justificatif de connexion. Réessayez.');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const user = await loginWithGoogle(response.credential);
      if (!userHasRole(user, role.role)) {
        clearAuth();
        throw new Error('Ce compte Google n’est pas autorisé pour cet espace.');
      }
      navigate(role.path, { replace: true });
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'La vérification du compte a échoué.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-container auth-container-narrow">
        <Link className="back-link" to="/home/connexion"><ArrowLeft size={16} /> Tous les espaces</Link>
        <div className="login-card">
          <div className="login-mark"><RoleIcon role={roleName} /></div>
          <span className="eyebrow">ESPACE {role.label.toLocaleUpperCase('fr')}</span>
          <h1>Ravi de vous<br /><em>retrouver.</em></h1>
          <p className="login-intro">{role.description}</p>

          {error && <div className="form-alert form-alert-error" role="alert">{error}</div>}
          {success && <div className="form-alert form-alert-success" role="status">{success}</div>}

          {role.google ? (
            <div className="google-login">
              <p>Connectez-vous avec le compte Google professionnel associé à votre rôle.</p>
              <GoogleLogin
                onSuccess={onGoogleSuccess}
                onError={() => setError('La connexion Google a échoué. Réessayez.')}
                useOneTap={false}
                text="signin_with"
                shape="rectangular"
                width={String(Math.min(350, window.innerWidth - 80))}
              />
              {loading && <p className="form-progress" role="status">Vérification de votre compte…</p>}
            </div>
          ) : (
            <form className="auth-form" onSubmit={submit}>
              <label className="field-label" htmlFor="username">{roleName === 'candidat' ? 'Adresse e-mail' : 'Nom d’utilisateur'}</label>
              <div className="input-wrap">
                <Mail aria-hidden="true" size={18} />
                <input
                  autoComplete={roleName === 'candidat' ? 'email' : 'username'}
                  autoFocus
                  id="username"
                  name="username"
                  onChange={(event) => setUsername(event.target.value)}
                  placeholder={roleName === 'candidat' ? 'vous@exemple.ma' : 'Votre nom d’utilisateur'}
                  required
                  type={roleName === 'candidat' ? 'email' : 'text'}
                  value={username}
                />
              </div>
              <label className="field-label" htmlFor="password">Mot de passe</label>
              <div className="input-wrap">
                <LockKeyhole aria-hidden="true" size={18} />
                <input
                  autoComplete="current-password"
                  id="password"
                  name="password"
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Votre mot de passe"
                  required
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                />
                <button
                  aria-label={showPassword ? 'Masquer le mot de passe' : 'Afficher le mot de passe'}
                  className="password-toggle"
                  onClick={() => setShowPassword(!showPassword)}
                  type="button"
                >
                  {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
                </button>
              </div>
              {roleName === 'candidat' && (
                <div className="form-options">
                  <Link to="/home/candidat/recover_password">Mot de passe oublié ?</Link>
                </div>
              )}
              <button className="button button-primary submit-button" disabled={loading} type="submit">
                {loading ? 'Connexion en cours…' : 'Se connecter'} <ArrowRight size={17} />
              </button>
              {roleName === 'candidat' && (
                <p className="form-footnote">Pas encore de compte ? <Link to="/home/candidat/pre-register">Créer mon espace candidat</Link></p>
              )}
            </form>
          )}
          <div className="login-card-footer"><CheckCircle2 size={15} /> Vos données sont traitées dans un espace sécurisé.</div>
        </div>
      </div>
    </main>
  );
}

export function PreRegistrationPage() {
  const [email, setEmail] = useState('');
  const [nom, setNom] = useState('');
  const [prenom, setPrenom] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setLoading(true);
    navigate('/home/candidat/register', {
      state: { identity: { email: email.trim(), nom: nom.trim(), prenom: prenom.trim() } },
    });
  }

  return (
    <main className="auth-page">
      <div className="auth-container auth-container-narrow">
        <Link className="back-link" to="/home/infos"><ArrowLeft size={16} /> Retour à l’accueil</Link>
        <div className="login-card">
          <div className="login-mark"><FileCheck2 size={21} /></div>
          <span className="eyebrow">PREMIÈRE ÉTAPE</span>
          <h1>Créez votre espace<br /><em>candidat.</em></h1>
          <p className="login-intro">Commencez par vos coordonnées. Vous compléterez votre dossier à l’étape suivante.</p>
          {error && <div className="form-alert form-alert-error" role="alert">{error}</div>}
          <form className="auth-form" onSubmit={submit}>
            <label className="field-label" htmlFor="prenom">Prénom</label>
            <div className="input-wrap"><UserRound aria-hidden="true" size={18} /><input autoComplete="given-name" id="prenom" onChange={(event) => setPrenom(event.target.value)} required value={prenom} /></div>
            <label className="field-label" htmlFor="nom">Nom</label>
            <div className="input-wrap"><UserRound aria-hidden="true" size={18} /><input autoComplete="family-name" id="nom" onChange={(event) => setNom(event.target.value)} required value={nom} /></div>
            <label className="field-label" htmlFor="email">Adresse e-mail</label>
            <div className="input-wrap"><Mail aria-hidden="true" size={18} /><input autoComplete="email" id="email" onChange={(event) => setEmail(event.target.value)} placeholder="vous@exemple.ma" required type="email" value={email} /></div>
            <button className="button button-primary submit-button" disabled={loading} type="submit">
              Continuer l’inscription <ArrowRight size={17} />
            </button>
            <p className="form-footnote">Vous avez déjà un compte ? <Link to="/home/candidat/login">Se connecter</Link></p>
          </form>
          <div className="login-card-footer"><CheckCircle2 size={15} /> Vos données sont traitées dans un espace sécurisé.</div>
        </div>
      </div>
    </main>
  );
}

interface PreRegistration {
  email: string;
  nom: string;
  prenom: string;
}

interface CandidateRegistration {
  password: string;
  confPassword: string;
  cin: string;
  cne: string;
  nomAr: string;
  prenomAr: string;
  dateN: string;
  sex: string;
  lieuN: string;
  lieuNAr: string;
  adresse: string;
  ville: string;
  telCandidat: string;
  nationalite: string;
  sitFam: string;
  thandCap: string;
  fonctionaire: string;
}

const emptyRegistration: CandidateRegistration = {
  password: '',
  confPassword: '',
  cin: '',
  cne: '',
  nomAr: '',
  prenomAr: '',
  dateN: '',
  sex: 'm',
  lieuN: '',
  lieuNAr: '',
  adresse: '',
  ville: '',
  telCandidat: '',
  nationalite: '',
  sitFam: 'celebataire',
  thandCap: 'aucune',
  fonctionaire: 'false',
};

interface PaysOption {
  id: number;
  nom: string;
}

export function RegistrationPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const routeState = location.state as { identity?: PreRegistration } | null;
  const identity = routeState?.identity;
  const [details, setDetails] = useState<CandidateRegistration>(emptyRegistration);
  const [countries, setCountries] = useState<string[]>([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [countryError, setCountryError] = useState('');

  useEffect(() => {
    let active = true;
    apiRequest<PaysOption[]>('/api/public/pays')
      .then((pays) => { if (active) setCountries(pays.map((item) => item.nom)); })
      .catch(() => {
        if (active) setCountryError('La liste des pays est indisponible. Réessayez plus tard.');
      });

    return () => { active = false; };
  }, []);

  function updateField(event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) {
    const { name, value } = event.target;
    setDetails((current) => ({ ...current, [name]: value }));
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    if (details.password !== details.confPassword) {
      setError('Les mots de passe ne correspondent pas.');
      return;
    }
    if (!identity) {
      setError('Les coordonnées de départ sont manquantes. Recommencez l’inscription.');
      return;
    }

    setSaving(true);
    clearAuth();
    try {
      await apiRequest('/api/public/auth/candidat', {
        method: 'POST',
        body: JSON.stringify({
          email: identity.email,
          nom: identity.nom,
          prenom: identity.prenom,
          password: details.password,
          cne: details.cne,
          cin: details.cin,
          villeDeNaissance: details.lieuN,
          ville: details.ville,
          dateDeNaissance: details.dateN,
          pays: details.nationalite,
          fonctionaire: details.fonctionaire === 'true',
          telCandidat: details.telCandidat,
          nomCandidatAr: details.nomAr,
          prenomCandidatAr: details.prenomAr,
          adresse: details.adresse,
          sexe: details.sex,
          villeDeNaissanceAr: details.lieuNAr,
          typeDeHandiCape: details.thandCap,
          situationFamiliale: details.sitFam,
        }),
      });
      navigate('/home/candidat/login?registered=1', { replace: true });
    } catch (cause) {
      setError(cause instanceof Error
        ? cause.message
        : 'La création du compte a échoué. Vérifiez vos informations et réessayez.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-container auth-container-form">
        <Link className="back-link" to="/home/infos"><ArrowLeft size={16} /> Retour à l’accueil</Link>
        <section className="login-card registration-card">
          <span className="eyebrow">INSCRIPTION CANDIDAT</span>
          <h1>Complétez votre<br /><em>profil.</em></h1>
          {!identity && (
            <div className="form-alert form-alert-error" role="alert">
              Les coordonnées de départ sont absentes.
              <div><Link to="/home/candidat/pre-register">Demander un nouveau lien</Link></div>
            </div>
          )}
          {identity && (
            <>
              <div className="identity-banner"><span><strong>{identity.prenom} {identity.nom}</strong><small>{identity.email}</small></span><CheckCircle2 size={19} /></div>
              <p className="login-intro">Les informations marquées d’un astérisque sont nécessaires à la création de votre compte.</p>
              {error && <div className="form-alert form-alert-error" role="alert">{error}</div>}
              {countryError && <p className="country-notice" role="status">{countryError}</p>}
              <form className="auth-form registration-form" onSubmit={submit}>
                <label className="field-label" htmlFor="password">Mot de passe *</label>
                <input className="plain-input" autoComplete="new-password" id="password" name="password" onChange={updateField} required type="password" value={details.password} />
                <label className="field-label" htmlFor="confPassword">Confirmer le mot de passe *</label>
                <input className="plain-input" autoComplete="new-password" id="confPassword" name="confPassword" onChange={updateField} required type="password" value={details.confPassword} />
                <label className="field-label" htmlFor="cin">CIN *</label>
                <input className="plain-input" id="cin" name="cin" onChange={updateField} required value={details.cin} />
                <label className="field-label" htmlFor="cne">CNE *</label>
                <input className="plain-input" id="cne" name="cne" onChange={updateField} required value={details.cne} />
                <label className="field-label" htmlFor="nomAr">Nom en arabe</label>
                <input className="plain-input" dir="rtl" id="nomAr" name="nomAr" onChange={updateField} value={details.nomAr} />
                <label className="field-label" htmlFor="prenomAr">Prénom en arabe</label>
                <input className="plain-input" dir="rtl" id="prenomAr" name="prenomAr" onChange={updateField} value={details.prenomAr} />
                <label className="field-label" htmlFor="dateN">Date de naissance *</label>
                <input className="plain-input" id="dateN" name="dateN" onChange={updateField} required type="date" value={details.dateN} />
                <label className="field-label" htmlFor="sex">Sexe *</label>
                <select className="plain-input" id="sex" name="sex" onChange={updateField} value={details.sex}><option value="m">Masculin</option><option value="f">Féminin</option></select>
                <label className="field-label" htmlFor="lieuN">Lieu de naissance *</label>
                <input className="plain-input" id="lieuN" name="lieuN" onChange={updateField} required value={details.lieuN} />
                <label className="field-label" htmlFor="lieuNAr">Lieu de naissance en arabe</label>
                <input className="plain-input" dir="rtl" id="lieuNAr" name="lieuNAr" onChange={updateField} value={details.lieuNAr} />
                <label className="field-label" htmlFor="ville">Ville *</label>
                <input className="plain-input" id="ville" name="ville" onChange={updateField} required value={details.ville} />
                <label className="field-label" htmlFor="nationalite">Nationalité *</label>
                {countries.length > 0 ? (
                  <select className="plain-input" id="nationalite" name="nationalite" onChange={updateField} required value={details.nationalite}>
                    <option value="">Choisir un pays</option>
                    {countries.map((country) => <option key={country} value={country}>{country}</option>)}
                  </select>
                ) : (
                  <input className="plain-input" id="nationalite" name="nationalite" onChange={updateField} required value={details.nationalite} />
                )}
                <label className="field-label" htmlFor="telCandidat">Téléphone *</label>
                <input className="plain-input" autoComplete="tel" id="telCandidat" name="telCandidat" onChange={updateField} required type="tel" value={details.telCandidat} />
                <label className="field-label" htmlFor="adresse">Adresse *</label>
                <textarea className="plain-input" id="adresse" name="adresse" onChange={updateField} required rows={3} value={details.adresse} />
                <label className="field-label" htmlFor="sitFam">Situation familiale *</label>
                <select className="plain-input" id="sitFam" name="sitFam" onChange={updateField} value={details.sitFam}><option value="celebataire">Célibataire</option><option value="mariee">Marié(e)</option></select>
                <label className="field-label" htmlFor="thandCap">Type de handicap</label>
                <select className="plain-input" id="thandCap" name="thandCap" onChange={updateField} value={details.thandCap}>
                  <option value="aucune">Aucun</option><option value="handicape_physique">Handicap physique</option><option value="handicape_auditif">Handicap auditif</option><option value="handicape_visuel">Handicap visuel</option><option value="autre">Autre</option>
                </select>
                <label className="field-label" htmlFor="fonctionaire">Êtes-vous fonctionnaire ? *</label>
                <select className="plain-input" id="fonctionaire" name="fonctionaire" onChange={updateField} required value={details.fonctionaire}>
                  <option value="false">Non</option><option value="true">Oui</option>
                </select>
                <button className="button button-primary submit-button" disabled={saving} type="submit">{saving ? 'Création du compte…' : 'Créer mon compte'} <ArrowRight size={17} /></button>
              </form>
            </>
          )}
        </section>
      </div>
    </main>
  );
}

export function PasswordRecoveryPage() {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<'success' | 'error'>();

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    try {
      await apiRequest('/api/request-password-reset/', {
        method: 'POST',
        body: JSON.stringify({
          email,
          redirectUrl: `${window.location.origin}/home/candidat/perform-reset`,
        }),
      });
      setResult('success');
    } catch {
      setResult('error');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-container auth-container-narrow">
        <Link className="back-link" to="/home/candidat/login"><ArrowLeft size={16} /> Retour à la connexion</Link>
        <div className="login-card">
          <div className="login-mark"><LockKeyhole size={21} /></div>
          <span className="eyebrow">RÉCUPÉRATION DE COMPTE</span>
          <h1>Mot de passe<br /><em>oublié ?</em></h1>
          {result === 'success' ? (
            <div className="registration-success" role="status">
              <span className="success-icon"><CheckCircle2 size={26} /></span>
              <h2>Vérifiez votre boîte e-mail.</h2>
              <p>Si cette adresse est associée à un compte candidat, vous recevrez un lien de réinitialisation. Pensez à vérifier vos courriers indésirables.</p>
              <Link className="button button-primary" to="/home/candidat/login">Retour à la connexion <ArrowRight size={16} /></Link>
            </div>
          ) : result === 'error' ? (
            <div className="form-alert form-alert-error" role="alert">
              La demande n’a pas abouti. Vérifiez l’adresse saisie puis réessayez.
              <button className="text-button" onClick={() => setResult(undefined)} type="button">Réessayer</button>
            </div>
          ) : (
            <>
              <p className="login-intro">Saisissez l’adresse e-mail utilisée lors de votre inscription. Nous vous enverrons un lien de réinitialisation.</p>
              <form className="auth-form" onSubmit={submit}>
                <label className="field-label" htmlFor="recovery-email">Adresse e-mail</label>
                <div className="input-wrap"><Mail aria-hidden="true" size={18} /><input autoComplete="email" id="recovery-email" onChange={(event) => setEmail(event.target.value)} required type="email" value={email} /></div>
                <button className="button button-primary submit-button" disabled={loading} type="submit">{loading ? 'Envoi en cours…' : 'Envoyer le lien'} <ArrowRight size={17} /></button>
              </form>
            </>
          )}
          <div className="login-card-footer"><CheckCircle2 size={15} /> Si votre adresse est liée à un compte, un e-mail sera envoyé.</div>
        </div>
      </div>
    </main>
  );
}

export function ResetPasswordPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const [identity, setIdentity] = useState<PreRegistration>();
  const [password, setPassword] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const [loading, setLoading] = useState(Boolean(token));
  const [saving, setSaving] = useState(false);
  const [invalid, setInvalid] = useState(!token);
  const [result, setResult] = useState<'success' | 'error'>();

  useEffect(() => {
    if (!token) return;
    let active = true;
    apiRequest<PreRegistration>('/api/verify-token/', {
      method: 'POST',
      body: JSON.stringify({ token }),
    })
      .then((data) => { if (active) setIdentity(data); })
      .catch(() => { if (active) setInvalid(true); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [token]);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (password !== confirmation) {
      setResult('error');
      return;
    }
    setSaving(true);
    try {
      await apiRequest('/api/perform-password-reset/', {
        method: 'PATCH',
        body: JSON.stringify({ password, token }),
      });
      setResult('success');
    } catch {
      setResult('error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-container auth-container-narrow">
        <Link className="back-link" to="/home/candidat/login"><ArrowLeft size={16} /> Retour à la connexion</Link>
        <div className="login-card">
          <div className="login-mark"><LockKeyhole size={21} /></div>
          <span className="eyebrow">SÉCURITÉ DU COMPTE</span>
          <h1>Nouveau mot<br /><em>de passe.</em></h1>
          {loading && <p className="form-progress" role="status">Vérification de votre lien…</p>}
          {invalid && !loading && <div className="form-alert form-alert-error" role="alert">Ce lien est invalide ou a expiré. Demandez un nouveau lien de réinitialisation.</div>}
          {identity && !loading && (result === 'success' ? (
            <div className="registration-success" role="status">
              <span className="success-icon"><CheckCircle2 size={26} /></span><h2>Mot de passe modifié.</h2>
              <p>Vous pouvez maintenant vous connecter avec votre nouveau mot de passe.</p>
              <Link className="button button-primary" to="/home/candidat/login">Se connecter <ArrowRight size={16} /></Link>
            </div>
          ) : (
            <>
              <p className="login-intro">Bonjour {identity.prenom} {identity.nom}. Choisissez un nouveau mot de passe.</p>
              {result === 'error' && <div className="form-alert form-alert-error" role="alert">La réinitialisation a échoué ou les mots de passe ne correspondent pas.</div>}
              <form className="auth-form" onSubmit={submit}>
                <label className="field-label" htmlFor="new-password">Nouveau mot de passe</label>
                <div className="input-wrap"><LockKeyhole aria-hidden="true" size={18} /><input autoComplete="new-password" id="new-password" onChange={(event) => setPassword(event.target.value)} required type="password" value={password} /></div>
                <label className="field-label" htmlFor="new-password-confirm">Confirmer le mot de passe</label>
                <div className="input-wrap"><LockKeyhole aria-hidden="true" size={18} /><input autoComplete="new-password" id="new-password-confirm" onChange={(event) => setConfirmation(event.target.value)} required type="password" value={confirmation} /></div>
                <button className="button button-primary submit-button" disabled={saving} type="submit">{saving ? 'Mise à jour…' : 'Modifier mon mot de passe'} <ArrowRight size={17} /></button>
              </form>
            </>
          ))}
          <div className="login-card-footer"><CheckCircle2 size={15} /> Ne partagez jamais votre mot de passe.</div>
        </div>
      </div>
    </main>
  );
}
