import { parseFailedRules } from "@/lib/failedRules";

describe("parseFailedRules", () => {
  it("TC-UI-002 pairs comma-separated ids with '; '-joined details in order", () => {
    expect(parseFailedRules("BR-001,BR-003", "first detail; second detail")).toEqual([
      { id: "BR-001", detail: "first detail" },
      { id: "BR-003", detail: "second detail" },
    ]);
  });

  it("TC-UI-003 returns an empty list when no rule failed", () => {
    expect(parseFailedRules("", "")).toEqual([]);
  });
});
