import { HomePage } from '@/pages/HomePage';
import { mountApp } from '@/entries/mountPage';

if (
  typeof window !== 'undefined' &&
  window.location.hash &&
  (window.location.hash.includes('access_token=') ||
    window.location.hash.includes('type=recovery') ||
    window.location.hash.includes('error='))
) {
  window.location.replace(`/auth/callback${window.location.hash}`);
} else {
  mountApp(<HomePage />);
}
