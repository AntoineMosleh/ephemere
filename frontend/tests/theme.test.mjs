// Checks the "veillée" theme in the production build output (run `ng build` first),
// against the design tokens documented in docs/design/tokens.md, the source of truth (decision D3).
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import { extname, join, relative } from 'node:path';

const FRONTEND_DIR = join(import.meta.dirname, '..');
const BROWSER_OUTPUT_DIR = join(FRONTEND_DIR, 'dist', 'ephemere', 'browser');
const TOKENS_DOC = join(FRONTEND_DIR, '..', 'docs', 'design', 'tokens.md');
const SOURCE_DIR = join(FRONTEND_DIR, 'src');
const TOKENS_SOURCE = join(SOURCE_DIR, 'styles', 'tokens.scss');
// The meta theme-color must be a literal colour: the browser reads it before any CSS.
const LITERAL_COLOUR_ALLOWED = [TOKENS_SOURCE, join(SOURCE_DIR, 'index.html')];
const WCAG_NON_TEXT_CONTRAST = 3;
const WCAG_TEXT_CONTRAST = 4.5;
// Every colour Material paints inside a filled field, i.e. on --field-bg, compared with
// form-field/_m3-form-field.scss and select/_m3-select.scss (disabled states are exempt in WCAG).
// Left out: the resting and hover indicator line (the field is found by its lavender on --bg,
// WCAG 1.4.11, and that line borders --bg at 5.7:1), the state layer, native select options and
// the mat-select panel (drawn on --surface, not on the lavender).
// The focus line touches both the lavender and --bg, so no single colour reaches 3:1 on both:
// a focused field gets a ring on --bg instead (see the focus test).
const TEXT_ON_FIELD = [
  '--mat-form-field-filled-label-text-color',
  '--mat-form-field-filled-hover-label-text-color',
  '--mat-form-field-filled-focus-label-text-color',
  '--mat-form-field-filled-input-text-color',
  '--mat-form-field-filled-input-text-placeholder-color',
  '--mat-form-field-filled-error-label-text-color',
  '--mat-form-field-filled-error-hover-label-text-color',
  '--mat-form-field-filled-error-focus-label-text-color',
  '--mat-select-enabled-trigger-text-color',
  '--mat-select-placeholder-text-color',
];
const NON_TEXT_ON_FIELD = [
  '--mat-form-field-filled-caret-color',
  '--mat-form-field-filled-error-caret-color',
  '--mat-form-field-filled-focus-active-indicator-color',
  '--mat-form-field-filled-error-active-indicator-color',
  '--mat-form-field-filled-error-hover-active-indicator-color',
  '--mat-form-field-filled-error-focus-active-indicator-color',
  '--mat-form-field-leading-icon-color',
  '--mat-form-field-trailing-icon-color',
  '--mat-form-field-error-trailing-icon-color',
  '--mat-form-field-error-hover-trailing-icon-color',
  '--mat-form-field-error-focus-trailing-icon-color',
  '--mat-form-field-enabled-select-arrow-color',
  '--mat-form-field-focus-select-arrow-color',
  '--mat-select-enabled-arrow-color',
  '--mat-select-focused-arrow-color',
  '--mat-select-invalid-arrow-color',
];

function documentedColourTokens() {
  const doc = readFileSync(TOKENS_DOC, 'utf8');
  const colourSection = doc.split('## Couleurs')[1].split('\n## ')[0];
  const tokens = new Map();
  for (const row of colourSection.split('\n').filter((line) => line.startsWith('| `--'))) {
    const [nameCell, valueCell] = row.split('|').slice(1, 3);
    const names = [...nameCell.matchAll(/`(--[a-z0-9-]+)`/g)].map((match) => match[1]);
    const values = [...valueCell.matchAll(/`(#[0-9A-Fa-f]{6})`/g)].map((match) => match[1]);
    names.forEach((name, index) => tokens.set(name, values[index]));
  }
  return tokens;
}

function builtStylesheet() {
  const html = readFileSync(join(BROWSER_OUTPUT_DIR, 'index.html'), 'utf8');
  const href = html.match(/href="(styles-[A-Z0-9]+\.css)"/)[1];
  return readFileSync(join(BROWSER_OUTPUT_DIR, href), 'utf8');
}

