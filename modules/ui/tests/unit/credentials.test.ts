// @vitest-environment node
import { readdirSync, readFileSync, statSync } from "node:fs";
import { basename, extname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { FAKE_CREDENTIAL_MARKER } from "./fixtures";

/**
 * TC-UI-034 / NFR-004 guard: no hard-coded credentials under modules/ui.
 *
 * Scans every text file (excluding node_modules, .next, lockfiles, binaries, and this file) line by line and flags:
 *   1. E2E_USER / E2E_PASSWORD assigned a non-empty value (`KEY=value`, `KEY = "value"`, `KEY: "value"`).
 *   2. Any key whose name contains password, passwd, pwd or secret assigned a quoted literal (`key = "x"`, `key: "x"`).
 * Allowed values: empty, the single fake marker FAKE_CREDENTIAL_MARKER (tests/unit/fixtures.ts), and bracketed copy
 * placeholders such as "[Password]" (UI label text, not a credential). Reads from process.env are never flagged.
 */
const ROOT = fileURLToPath(new URL("../../", import.meta.url));
const SKIP_DIRS = new Set(["node_modules", ".next"]);
const SKIP_FILES = new Set(["package-lock.json", "credentials.test.ts"]);
const SKIP_EXT = new Set([".png", ".jpg", ".jpeg", ".gif", ".ico", ".woff", ".woff2", ".tsbuildinfo"]);

const ENV_KEY = /^\s*(?:export\s+)?(E2E_USER|E2E_PASSWORD)\s*[:=]\s*(\S.*?)\s*[,;]?\s*$/;
const LITERAL_KEY = /\b([A-Za-z0-9_]*(?:password|passwd|pwd|secret)[A-Za-z0-9_]*)\s*[:=]\s*(["'`])((?:(?!\2).)+)\2/i;

function listFiles(dir: string): string[] {
  const out: string[] = [];
  for (const name of readdirSync(dir)) {
    const full = join(dir, name);
    if (statSync(full).isDirectory()) {
      if (!SKIP_DIRS.has(name)) out.push(...listFiles(full));
    } else if (!SKIP_FILES.has(name) && !SKIP_EXT.has(extname(name).toLowerCase())) {
      out.push(full);
    }
  }
  return out;
}

function allowed(value: string): boolean {
  const v = value.replace(/^["'`]|["'`]$/g, "");
  return v === "" || v === FAKE_CREDENTIAL_MARKER || /^\[[^\]]*\]$/.test(v);
}

describe("NFR-004 no hard-coded credentials", () => {
  it("TC-UI-034 no file under modules/ui assigns a literal credential other than the fake marker", () => {
    const files = listFiles(ROOT);
    expect(files.length).toBeGreaterThan(0);

    const violations: string[] = [];
    for (const file of files) {
      const lines = readFileSync(file, "utf8").split(/\r?\n/);
      lines.forEach((line, i) => {
        const env = ENV_KEY.exec(line);
        if (env && !/^process\.env/.test(env[2]) && !allowed(env[2])) {
          violations.push(`${basename(file)}:${i + 1} ${env[1]}`);
        }
        const lit = LITERAL_KEY.exec(line);
        if (lit && !allowed(lit[3])) {
          violations.push(`${basename(file)}:${i + 1} ${lit[1]}`);
        }
      });
    }
    // Only key names and locations are reported, never the matched values.
    expect(violations).toEqual([]);
  });
});
