import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import ar from '../assets/i18n/ar.json';
import ce from '../assets/i18n/ce.json';
import eng from '../assets/i18n/eng.json';
import fr from '../assets/i18n/fr.json';

export type Locale = 'fr' | 'eng' | 'ar' | 'ce';

const dictionaries = { fr, eng, ar, ce };
const localeNames: Record<Locale, string> = {
  fr: 'Français',
  eng: 'English',
  ar: 'العربية',
  ce: '中文',
};

function readTranslation(dictionary: unknown, key: string): string | undefined {
  let value = dictionary;
  for (const part of key.split('.')) {
    if (typeof value !== 'object' || value === null || !(part in value)) return undefined;
    value = (value as Record<string, unknown>)[part];
  }
  return typeof value === 'string' ? value : undefined;
}

interface LocaleContextValue {
  locale: Locale;
  localeNames: Record<Locale, string>;
  setLocale: (locale: Locale) => void;
  t: (key: string, fallback?: string) => string;
}

const LocaleContext = createContext<LocaleContextValue | undefined>(undefined);

function initialLocale(): Locale {
  const storedLocale = localStorage.getItem('edoctorat-locale');
  return storedLocale && storedLocale in dictionaries ? storedLocale as Locale : 'fr';
}

export function LocaleProvider({ children }: { children: React.ReactNode }) {
  const [locale, setLocaleState] = useState<Locale>(initialLocale);

  const setLocale = (nextLocale: Locale) => {
    setLocaleState(nextLocale);
    localStorage.setItem('edoctorat-locale', nextLocale);
  };

  useEffect(() => {
    document.documentElement.lang = locale === 'eng' ? 'en' : locale === 'ce' ? 'zh' : locale;
    document.documentElement.dir = locale === 'ar' ? 'rtl' : 'ltr';
  }, [locale]);

  const value = useMemo<LocaleContextValue>(() => ({
    locale,
    localeNames,
    setLocale,
    t: (key, fallback) => readTranslation(dictionaries[locale], key)
      ?? readTranslation(dictionaries.fr, key)
      ?? fallback
      ?? key,
  }), [locale]);

  return <LocaleContext.Provider value={value}>{children}</LocaleContext.Provider>;
}

export function useLocale(): LocaleContextValue {
  const context = useContext(LocaleContext);
  if (!context) throw new Error('useLocale must be used within LocaleProvider');
  return context;
}
