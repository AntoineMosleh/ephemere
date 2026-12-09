// Checks that the development server relays the API to the local back end, so that the front and the API
// share one origin in development as behind Caddy in production (ADR 0012, decision A8): no CORS to open.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';

const FRONTEND_DIR = join(import.meta.dirname, '..');
const LOCAL_BACK_END = 'http://localhost:8080';

function serveOptions() {
  const workspace = JSON.parse(readFileSync(join(FRONTEND_DIR, 'angular.json'), 'utf8'));
  return workspace.projects.ephemere.architect.serve.options ?? {};
}

test('the development server relays /api, and only /api, to the local back end', () => {
  const { proxyConfig } = serveOptions();
  assert.ok(proxyConfig, 'angular.json declares no proxyConfig for ng serve');
  const proxyFile = join(FRONTEND_DIR, proxyConfig);
  assert.ok(existsSync(proxyFile), `${proxyConfig} does not exist`);

  const proxy = JSON.parse(readFileSync(proxyFile, 'utf8'));

  assert.deepEqual(Object.keys(proxy), ['/api/**']);
  assert.equal(proxy['/api/**'].target, LOCAL_BACK_END);
});
