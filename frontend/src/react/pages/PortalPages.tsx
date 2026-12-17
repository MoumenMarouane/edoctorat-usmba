import {
  ArrowRight,
  ArrowUpRight,
  CalendarDays,
  CheckCircle2,
  ClipboardList,
  FileText,
  FlaskConical,
  GraduationCap,
  RefreshCw,
  UsersRound,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { apiRequest } from '../api';
import { logout, useCurrentUser, userHasRole, type AppRole } from '../auth';

type PanelId = 'profil' | 'diplomes' | 'notifications' | 'inscriptions' | 'sujets' | 'candidats' | 'commissions' | 'resultats' | 'calendrier';
type PortalRecord = Record<string, unknown>;

interface PortalPanelConfig {
  id: PanelId;
  title: string;
  description: string;
  endpoint: string;
  icon: typeof UsersRound;
}

interface PortalConfig {
  label: string;
  title: string;
  introduction: string;
  accent: string;
  panels: PortalPanelConfig[];
}

const portalConfig: Partial<Record<AppRole, PortalConfig>> = {
  candidat: {
    label: 'Espace candidat',
    title: 'Votre candidature, en un seul endroit.',
    introduction: 'Consultez les informations de votre dossier, vos diplômes, vos notifications et vos inscriptions.',
    accent: 'Préparez votre parcours doctoral',
    panels: [
      { id: 'profil', title: 'Mon profil', description: 'Vos informations personnelles', endpoint: '/api/candidat/profil', icon: GraduationCap },
      { id: 'diplomes', title: 'Mes diplômes', description: 'Votre parcours académique', endpoint: '/api/candidat/diplomes', icon: FileText },
      { id: 'notifications', title: 'Notifications', description: 'Convocations et résultats', endpoint: '/api/candidat/notifications', icon: CheckCircle2 },
      { id: 'inscriptions', title: 'Mes inscriptions', description: 'Dossiers déposés', endpoint: '/api/candidat/inscriptions', icon: ClipboardList },
    ],
  },
  professeur: {
    label: 'Espace professeur',
    title: 'Vos sujets et vos commissions.',
    introduction: 'Retrouvez vos sujets, les candidatures associées, vos commissions et les résultats de vos sujets.',
    accent: 'Suivi des activités professorales',
    panels: [
      { id: 'sujets', title: 'Mes sujets', description: 'Sujets proposés et publication', endpoint: '/api/professeur/sujets', icon: FileText },
      { id: 'candidats', title: 'Mes candidats', description: 'Candidats ayant choisi vos sujets', endpoint: '/api/professeur/candidats', icon: UsersRound },
      { id: 'commissions', title: 'Mes commissions', description: 'Dates, membres et candidats', endpoint: '/api/professeur/commissions', icon: CalendarDays },
      { id: 'inscriptions', title: 'Inscriptions', description: 'Candidats inscrits à vos sujets', endpoint: '/api/professeur/inscriptions', icon: ClipboardList },
      { id: 'resultats', title: 'Résultats', description: 'Admissions publiées de vos sujets', endpoint: '/api/professeur/resultats', icon: CheckCircle2 },
    ],
  },
  labo: {
    label: 'Espace directeur de laboratoire',
    title: 'La vie de votre laboratoire.',
    introduction: 'Consultez les sujets, les candidats, les commissions, les résultats et les inscriptions du laboratoire.',
    accent: 'Pilotage du laboratoire',
    panels: [
      { id: 'sujets', title: 'Sujets du laboratoire', description: 'Sujets proposés par ses professeurs', endpoint: '/api/labo/sujets', icon: FlaskConical },
      { id: 'candidats', title: 'Candidats', description: 'Candidats ayant postulé au laboratoire', endpoint: '/api/labo/candidats', icon: UsersRound },
      { id: 'commissions', title: 'Commissions', description: 'Calendrier et membres des commissions', endpoint: '/api/labo/commissions', icon: CalendarDays },
      { id: 'inscriptions', title: 'Inscriptions', description: 'Dossiers des candidats inscrits', endpoint: '/api/labo/inscriptions', icon: ClipboardList },
      { id: 'resultats', title: 'Résultats', description: 'Résultats publiés du laboratoire', endpoint: '/api/labo/resultats', icon: CheckCircle2 },
    ],
  },
  pole: {
    label: 'Espace directeur de pôle',
    title: 'Une vision claire des admissions.',
    introduction: 'Consultez les candidats, les sujets, les résultats, les inscriptions et le calendrier doctoral.',
    accent: 'Coordination du pôle doctoral',
    panels: [
      { id: 'calendrier', title: 'Calendrier', description: 'Périodes des différentes étapes', endpoint: '/api/pole/calendrier', icon: CalendarDays },
      { id: 'candidats', title: 'Candidats', description: 'Candidatures reçues', endpoint: '/api/pole/candidats', icon: UsersRound },
      { id: 'sujets', title: 'Sujets', description: 'Sujets proposés à l’USMBA', endpoint: '/api/pole/sujets', icon: FileText },
      { id: 'resultats', title: 'Résultats', description: 'Décisions des commissions', endpoint: '/api/pole/resultats', icon: CheckCircle2 },
      { id: 'inscriptions', title: 'Inscriptions', description: 'Dossiers déposés', endpoint: '/api/pole/inscriptions', icon: ClipboardList },
    ],
  },
};

const fieldLabels: Record<string, string> = {
  action: 'Étape',
  candidat: 'Candidat',
  candidatId: 'Candidat',
  cne: 'CNE',
  date: 'Date',
  dateCommission: 'Date',
  dateDebut: 'Début',
  dateDepotDossier: 'Dossier déposé',
  dateDiposeDossier: 'Dossier déposé',
  dateFin: 'Fin',
  decision: 'Décision',
  description: 'Description',
  email: 'E-mail',
  etablissement: 'Établissement',
  heure: 'Heure',
  intitule: 'Diplôme',
  lieu: 'Lieu',
  mention: 'Mention',
  nom: 'Nom',
  noteDossier: 'Note dossier',
  noteEntretien: 'Note oral',
  prenom: 'Prénom',
  publier: 'Publié',
  sujet: 'Sujet',
  sujetId: 'Sujet',
  titre: 'Titre',
  type: 'Type',
  valider: 'Validée',
};

function isRecord(value: unknown): value is PortalRecord {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function getRecords(payload: unknown): PortalRecord[] {
  if (Array.isArray(payload)) return payload.filter(isRecord);
  if (isRecord(payload) && Array.isArray(payload.results)) return payload.results.filter(isRecord);
  return isRecord(payload) ? [payload] : [];
}

function displayValue(value: unknown): string | undefined {
  if (typeof value === 'string' || typeof value === 'number') return String(value);
  if (typeof value === 'boolean') return value ? 'Oui' : 'Non';
  return undefined;
}

function recordSummary(record: PortalRecord, panel: PanelId): string[] {
  const priority: Record<PanelId, string[]> = {
    profil: ['nom', 'prenom', 'email', 'cne', 'cin', 'ville'],
    diplomes: ['intitule', 'type', 'mention', 'etablissement'],
    notifications: ['type', 'sujet', 'decision'],
    inscriptions: ['nom', 'prenom', 'candidat', 'sujet', 'dateDepotDossier', 'dateDiposeDossier', 'valider'],
    sujets: ['titre', 'nom', 'professeur', 'formation', 'publier', 'description'],
    candidats: ['nom', 'prenom', 'email', 'sujet'],
    commissions: ['date', 'dateCommission', 'heure', 'lieu', 'candidats'],
    resultats: ['nom', 'prenom', 'sujet', 'decision', 'noteDossier', 'noteEntretien'],
    calendrier: ['action', 'dateDebut', 'dateFin', 'pour'],
  };
  const fields: string[] = [];
  for (const key of priority[panel]) {
    const raw = record[key];
    const value = displayValue(raw);
    if (value) fields.push(`${fieldLabels[key] ?? key} : ${value}`);
    else if (Array.isArray(raw) && raw.length > 0) {
      fields.push(`${fieldLabels[key] ?? key} : ${raw.length}`);
    }
    if (fields.length === 3) break;
  }
  if (fields.length > 0) return fields;
  return Object.entries(record)
    .filter(([key]) => !key.toLowerCase().includes('path') && key !== 'id')
    .map(([key, value]) => {
      const formatted = displayValue(value);
      return formatted ? `${fieldLabels[key] ?? key} : ${formatted}` : undefined;
    })
    .filter((value): value is string => Boolean(value))
    .slice(0, 3);
}

function DataPanel({ panel }: { panel: PortalPanelConfig }) {
  const [records, setRecords] = useState<PortalRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');
    apiRequest<unknown>(panel.endpoint)
      .then((payload) => {
        if (active) setRecords(getRecords(payload));
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Les données ne sont pas disponibles.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, [attempt, panel.endpoint]);

  const Icon = panel.icon;
  return (
    <article className="portal-data-card">
      <div className="portal-data-heading">
        <span className="portal-icon"><Icon size={19} /></span>
        <div><h2>{panel.title}</h2><p>{panel.description}</p></div>
        <span className="portal-count">{loading ? '…' : records.length}</span>
      </div>
      {loading ? (
        <p className="portal-data-message" role="status">Chargement…</p>
      ) : error ? (
        <div className="portal-panel-error" role="alert">
          <p>{error}</p>
          <button className="portal-retry" onClick={() => setAttempt((value) => value + 1)} type="button">
            <RefreshCw size={14} /> Réessayer
          </button>
        </div>
      ) : records.length === 0 ? (
        <p className="portal-data-message">Aucun élément à afficher pour le moment.</p>
      ) : (
        <ul className="portal-record-list">
          {records.slice(0, 5).map((record, index) => {
            const summary = recordSummary(record, panel.id);
            return (
              <li key={`${String(record.id ?? record.sujetId ?? record.action ?? panel.id)}-${index}`}>
                <span className="portal-record-marker" />
                <div>
                  <strong>{summary[0] ?? panel.title}</strong>
                  {summary.slice(1).map((line) => <span key={line}>{line}</span>)}
                </div>
              </li>
            );
          })}
        </ul>
      )}
      {!loading && !error && records.length > 5 && <p className="portal-more">+ {records.length - 5} autres éléments</p>}
    </article>
  );
}

export function PortalPage({ role }: { role: AppRole }) {
  const config = portalConfig[role];
  const user = useCurrentUser();
  const navigate = useNavigate();
  if (!config) return null;

  const spaces: { role: AppRole; label: string; path: string }[] = [
    { role: 'candidat', label: 'Candidat', path: '/candidat' },
    { role: 'professeur', label: 'Professeur', path: '/professeur' },
    { role: 'labo', label: 'Directeur de laboratoire', path: '/labo' },
    { role: 'pole', label: 'Directeur de pôle', path: '/pole' },
  ];

  return (
    <main className="portal-page">
      <div className="portal-container">
        <header className="portal-hero">
          <div className="portal-hero-top">
            <span className="portal-eyebrow"><span /> {config.label} · USMBA</span>
            <div className="portal-user">
              <span className="portal-avatar">{(user?.prenom || user?.nom || 'U').slice(0, 1).toUpperCase()}</span>
              <span><strong>{[user?.prenom, user?.nom].filter(Boolean).join(' ') || 'Utilisateur'}</strong><small>{user?.email}</small></span>
            </div>
          </div>
          <div className="portal-hero-copy">
            <span className="portal-kicker">{config.accent}</span>
            <h1>{config.title}</h1>
            <p>{config.introduction}</p>
          </div>
          <div className="portal-hero-foot">
            <span><CheckCircle2 size={16} /> Session sécurisée et rôle vérifié</span>
            <button
              className="portal-logout"
              onClick={() => { logout(); navigate('/home/connexion', { replace: true }); }}
              type="button"
            >
              Déconnexion <ArrowUpRight size={15} />
            </button>
          </div>
        </header>

        <nav className="portal-spaces" aria-label="Espaces accessibles">
          {spaces.filter((space) => userHasRole(user, space.role)).map((space) => (
            <Link className={space.role === role ? 'is-current' : ''} key={space.role} to={space.path}>
              {space.label}{space.role === role ? <span>Actif</span> : <ArrowRight size={14} />}
            </Link>
          ))}
        </nav>

        <section className="portal-section-heading">
          <div><span className="portal-eyebrow"><ClipboardList size={15} /> Votre espace de travail</span><h2>Un aperçu de vos dossiers</h2></div>
          <p>Les informations sont chargées depuis les services autorisés à votre rôle.</p>
        </section>
        <section className="portal-data-grid" aria-label="Informations de l’espace">
          {config.panels.map((panel) => <DataPanel key={panel.id} panel={panel} />)}
        </section>

        <aside className="portal-help">
          <div className="portal-help-icon"><GraduationCap size={21} /></div>
          <div><strong>Une information semble incorrecte ?</strong><p>Contactez le service responsable de votre dossier avant toute modification.</p></div>
          <Link to="/home/infos">Retour au site <ArrowRight size={15} /></Link>
        </aside>
      </div>
    </main>
  );
}
