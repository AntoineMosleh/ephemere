// Checks the production build output (run `ng build` first): what the browser really receives.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';

const BROWSER_OUTPUT_DIR = join(import.meta.dirname, '..', 'dist', 'ephemere', 'browser');
const NIGHT_COLOR = '#170E1C';

function readOutput(fileName) {
  return readFileSync(join(BROWSER_OUTPUT_DIR, fileName), 'utf8');
}

function readManifest() {
  return JSON.parse(readOutput('manifest.webmanifest'));
}

test('index.html declares French as the page language', () => {
  assert.match(readOutput('index.html'), /<html[^>]*\slang="fr"/);
});

test('index.html is titled Éphémère', () => {
  assert.match(readOutput('index.html'), /<title>Éphémère<\/title>/);
});

test('index.html links the web app manifest', () => {
  assert.match(readOutput('index.html'), /<link[^>]*rel="manifest"[^>]*href="manifest\.webmanifest"/);
});

test('index.html contains no inline script, to stay compatible with a strict CSP', () => {
  const html = readOutput('index.html');

  const inlineScripts = html.match(/<script(?![^>]*\ssrc=)[^>]*>/g) ?? [];
  const inlineEventHandlers = html.match(/\son[a-z]+=/g) ?? [];

  assert.deepEqual(inlineScripts, []);
  assert.deepEqual(inlineEventHandlers, []);
});

test('the manifest names the app Éphémère, in French', () => {
  const manifest = readManifest();

  assert.equal(manifest.name, 'Éphémère');
  assert.equal(manifest.short_name, 'Éphémère');
  assert.equal(manifest.lang, 'fr');
});

test('the manifest uses the night color for theme and background', () => {
  const manifest = readManifest();

  assert.equal(manifest.theme_color, NIGHT_COLOR);
  assert.equal(manifest.background_color, NIGHT_COLOR);
});

test('the manifest makes the app installable as a standalone app with icons', () => {
  const manifest = readManifest();

  assert.equal(manifest.display, 'standalone');
  assert.ok(manifest.icons.length > 0, 'at least one icon is declared');
  for (const icon of manifest.icons) {
    assert.ok(existsSync(join(BROWSER_OUTPUT_DIR, icon.src)), `icon ${icon.src} is built`);
  }
});

test('the service worker and its configuration are built', () => {
  assert.ok(existsSync(join(BROWSER_OUTPUT_DIR, 'ngsw-worker.js')), 'ngsw-worker.js is built');
  assert.ok(existsSync(join(BROWSER_OUTPUT_DIR, 'ngsw.json')), 'ngsw.json is built');
});