function declares(css, property, value) {
  const escaped = `${property}:${value}`.replace(/[.*+?^${}()|[\]\\]/g, '\\$&').replace(':', ':\\s*');
  return new RegExp(escaped, 'i').test(css);
}

function relativeLuminance(hex) {
  const channels = [1, 3, 5].map((start) => parseInt(hex.slice(start, start + 2), 16) / 255);
  const [red, green, blue] = channels.map((channel) =>
    channel <= 0.03928 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4,
  );
  return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
}

function contrastRatio(firstHex, secondHex) {
  const [lighter, darker] = [relativeLuminance(firstHex), relativeLuminance(secondHex)].sort((a, b) => b - a);
  return (lighter + 0.05) / (darker + 0.05);
}

function filesUnder(directory) {
  return readdirSync(directory).flatMap((entry) => {
    const path = join(directory, entry);
    return statSync(path).isDirectory() ? filesUnder(path) : [path];
  });
}

test('every colour token of tokens.md is a global CSS variable with the documented value', () => {
  const css = builtStylesheet();
  const tokens = documentedColourTokens();

  assert.ok(tokens.size >= 20, `tokens.md colour table is read (${tokens.size} tokens found)`);
  for (const [name, value] of tokens) {
    assert.ok(declares(css, name, value), `${name} is declared as ${value}`);
  }
});

test('the Material system colours are derived from the tokens', () => {
  const css = builtStylesheet();

  assert.ok(declares(css, '--mat-sys-primary', 'var(--accent)'));
  assert.ok(declares(css, '--mat-sys-on-primary', 'var(--on-accent)'));
  assert.ok(declares(css, '--mat-sys-surface', 'var(--bg)'));
  assert.ok(declares(css, '--mat-sys-on-surface', 'var(--text)'));
});

test('the primary button is coral with dark text', () => {
  const css = builtStylesheet();

  assert.ok(declares(css, '--mat-button-filled-container-color', 'var(--accent)'));
  assert.ok(declares(css, '--mat-button-filled-label-text-color', 'var(--on-accent)'));
});

function tokenOf(css, property) {
  return css.match(new RegExp(`${property}:\\s*var\\((--[a-z0-9-]+)\\)`))?.[1];
}

function assertContrastOn(css, properties, background, minimum) {
  const tokens = documentedColourTokens();
  for (const property of properties) {
    const token = tokenOf(css, property);
    assert.ok(token, `${property} is set from a token`);
    const ratio = contrastRatio(tokens.get(token), tokens.get(background));
    assert.ok(ratio >= minimum, `${property} (${token}) contrasts ${ratio.toFixed(2)}:1 on ${background}`);
  }
}

test('text inside a field, error states included, contrasts at least 4.5:1 with the lavender', () => {
  assertContrastOn(builtStylesheet(), TEXT_ON_FIELD, '--field-bg', WCAG_TEXT_CONTRAST);
});

test('carets, indicator lines, icons and arrows inside a field contrast at least 3:1 with the lavender', () => {
  assertContrastOn(builtStylesheet(), NON_TEXT_ON_FIELD, '--field-bg', WCAG_NON_TEXT_CONTRAST);
});

test('the error message under a field contrasts at least 4.5:1 with the night background', () => {
  assertContrastOn(builtStylesheet(), ['--mat-form-field-error-text-color'], '--bg', WCAG_TEXT_CONTRAST);
});

