// Checks that the end-to-end test code gets the same guards as the application code: linted by `npm run lint`
// and type-checked in strict mode, since Playwright strips the types without checking them.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { join, matchesGlob } from 'node:path';

const FRONTEND_DIR = join(import.meta.dirname, '..');
const E2E_TSCONFIG = 'tsconfig.e2e.json';
// The locally installed binary, never `npx`: a test must not download a package.
const TSC_BIN = join(FRONTEND_DIR, 'node_modules', 'typescript', 'bin', 'tsc');
const E2E_SOURCES = ['e2e/home.spec.ts', 'playwright.config.ts'];

test('npm run lint covers the end-to-end tests and their configuration', () => {
  const workspace = JSON.parse(readFileSync(join(FRONTEND_DIR, 'angular.json'), 'utf8'));
  const { lintFilePatterns } = workspace.projects.ephemere.architect.lint.options;

  for (const source of E2E_SOURCES) {
    assert.ok(
      lintFilePatterns.some((pattern) => matchesGlob(source, pattern)),
      `${source} is not linted by ng lint`,
    );
  }
});

test('the end-to-end tests and their configuration compile in strict mode', () => {
  assert.ok(existsSync(join(FRONTEND_DIR, E2E_TSCONFIG)), `${E2E_TSCONFIG} does not exist`);
  const config = JSON.parse(readFileSync(join(FRONTEND_DIR, E2E_TSCONFIG), 'utf8'));
  assert.equal(config.extends, './tsconfig.json', 'the strict options of tsconfig.json apply');

  const result = spawnSync(process.execPath, [TSC_BIN, '-p', E2E_TSCONFIG, '--noEmit', '--listFiles'], {
    cwd: FRONTEND_DIR,
    encoding: 'utf8',
  });

  assert.equal(result.status, 0, result.stdout + result.stderr);
  for (const source of E2E_SOURCES) {
    assert.ok(result.stdout.includes(source), `${source} is not type-checked`);
  }
});
