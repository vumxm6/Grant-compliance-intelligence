import { BRD_TERMS, copy } from "@/lib/copy";

describe("copy", () => {
  it("TC-UI-001 every string is a BRD term or a bracketed placeholder; no remember-me or forgot-password copy", () => {
    const brd: readonly string[] = BRD_TERMS;
    for (const [key, value] of Object.entries(copy)) {
      const isPlaceholder = /^\[.+\]$/.test(value);
      expect(isPlaceholder || brd.includes(value), `copy.${key}`).toBe(true);
    }
    expect(Object.keys(copy).join(" ").toLowerCase()).not.toMatch(/remember|forgot/);
  });
});
