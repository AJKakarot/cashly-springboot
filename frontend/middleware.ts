export { auth as middleware } from '@/lib/auth-middleware';

export const config = {
  matcher: [
    '/((?!login|privacy|terms|_next|icons|manifest\\.json|sw\\.js|favicon).*)',
  ],
};
