// @vitest-environment node
import { readdirSync, readFileSync, statSync } from "node:fs";
import { extname, join, relative, sep } from "node:path";
import { fileURLToPath } from "node:url";

/**
 * TC-NFR-002 (NFR-003): every UI network call goes to /api/v1 through the one client module.
 * Structural scan of .ts/.tsx under app, components and lib (tests are outside these folders).
 */
const ROOT = fileURLToPath(new URL("../../", import.meta.url));
const CLIENT = ["lib", "api", "client.ts"].join("/");

function listSources(dir: string): string[] {
  const out: string[] = [];
  for (const name of readdirSync(dir)) {
    const full = join(dir, name);
    if (statSync(full).isDirectory()) {
      if (name !== "node_modules" && name !== ".next") out.push(...listSources(full));
    } else if ([".ts", ".tsx"].includes(extname(name))) {
      out.push(full);
    }
  }
  return out;
}

const files = ["app", "components", "lib"].flatMap((d) => listSources(join(ROOT, d)));
const rel = (f: string) => relative(ROOT, f).split(sep).join("/");

describe("NFR-003 network boundary", () => {
  it("TC-NFR-002 fetch/XMLHttpRequest only in lib/api/client.ts, URLs under /api/v1, no absolute hosts", () => {
    expect(files.length).toBeGreaterThan(0);
    expect(files.map(rel)).toContain(CLIENT);

    const violations: string[] = [];
    let fetchCalls = 0;
    for (const file of files) {
      const text = readFileSync(file, "utf8");
      const name = rel(file);
      if (/\bXMLHttpRequest\b/.test(text)) violations.push(`${name}: XMLHttpRequest`);
      for (const m of text.matchAll(/\bfetch\s*\(([^\n]*)/g)) {
        fetchCalls++;
        if (name !== CLIENT) violations.push(`${name}: fetch( outside the client module`);
        const arg = m[1].trim();
        if (!/^`\$\{BASE_PATH\}(\/|\$\{path\})/.test(arg) && !/^["'`]\/api\/v1\//.test(arg)) {
          violations.push(`${name}: fetch URL is not a /api/v1 path: ${arg.slice(0, 60)}`);
        }
      }
      if (/https?:\/\//i.test(text)) violations.push(`${name}: absolute http(s):// URL`);
      if (/guidestar|openai|anthropic|jdbc:|postgres(ql)?:\/\/|mongodb(\+srv)?:\/\//i.test(text)) {
        violations.push(`${name}: reference to a database, AI provider or GuideStar host`);
      }
    }

    // BASE_PATH used by the client must itself be the /api/v1 path.
    const client = readFileSync(join(ROOT, CLIENT), "utf8");
    expect(client).toMatch(/const BASE_PATH\s*=\s*["']\/api\/v1["']/);
    expect(fetchCalls).toBeGreaterThan(0);
    // The shared post(path, ...) helper builds the URL as BASE_PATH + path: every path literal must start with "/".
    const paths = [...client.matchAll(/\bpost<[^>]*>\(\s*(["'`][^"'`]*["'`])/g)].map((m) => m[1]);
    expect(paths.length).toBeGreaterThan(0);
    for (const p of paths) {
      if (!/^["'`]\/[a-z]/.test(p)) violations.push(`${CLIENT}: request path does not start with "/": ${p}`);
    }
    expect(violations).toEqual([]);
  });
});