test('form fields are lavender with a strong indicator line, through the official API only', () => {
  const css = builtStylesheet();

  assert.ok(declares(css, '--mat-form-field-filled-container-color', 'var(--field-bg)'));
  assert.ok(declares(css, '--mat-form-field-filled-active-indicator-color', 'var(--border-strong)'));
  assert.ok(declares(css, '--mat-form-field-filled-input-text-color', 'var(--field-text)'));
  assert.ok(declares(css, '--mat-form-field-filled-label-text-color', 'var(--field-muted)'));
  assert.doesNotMatch(css, /\.mdc-text-field--outlined[^{]*\{[^}]*var\(--field-bg\)/, 'no internal selector');
});

test('the page uses the night background and the cream text', () => {
  const css = builtStylesheet();

  assert.match(css, /body\{[^}]*background(-color)?:\s*var\(--bg\)/);
  assert.match(css, /body\{[^}]*color:\s*var\(--text\)/);
});

test('the theme is dark only, without light colours', () => {
  const css = builtStylesheet();

  assert.ok(declares(css, 'color-scheme', 'dark'));
  assert.doesNotMatch(css, /light-dark\(/);
});

test('titles use IM Fell English and text uses Alegreya Sans', () => {
  const css = builtStylesheet();

  assert.match(css, /h1[^{]*\{[^}]*font-family:[^;}]*IM Fell English/);
  assert.match(css, /body\{[^}]*font-family:[^;}]*Alegreya Sans/);
  assert.match(css, /--mat-sys-headline-large:[^;}]*IM Fell English/);
  assert.match(css, /--mat-sys-body-large:[^;}]*Alegreya Sans/);
});

test('both fonts are served by the application itself, never by a third party', () => {
  const css = builtStylesheet();
  const fontFaces = css.match(/@font-face\{[^}]*\}/g) ?? [];

  for (const family of ['IM Fell English', 'Alegreya Sans']) {
    const faces = fontFaces.filter((face) => face.includes(family));
    assert.ok(faces.length > 0, `${family} has a @font-face`);
    for (const url of faces.flatMap((face) => [...face.matchAll(/url\(["']?([^"')]+)["']?\)/g)].map((m) => m[1]))) {
      assert.doesNotMatch(url, /^(https?:)?\/\//, `${family} is not loaded from another host`);
      assert.ok(existsSync(join(BROWSER_OUTPUT_DIR, url.replace(/^\.?\//, ''))), `${url} is built`);
    }
  }
  for (const file of filesUnder(BROWSER_OUTPUT_DIR).filter((path) => ['.html', '.css', '.js'].includes(extname(path)))) {
    assert.doesNotMatch(readFileSync(file, 'utf8'), /fonts\.(googleapis|gstatic)\.com/, `${relative(BROWSER_OUTPUT_DIR, file)}`);
  }
});

test('global transitions and animations are disabled when the user reduces motion', () => {
  const reducedMotion = builtStylesheet().match(/@media\s*\(prefers-reduced-motion:\s*reduce\)\s*\{(.*?\})\}/s);

  assert.ok(reducedMotion, 'a prefers-reduced-motion: reduce block exists');
  assert.match(reducedMotion[1], /transition(-duration)?:\s*(none|0s)/);
  assert.match(reducedMotion[1], /animation(-duration)?:\s*(none|0s)/);
});

test('the keyboard focus indicator contrasts at least 3:1 with the background', () => {
  const css = builtStylesheet();
  const tokens = documentedColourTokens();
  const focusTokens = [
    css.match(/:focus-visible\{[^}]*outline:[^;}]*var\((--[a-z0-9-]+)\)/)?.[1],
    css.match(/--mat-focus-indicator-border-color:\s*var\((--[a-z0-9-]+)\)/)?.[1],
    css.match(/mat-form-field:focus-within\{[^}]*outline:[^;}]*var\((--[a-z0-9-]+)\)/)?.[1],
  ];

  for (const token of focusTokens) {
    assert.ok(token, 'the focus indicator colour comes from a token');
    const ratio = contrastRatio(tokens.get(token), tokens.get('--bg'));
    assert.ok(ratio >= WCAG_NON_TEXT_CONTRAST, `${token} contrasts ${ratio.toFixed(1)}:1 with --bg`);
  }
});

test('no colour is written outside the tokens', () => {
  const literalColour = /#[0-9a-f]{3,8}\b|\b(rgb|rgba|hsl|hsla)\(/i;
  const sources = filesUnder(SOURCE_DIR).filter(
    (path) => ['.scss', '.css', '.html', '.ts'].includes(extname(path)) && !LITERAL_COLOUR_ALLOWED.includes(path),
  );

  assert.ok(existsSync(TOKENS_SOURCE), `${relative(FRONTEND_DIR, TOKENS_SOURCE)} holds the tokens`);
  for (const path of sources) {
    assert.doesNotMatch(readFileSync(path, 'utf8'), literalColour, relative(FRONTEND_DIR, path));
  }
});
