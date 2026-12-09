// Serves the production build for the end-to-end tests, as it will be shipped: files as they are, and
// index.html for application routes (paths without an extension). Local only, no dependency.
// Usage: node e2e/serve-build.mjs <port>
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
import { extname, join, resolve, sep } from 'node:path';

const BUILD_DIR = resolve(import.meta.dirname, '..', 'dist', 'ephemere', 'browser');
const port = Number(process.argv[2]);
const CONTENT_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json',
  '.webmanifest': 'application/manifest+json',
  '.ico': 'image/x-icon',
  '.png': 'image/png',
  '.svg': 'image/svg+xml',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
};

function fileFor(urlPath) {
  const requested = extname(urlPath) ? urlPath : '/index.html';
  const file = resolve(join(BUILD_DIR, requested));
  return file.startsWith(BUILD_DIR + sep) ? file : null;
}

createServer(async (request, response) => {
  const file = fileFor(new URL(request.url ?? '/', 'http://localhost').pathname);
  try {
    if (!file) throw new Error('outside the build');
    const body = await readFile(file);
    response.writeHead(200, { 'content-type': CONTENT_TYPES[extname(file)] ?? 'application/octet-stream' });
    response.end(body);
  } catch {
    response.writeHead(404).end();
  }
}).listen(port, '127.0.0.1');
