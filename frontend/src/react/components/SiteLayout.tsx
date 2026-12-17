import { ArrowUpRight, GraduationCap, Menu, X } from 'lucide-react';
import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { logout, useCurrentUser } from '../auth';
import { useLocale } from '../i18n';

function SiteHeader() {
  const [menuOpen, setMenuOpen] = useState(false);
  const { locale, localeNames, setLocale, t } = useLocale();
  const user = useCurrentUser();
  const navigate = useNavigate();

  return (
    <header className="site-header">
      <div className="utility-bar">
        <div className="site-container utility-inner">
          <span>{t('home.description.USMBA', 'Université Sidi Mohamed Ben Abdellah · Fès')}</span>
          <span className="utility-note">Plateforme officielle du doctorat</span>
        </div>
      </div>
      <div className="site-container nav-wrap">
        <Link className="brand" to="/home/infos" onClick={() => setMenuOpen(false)}>
          <img src="/images/usmba-logo.png" alt="Université Sidi Mohamed Ben Abdellah" />
          <span className="brand-divider" />
          <span className="brand-name"><strong>e-doctorat</strong><small>USMBA · FÈS</small></span>
        </Link>
        <button
          aria-expanded={menuOpen}
          aria-label={menuOpen ? 'Fermer le menu' : 'Ouvrir le menu'}
          className="menu-toggle"
          onClick={() => setMenuOpen(!menuOpen)}
          type="button"
        >
          {menuOpen ? <X size={21} /> : <Menu size={21} />}
        </button>
        <nav className={`main-nav${menuOpen ? ' is-open' : ''}`} aria-label="Navigation principale">
          <NavLink to="/home/infos#formations" onClick={() => setMenuOpen(false)}>
            {t('home.formation_doctorale', 'Formations')}
          </NavLink>
          <NavLink to="/home/description" onClick={() => setMenuOpen(false)}>
            {t('home.Pole_doctorat', 'Le pôle doctoral')}
          </NavLink>
          <NavLink to="/home/infos#laboratoires" onClick={() => setMenuOpen(false)}>
            {t('home.laboratoire_recherche', 'Laboratoires')}
          </NavLink>
          <label className="language-picker">
            <span className="sr-only">Langue</span>
            <select
              aria-label="Choisir la langue"
              onChange={(event) => setLocale(event.target.value as typeof locale)}
              value={locale}
            >
              {Object.entries(localeNames).map(([code, name]) => (
                <option key={code} value={code}>{name}</option>
              ))}
            </select>
          </label>
          {user ? (
            <div className="nav-account">
              <span className="nav-greeting">Bonjour, {user.prenom || user.nom}</span>
              <button
                className="button button-primary nav-cta"
                onClick={() => {
                  logout();
                  setMenuOpen(false);
                  navigate('/home/connexion', { replace: true });
                }}
                type="button"
              >
                Déconnexion <ArrowUpRight size={16} />
              </button>
            </div>
          ) : (
            <Link className="button button-primary nav-cta" to="/home/connexion" onClick={() => setMenuOpen(false)}>
              {t('home.connecter', 'Se connecter')} <ArrowUpRight size={16} />
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
}

function SiteFooter() {
  const { t } = useLocale();
  return (
    <footer className="site-footer">
      <div className="site-container footer-main">
        <div className="footer-brand">
          <div className="footer-mark"><GraduationCap size={24} /></div>
          <div>
            <strong>e-doctorat</strong>
            <span>Université Sidi Mohamed Ben Abdellah</span>
          </div>
        </div>
        <p>{t('home.footer.description', 'La plateforme officielle de gestion des candidatures au doctorat et du parcours doctoral à l’USMBA.')}</p>
        <Link className="footer-link" to="/home/connexion">
          {t('home.connecter', 'Accéder à mon espace')} <ArrowUpRight size={16} />
        </Link>
      </div>
      <div className="footer-bottom">
        <div className="site-container footer-bottom-inner">
          <span>© {new Date().getFullYear()} e-doctorat · USMBA</span>
          <span>Fait pour accompagner la recherche.</span>
        </div>
      </div>
    </footer>
  );
}

export function SiteLayout() {
  return (
    <div className="app-shell">
      <SiteHeader />
      <Outlet />
      <SiteFooter />
    </div>
  );
}
