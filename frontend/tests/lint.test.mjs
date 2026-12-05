// Checks that the linter enforces the project's rules on TypeScript sources.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { join } from 'node:path';

const FRONTEND_DIR = join(import.meta.dirname, '..');
// The locally installed binary, never `npx`: a test must not download a package.
const ESLINT_BIN = join(FRONTEND_DIR, 'node_modules', 'eslint', 'bin', 'eslint.js');

function lintSource(source) {
  return spawnSync(
    process.execPath,
    [ESLINT_BIN, '--stdin', '--stdin-filename', 'src/app/lint-probe.ts'],
    { cwd: FRONTEND_DIR, input: source, encoding: 'utf8' },
  );
}

test('the linter reports an error on an explicit any', () => {
  const result = lintSource('export const value: any = 1;\n');

  assert.equal(result.status, 1, result.stderr);
  assert.match(result.stdout, /@typescript-eslint\/no-explicit-any/);
});

test('the linter accepts typed code', () => {
  const result = lintSource('export function double(value: number): number {\n  return value * 2;\n}\n');

  assert.equal(result.status, 0, result.stdout + result.stderr);
});
