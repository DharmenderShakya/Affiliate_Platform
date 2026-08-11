import type { Express } from 'express';
import { buildRobotsTxt, DISALLOWED_PATHS } from './app/core/seo/robots-txt.builder';
import { environment } from './environments/environment';

/** GET /robots.txt — generated from environment.siteUrl, never a static file (so it's correct in every environment without a build-time domain swap). */
export function registerRobotsRoute(app: Express): void {
  app.get('/robots.txt', (_req, res) => {
    res.type('text/plain').send(buildRobotsTxt(environment.siteUrl, [...DISALLOWED_PATHS]));
  });
}
