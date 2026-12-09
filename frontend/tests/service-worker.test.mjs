// Checks that the service worker never answers a back-end path with index.html (ticket #20): an installed PWA
// must let a link such as a sign-in link reach the server. Run `ng build` first for the build checks.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { join } from 'node:path';

const FRONTEND_DIR = join(import.meta.dirname, '..');
const CONTRACT = join(FRONTEND_DIR, '..', 'contracts', 'openapi.yaml');
const SERVICE_WORKER_CONFIG = join(FRONTEND_DIR, 'ngsw-config.json');
const BUILT_SERVICE_WORKER_MANIFEST = join(FRONTEND_DIR, 'dist', 'ephemere', 'browser', 'ngsw.json');
// Angular's own exclusions, which a custom navigationUrls list replaces unless it repeats them
// (https://angular.dev/ecosystem/service-workers/config#navigationurls).
const ANGULAR_DEFAULT_EXCLUSIONS = ['!/**/*.*', '!/**/*__*', '!/**/*__*/**'];

function backEndPrefixes() {
  const servers = readFileSync(CONTRACT, 'utf8').split('\nservers:\n')[1].split(/\n\S/)[0];
  return [...servers.matchAll(/^\s+- url: (\/\S*)$/gm)].map(([, path]) => path);
}

function serviceWorkerConfig() {
  return JSON.parse(readFileSync(SERVICE_WORKER_CONFIG, 'utf8'));
}

function isNavigation(path) {
  const { navigationUrls } = JSON.parse(readFileSync(BUILT_SERVICE_WORKER_MANIFEST, 'utf8'));
  const matching = navigationUrls.filter(({ regex }) => new RegExp(regex).test(path));
  return matching.some(({ positive }) => positive) && !matching.some(({ positive }) => !positive);
}

test('the service worker excludes every back-end path of the contract from navigation, and only those', () => {
  const prefixes = backEndPrefixes();
  assert.deepEqual(prefixes, ['/api'], 'the contract declares its back-end path in servers');
  const { navigationUrls } = serviceWorkerConfig();
  assert.ok(navigationUrls, 'ngsw-config.json declares no navigationUrls');

  const addedExclusions = navigationUrls.filter(
    (pattern) => pattern.startsWith('!') && !ANGULAR_DEFAULT_EXCLUSIONS.includes(pattern),
  );

  assert.ok(navigationUrls.includes('/**'));
  for (const exclusion of ANGULAR_DEFAULT_EXCLUSIONS) {
    assert.ok(navigationUrls.includes(exclusion), `Angular's default exclusion ${exclusion} is kept`);
  }
  assert.deepEqual(addedExclusions, prefixes.flatMap((prefix) => [`!${prefix}`, `!${prefix}/**`]));
});

test('the built service worker lets back-end paths reach the server and keeps serving the application', () => {
  for (const path of ['/api', '/api/version', '/api/auth/magic-link']) {
    assert.equal(isNavigation(path), false, `${path} must reach the server, not index.html`);
  }
  for (const path of ['/', '/appel/42']) {
    assert.equal(isNavigation(path), true, `${path} is an application route, served from index.html`);
  }
  for (const path of ['/favicon.ico', '/manifest.webmanifest']) {
    assert.equal(isNavigation(path), false, `${path} is a file, served as before`);
  }
});

test('the service worker caches no back-end response', () => {
  assert.equal(serviceWorkerConfig().dataGroups, undefined, 'ngsw-config.json declares no dataGroups');
  const built = JSON.parse(readFileSync(BUILT_SERVICE_WORKER_MANIFEST, 'utf8'));
  assert.deepEqual(built.dataGroups, []);
});
