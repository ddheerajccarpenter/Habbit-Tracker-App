import { useEffect, useState } from 'react';

export const DEFAULT_RELEASE = { versionName: "3.2.0", versionCode: 104 };

export type ReleaseInfo = {
  version: string;
  versionCode: number;
  filename: string;
  sha256: string;
  apkUrl: string;
  fallbackUrl: string;
  githubReleaseUrl: string;
  releaseDate: string;
};

const CLOUDFLARE_CDN_BASE = 'https://mtlckvkyimoqbrlvirch.supabase.co/storage/v1/object/public/apk';

function buildDefaultRelease(): ReleaseInfo {
  const version = DEFAULT_RELEASE.versionName;
  const filename = `TDLxHT.${version}.apk`;
  return {
    version,
    versionCode: DEFAULT_RELEASE.versionCode,
    filename,
    sha256: '',
    apkUrl: `${CLOUDFLARE_CDN_BASE}/${filename}`,
    fallbackUrl: `https://github.com/ddheerajccarpenter/TDLxHT/releases/download/v${version}/${filename}`,
    githubReleaseUrl: `https://github.com/ddheerajccarpenter/TDLxHT/releases/tag/v${version}`,
    releaseDate: '2026-11-18',
  };
}

export function useReleaseInfo(): ReleaseInfo {
  const [info, setInfo] = useState<ReleaseInfo>(buildDefaultRelease);

  useEffect(() => {
    const controller = new AbortController();
    fetch(`/version.json?t=${Date.now()}`, { signal: controller.signal })
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (!data || typeof data !== 'object') return;
        const version = typeof data.version === 'string' && data.version ? data.version : DEFAULT_RELEASE.versionName;
        const versionCode = typeof data.versionCode === 'number' ? data.versionCode : DEFAULT_RELEASE.versionCode;
        const filename = typeof data.filename === 'string' && data.filename ? data.filename : `TDLxHT.${version}.apk`;
        setInfo({
          version,
          versionCode,
          filename,
          sha256: typeof data.sha256 === 'string' ? data.sha256 : '',
          apkUrl: typeof data.apkUrl === 'string' && data.apkUrl ? data.apkUrl : `${CLOUDFLARE_CDN_BASE}/${filename}`,
          fallbackUrl:
            typeof data.fallbackUrl === 'string' && data.fallbackUrl
              ? data.fallbackUrl
              : `https://github.com/ddheerajccarpenter/TDLxHT/releases/download/v${version}/${filename}`,
          githubReleaseUrl:
            typeof data.githubReleaseUrl === 'string' && data.githubReleaseUrl
              ? data.githubReleaseUrl
              : `https://github.com/ddheerajccarpenter/TDLxHT/releases/tag/v${version}`,
          releaseDate: typeof data.releaseDate === 'string' ? data.releaseDate : '2026-11-18',
        });
      })
      .catch(() => {
        // Keep defaults when offline or aborted
      });
    return () => controller.abort();
  }, []);

  return info;
}

export const LATEST_APK_ALIAS_URL = `${CLOUDFLARE_CDN_BASE}/TDLxHT.apk`;
