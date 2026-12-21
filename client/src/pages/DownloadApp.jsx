import { useEffect, useState } from 'react';
import {
  CalendarCheck,
  CheckCircle2,
  Download,
  ExternalLink,
  ShieldCheck,
  Smartphone,
  Sparkles,
  WifiOff
} from 'lucide-react';
import Button from '../components/Button.jsx';
import PageTransition from '../components/PageTransition.jsx';
import Reveal from '../components/Reveal.jsx';
import SectionHeader from '../components/SectionHeader.jsx';
import useDocumentTitle from '../hooks/useDocumentTitle.js';

const GITHUB_RELEASES_API =
  'https://api.github.com/repos/Saksham0013/salon-android/releases/latest';
const GITHUB_RELEASES_PAGE =
  'https://github.com/Saksham0013/salon-android/releases';

function formatBytes(bytes) {
  if (!bytes || Number.isNaN(bytes)) return null;
  const mb = bytes / (1024 * 1024);
  return `${mb.toFixed(1)} MB`;
}

function formatDate(isoDate) {
  if (!isoDate) return null;
  const date = new Date(isoDate);
  if (Number.isNaN(date.getTime())) return null;
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  });
}

const features = [
  {
    icon: CalendarCheck,
    title: 'Instant Booking',
    copy: 'Reserve hair, color, skin, bridal, nail, and scalp rituals directly through the live Luxe Salon backend.'
  },
  {
    icon: WifiOff,
    title: 'Offline Resilience',
    copy: 'Submitted requests stay cached on your device with one-tap retry whenever you reconnect.'
  },
  {
    icon: ShieldCheck,
    title: 'Native Android Security',
    copy: 'Built in Kotlin and Jetpack Compose with zero WebView wrappers and no embedded private server secrets.'
  }
];

const installSteps = [
  {
    step: '01',
    title: 'Download the APK',
    copy: 'Tap the Download APK button above to save the latest signed release package from GitHub Releases.'
  },
  {
    step: '02',
    title: 'Open the file',
    copy: 'Tap the completed download notification or open the file from your phone’s Downloads folder.'
  },
  {
    step: '03',
    title: 'Allow installation',
    copy: 'If Android prompts you, enable “Install unknown apps” for your browser or file manager.'
  },
  {
    step: '04',
    title: 'Install & enjoy',
    copy: 'Confirm the installation and launch Salon. Future updates will also require your approval in Android.'
  }
];

