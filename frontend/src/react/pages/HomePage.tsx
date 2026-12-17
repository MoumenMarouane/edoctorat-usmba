import {
  ArrowDown,
  ArrowRight,
  ArrowUpRight,
  BookOpenCheck,
  CalendarDays,
  CheckCircle2,
  FlaskConical,
  GraduationCap,
  Landmark,
  Search,
  ShieldCheck,
  Sparkles,
} from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiRequest, type ApiList, type CalendarEntry, type DoctoralProgram, type Laboratory } from '../api';
import { useLocale } from '../i18n';

function getResults<T>(value: ApiList<T> | T[]): T[] {
  return Array.isArray(value) ? value : value.results;
}

function StatusMessage({ error, loading, empty }: { error: string; loading: boolean; empty: string }) {
  if (loading) return <p className="data-message">Chargement des informations…</p>;
  if (error) return <p className="data-message data-error" role="status">{error}</p>;
  return <p className="data-message">{empty}</p>;
}

function CalendarSection() {
  const { t } = useLocale();
  const [entries, setEntries] = useState<CalendarEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    apiRequest<CalendarEntry[]>('/api/public/calendrier')
      .then((data) => {
        if (active) setEntries(data);
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Le calendrier est momentanément indisponible.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);

  const groups = useMemo(() => [
    { key: 'PROFESSEUR', title: t('home.calendrier.calendrier-prof', 'Calendrier des professeurs') },
    { key: 'PROF_ET_CANDIDAT', title: t('home.calendrier.calendrier-doctorant', 'Candidats et doctorants') },
  ].map((group) => ({
    ...group,
    entries: entries.filter((entry) => entry.pour?.toUpperCase() === group.key),
  })), [entries, t]);

  return (
    <section className="section section-muted" id="calendrier">
      <div className="site-container">
        <div className="section-heading">
          <div>
            <span className="eyebrow"><CalendarDays size={15} /> {t('home.calendrier.calendrier', 'Les prochaines étapes')}</span>
            <h2>Un calendrier clair,<br /><em>à chaque étape.</em></h2>
          </div>
          <p>Retrouvez les périodes importantes pour votre candidature et le suivi de votre parcours doctoral.</p>
        </div>
        <div className="calendar-grid">
          {groups.map((group) => (
            <article className="calendar-card" key={group.key}>
              <div className="calendar-card-head">
                <span className="calendar-icon"><CalendarDays size={19} /></span>
                <h3>{group.title}</h3>
              </div>
              {group.entries.length > 0 ? (
                <ul className="calendar-list">
                  {group.entries.map((entry, index) => (
                    <li key={`${entry.action}-${index}`}>
                      <span className="calendar-dot" />
                      <span className="calendar-action">{entry.action}</span>
                      <span className="calendar-dates">{entry.dateDebut} <span>→</span> {entry.dateFin}</span>
                    </li>
                  ))}
                </ul>
              ) : (
                <StatusMessage error={error} loading={loading} empty="Aucune échéance publiée pour le moment." />
              )}
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}

function ProgramsSection() {
  const [programs, setPrograms] = useState<DoctoralProgram[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    apiRequest<ApiList<DoctoralProgram> | DoctoralProgram[]>('/api/public/formations')
      .then((data) => {
        if (active) setPrograms(getResults(data));
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Les formations ne sont pas disponibles.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);

  return (
    <section className="section" id="formations">
      <div className="site-container">
        <div className="section-heading">
          <div>
            <span className="eyebrow"><BookOpenCheck size={15} /> L’offre de formation</span>
            <h2>Des idées fortes.<br /><em>Des recherches utiles.</em></h2>
          </div>
          <p>Explorez les formations doctorales proposées par l’Université Sidi Mohamed Ben Abdellah.</p>
        </div>
        {programs.length > 0 ? (
          <div className="program-grid">
            {programs.map((program, index) => (
              <article className="program-card" key={program.id ?? `${program.initiale}-${index}`}>
                <span className="program-number">{String(index + 1).padStart(2, '0')}</span>
                <div className="program-icon"><GraduationCap size={21} /></div>
                <h3>{program.titre}</h3>
                {program.initiale && <span className="program-tag">{program.initiale}</span>}
              </article>
            ))}
          </div>
        ) : (
          <StatusMessage error={error} loading={loading} empty="Aucune formation n’est publiée pour le moment." />
        )}
      </div>
    </section>
  );
}

function LaboratoriesSection() {
  const [laboratories, setLaboratories] = useState<Laboratory[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    apiRequest<ApiList<Laboratory> | Laboratory[]>('/api/public/laboratoires')
      .then((data) => {
        if (active) setLaboratories(getResults(data));
      })
      .catch((cause: unknown) => {
        if (active) setError(cause instanceof Error ? cause.message : 'Les laboratoires sont momentanément indisponibles.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);

  return (
    <section className="section section-labs" id="laboratoires">
      <div className="site-container">
        <div className="section-heading">
          <div>
            <span className="eyebrow"><FlaskConical size={15} /> La recherche à l’USMBA</span>
            <h2>Un terrain de recherche<br /><em>à votre mesure.</em></h2>
          </div>
          <p>Découvrez les laboratoires associés aux sujets et formations doctorales.</p>
        </div>
        {laboratories.length > 0 ? (
          <div className="lab-list">
            {laboratories.map((laboratory, index) => (
              <article className="lab-row" key={laboratory.id ?? `${laboratory.nom}-${index}`}>
                <span className="lab-index">{String(index + 1).padStart(2, '0')}</span>
                <span className="lab-icon"><FlaskConical size={18} /></span>
                <div><h3>{laboratory.nom}</h3><span>Établissement {laboratory.etablissementId}</span></div>
                <ArrowUpRight className="lab-arrow" size={19} />
              </article>
            ))}
          </div>
        ) : (
          <StatusMessage error={error} loading={loading} empty="Aucun laboratoire n’est publié pour le moment." />
        )}
      </div>
    </section>
  );
}

export function HomePage({ showDescription = false }: { showDescription?: boolean }) {
  const { t } = useLocale();
  const welcomeText = t('home.description.description', 'La plateforme officielle pour candidater au doctorat et suivre chaque étape de votre parcours à l’Université Sidi Mohamed Ben Abdellah de Fès.');

  return (
    <main>
      <section className="hero">
        <div className="hero-photo" aria-hidden="true" />
        <div className="hero-shade" aria-hidden="true" />
        <div className="site-container hero-content">
          <div className="hero-copy">
            <span className="hero-kicker"><span className="kicker-line" /> USMBA · FÈS · MAROC</span>
            <h1>Le doctorat,<br />un chemin qui<br /><em>commence ici.</em></h1>
            <p>Candidatez, explorez les sujets de recherche et suivez votre parcours doctoral sur une seule plateforme.</p>
            <div className="hero-actions">
              <Link className="button button-accent" to="/home/candidat/pre-register">
                {t('home.welcome.candidater', 'Déposer ma candidature')} <ArrowRight size={17} />
              </Link>
              <Link className="hero-text-link" to="/home/connexion">
                J’ai déjà un compte <ArrowUpRight size={16} />
              </Link>
            </div>
            <div className="hero-proof"><ShieldCheck size={16} /> Plateforme officielle de l’USMBA</div>
          </div>
          <div className="hero-side-note">
            <span>01 — 03</span>
            <span>Formation · Recherche · Avenir</span>
          </div>
          <a className="hero-scroll" href="#apropos" aria-label="Découvrir la plateforme"><ArrowDown size={16} /> DÉCOUVRIR</a>
        </div>
      </section>

      <section className="trust-strip" aria-label="Chiffres clés">
        <div className="site-container trust-grid">
          <div className="trust-intro"><Sparkles size={17} /><span>La recherche de demain<br />se construit aujourd’hui.</span></div>
          <div className="trust-item"><strong>+11 000</strong><span>candidats accompagnés</span></div>
          <div className="trust-item"><strong>20</strong><span>formations doctorales</span></div>
          <div className="trust-item"><strong>1</strong><span>espace pour votre parcours</span></div>
        </div>
      </section>

      <section className={`section about-section${showDescription ? ' about-highlight' : ''}`} id="apropos">
        <div className="site-container about-grid">
          <div className="about-image-wrap">
            <img src="/images/description/USMBA.jpeg" alt="Université Sidi Mohamed Ben Abdellah à Fès" />
            <div className="image-caption"><Landmark size={17} /><span>Université Sidi Mohamed Ben Abdellah<br /><small>Fès, Maroc</small></span></div>
          </div>
          <div className="about-copy">
            <span className="eyebrow"><span className="eyebrow-dot" /> {t('home.Pole_doctorat', 'Le pôle doctoral')}</span>
            <h2>Votre ambition<br />de recherche mérite<br /><em>un bon départ.</em></h2>
            <p>{welcomeText}</p>
            <ul className="benefit-list">
              <li><CheckCircle2 size={18} /> Un espace officiel de candidature et de suivi</li>
              <li><CheckCircle2 size={18} /> Des informations réunies au même endroit</li>
              <li><CheckCircle2 size={18} /> Un accompagnement à chaque étape du parcours</li>
            </ul>
            <Link className="underlined-link" to="/home/description">{t('home.pole_doctrales.description', 'En savoir plus')} <ArrowRight size={17} /></Link>
          </div>
        </div>
      </section>

      <section className="steps-section">
        <div className="site-container">
          <div className="section-heading section-heading-light">
            <div><span className="eyebrow"><Search size={15} /> Commencez simplement</span><h2>Trois étapes.<br /><em>Un même espace.</em></h2></div>
            <p>Tout ce qu’il faut pour passer de votre projet de recherche à votre parcours doctoral.</p>
          </div>
          <div className="steps-grid">
            <article><span>01</span><h3>Explorez</h3><p>Parcourez les formations doctorales, les laboratoires et les sujets disponibles.</p></article>
            <article><span>02</span><h3>Candidatez</h3><p>Créez votre espace et préparez les informations nécessaires à votre dossier.</p></article>
            <article><span>03</span><h3>Suivez</h3><p>Retrouvez vos démarches, notifications et prochaines échéances au même endroit.</p></article>
          </div>
          <Link className="button button-outline-light" to="/home/candidat/pre-register">Créer mon espace candidat <ArrowRight size={16} /></Link>
        </div>
      </section>

      <CalendarSection />
      <ProgramsSection />
      <LaboratoriesSection />

      <section className="closing-cta">
        <div className="site-container closing-cta-inner">
          <div><span className="eyebrow"><GraduationCap size={15} /> Votre prochaine étape</span><h2>Votre sujet vous attend.<br /><em>Faisons le premier pas.</em></h2></div>
          <Link className="button button-accent" to="/home/candidat/pre-register">{t('home.welcome.candidater', 'Commencer ma candidature')} <ArrowRight size={17} /></Link>
        </div>
      </section>
    </main>
  );
}
