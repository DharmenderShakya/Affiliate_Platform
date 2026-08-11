import { APP_BASE_HREF } from '@angular/common';
import { CommonEngine, isMainModule } from '@angular/ssr/node';
import express from 'express';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { RESPONSE_STATUS } from './app/core/seo/response-status.token';
import AppServerModule from './main.server';
import { registerRobotsRoute } from './robots.route';
import { registerSitemapRoutes } from './sitemap.route';

const serverDistFolder = dirname(fileURLToPath(import.meta.url));
const browserDistFolder = resolve(serverDistFolder, '../browser');
const indexHtml = join(serverDistFolder, 'index.server.html');

const app = express();
const commonEngine = new CommonEngine();

/**
 * SEO routes (Phase 12) — registered ahead of the static/catch-all Angular
 * render handlers below so they're served as real text/xml, not routed
 * into the Angular app. Both are generated dynamically (never a static
 * file) so the domain and content always match the running environment.
 */
registerRobotsRoute(app);
registerSitemapRoutes(app);

/**
 * Serve static files from /browser
 */
app.get(
  '**',
  express.static(browserDistFolder, {
    maxAge: '1y',
    index: 'index.html'
  }),
);

/**
 * Handle all other requests by rendering the Angular application.
 */
app.get('**', (req, res, next) => {
  const { protocol, originalUrl, baseUrl, headers } = req;

  commonEngine
    .render({
      bootstrap: AppServerModule,
      documentFilePath: indexHtml,
      url: `${protocol}://${headers.host}${originalUrl}`,
      publicPath: browserDistFolder,
      providers: [
        { provide: APP_BASE_HREF, useValue: baseUrl },
        // Lets NotFoundComponent set a real 404 status on this response (see
        // response-status.token.ts) — without this, every route (including
        // ones that resolve to /not-found) would serve its HTML with a 200,
        // which search engines treat as a "soft 404" and keep indexing.
        { provide: RESPONSE_STATUS, useValue: { status: (code: number) => res.status(code) } },
      ],
    })
    .then((html) => res.send(html))
    .catch((err) => next(err));
});

/**
 * Start the server if this module is the main entry point.
 * The server listens on the port defined by the `PORT` environment variable, or defaults to 4000.
 */
if (isMainModule(import.meta.url)) {
  const port = process.env['PORT'] || 4000;
  app.listen(port, () => {
    console.log(`Node Express server listening on http://localhost:${port}`);
  });
}