export default function DownloadApp() {
  useDocumentTitle(
    'Download Android App | Luxe Salon',
    'Download the official native Android app for Luxe Salon directly from GitHub Releases.'
  );

  const [releaseState, setReleaseState] = useState({
    loading: true,
    version: null,
    sizeLabel: null,
    releaseDate: null,
    notes: null,
    downloadUrl: null,
    error: false
  });

  useEffect(() => {
    let active = true;

    async function fetchLatestRelease() {
      try {
        const res = await fetch(GITHUB_RELEASES_API, {
          headers: { Accept: 'application/vnd.github+json' }
        });
        if (!res.ok) {
          throw new Error(`HTTP ${res.status}`);
        }
        const data = await res.json();
        const apkAsset = data.assets?.find((asset) =>
          asset.name?.toLowerCase().endsWith('.apk')
        );

        if (!active) return;
        setReleaseState({
          loading: false,
          version: data.tag_name || data.name || null,
          sizeLabel: apkAsset ? formatBytes(apkAsset.size) : null,
          releaseDate: formatDate(data.published_at),
          notes: data.body?.trim() || null,
          downloadUrl: apkAsset?.browser_download_url || null,
          error: false
        });
      } catch {
        if (!active) return;
        setReleaseState({
          loading: false,
          version: null,
          sizeLabel: null,
          releaseDate: null,
          notes: null,
          downloadUrl: null,
          error: true
        });
      }
    }

    fetchLatestRelease();
    return () => {
      active = false;
    };
  }, []);

  const hasVerifiedApk = Boolean(releaseState.downloadUrl);

  return (
    <PageTransition>
      <section className="container-luxe py-16 lg:py-20">
        <div className="grid items-center gap-12 lg:grid-cols-[1.1fr_0.9fr]">
          <Reveal>
            <div className="flex items-center gap-4">
              <img
                src="/salon-app-logo.png"
                alt="Salon Android app logo"
                className="h-20 w-20 rounded-xl border border-champagne/40 object-cover shadow-soft"
              />
              <div>
                <p className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-[0.28em] text-clay">
                  <Sparkles size={14} /> Official Android App
                </p>
                <h1 className="mt-1 font-display text-5xl font-semibold leading-none sm:text-6xl">
                  Salon
                </h1>
              </div>
            </div>

            <p className="mt-6 max-w-xl text-lg leading-8 text-ink/72">
              Experience Luxe Salon natively on Android. Browse our service
              menu, inspect the editorial gallery, save inspiration photos,
              request appointments, and reach the atelier via WhatsApp—all
              connected to the same live backend as this website.
            </p>

            <div className="mt-8 flex flex-col gap-3 sm:flex-row">
              {hasVerifiedApk ? (
                <Button
                  href={releaseState.downloadUrl}
                  target="_blank"
                  rel="noreferrer"
                >
                  <Download size={18} /> Download APK
                </Button>
              ) : (
                <Button
                  href={GITHUB_RELEASES_PAGE}
                  target="_blank"
                  rel="noreferrer"
                >
                  <ExternalLink size={18} /> View GitHub Releases
                </Button>
              )}

              <Button
                href={GITHUB_RELEASES_PAGE}
                target="_blank"
                rel="noreferrer"
                variant="outline"
              >
                <Smartphone size={18} /> Release Notes
              </Button>
            </div>

            <div className="mt-8 grid grid-cols-2 gap-4 sm:grid-cols-4">
              <div className="border border-ink/10 bg-pearl p-4">
                <p className="text-[0.65rem] font-bold uppercase tracking-[0.2em] text-ink/50">
                  Version
                </p>
                <p className="mt-1 font-semibold text-ink">
                  {releaseState.loading
                    ? 'Checking…'
                    : releaseState.version || 'Pending release'}
                </p>
              </div>
              <div className="border border-ink/10 bg-pearl p-4">
                <p className="text-[0.65rem] font-bold uppercase tracking-[0.2em] text-ink/50">
                  APK Size
                </p>
                <p className="mt-1 font-semibold text-ink">
                  {releaseState.loading
                    ? 'Checking…'
                    : releaseState.sizeLabel || 'Available on release'}
                </p>
              </div>
              <div className="border border-ink/10 bg-pearl p-4">
                <p className="text-[0.65rem] font-bold uppercase tracking-[0.2em] text-ink/50">
                  Released
                </p>
                <p className="mt-1 font-semibold text-ink">
                  {releaseState.loading
                    ? 'Checking…'
                    : releaseState.releaseDate || 'Not published yet'}
                </p>
              </div>
              <div className="border border-ink/10 bg-pearl p-4">
                <p className="text-[0.65rem] font-bold uppercase tracking-[0.2em] text-ink/50">
                  Android
                </p>
                <p className="mt-1 font-semibold text-ink">7.0+ (API 24)</p>
              </div>
            </div>

            {!releaseState.loading && !hasVerifiedApk && (
              <p className="mt-4 text-sm text-clay">
                No signed APK release was detected on GitHub Releases yet. Once a
                tagged release is published from{' '}
                <code className="rounded bg-ink/5 px-1.5 py-0.5 text-xs">
                  Saksham0013/salon-android
                </code>
                , this button automatically displays the verified download link,
                version, and exact file size.
              </p>
            )}
          </Reveal>

          <Reveal delay={0.1}>
            <div className="glass-panel p-6 sm:p-8">
              <div className="mx-auto max-w-[18rem] overflow-hidden rounded-[2rem] border-8 border-ink bg-ink shadow-soft">
                <div className="flex flex-col items-center bg-[#0E0D0E] px-6 py-14 text-center text-pearl">
                  <img
                    src="/salon-app-logo.png"
                    alt="Salon launcher icon preview"
                    className="h-24 w-24 rounded-2xl object-cover"
                  />
                  <p className="mt-5 font-display text-3xl font-semibold">
                    Luxe Salon
                  </p>
                  <p className="mt-1 text-[0.65rem] font-bold uppercase tracking-[0.28em] text-champagne">
                    Beauty Atelier
                  </p>
                  <div className="mt-8 w-full space-y-2 text-left text-xs text-pearl/78">
                    {[
                      'Signature Hair & Color Menu',
                      'Gallery Lightbox Viewer',
                      'Smart Slot Booking & History',
                      'Direct WhatsApp & Maps'
                    ].map((item) => (
                      <p key={item} className="flex items-center gap-2">
                        <CheckCircle2 size={14} className="shrink-0 text-champagne" />
                        <span>{item}</span>
                      </p>
                    ))}
                  </div>
                </div>
              </div>
              <p className="mt-4 text-center text-xs uppercase tracking-[0.18em] text-ink/50">
                Native Kotlin &amp; Jetpack Compose
              </p>
            </div>
          </Reveal>
        </div>
      </section>

      <section className="bg-pearl py-16">
        <div className="container-luxe">
          <SectionHeader
            eyebrow="Built for Mobile"
            title="Elevated salon care in your pocket"
          />
          <div className="mt-10 grid gap-6 md:grid-cols-3">
            {features.map(({ icon: Icon, title, copy }, index) => (
              <Reveal
                key={title}
                delay={index * 0.08}
                className="border border-ink/10 bg-linen/50 p-6"
              >
                <Icon className="text-clay" size={26} />
                <h2 className="mt-4 font-display text-3xl font-semibold">
                  {title}
                </h2>
                <p className="mt-2 leading-7 text-ink/68">{copy}</p>
              </Reveal>
            ))}
          </div>
        </div>
      </section>

      {releaseState.notes && (
        <section className="container-luxe py-16">
          <SectionHeader eyebrow="What's New" title={`Release ${releaseState.version}`} />
          <div className="glass-panel mt-6 whitespace-pre-wrap p-6 text-sm leading-7 text-ink/80">
            {releaseState.notes}
          </div>
        </section>
      )}

      <section className="container-luxe py-16">
        <SectionHeader
          eyebrow="Installation Guide"
          title="How to install on Android"
          copy="Android requires your explicit confirmation before installing or updating an APK downloaded outside the Play Store."
        />
        <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {installSteps.map((item, index) => (
            <Reveal
              key={item.step}
              delay={index * 0.06}
              className="border-l-2 border-champagne bg-pearl p-6 shadow-sm"
            >
              <p className="text-xs font-bold uppercase tracking-[0.24em] text-clay">
                {item.step}
              </p>
              <h3 className="mt-3 font-display text-2xl font-semibold">
                {item.title}
              </h3>
              <p className="mt-2 text-sm leading-6 text-ink/68">{item.copy}</p>
            </Reveal>
          ))}
        </div>
      </section>
    </PageTransition>
  );
}
