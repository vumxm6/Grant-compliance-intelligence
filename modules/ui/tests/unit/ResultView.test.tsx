import { render, screen, within } from "@testing-library/react";
import { ResultView } from "@/components/ResultView";
import { copy } from "@/lib/copy";
import { approvedResult, rejectedResult } from "./fixtures";

describe("ResultView", () => {
  it("TC-UI-017 Rejected shows Rejected, High and the failed-rules list with id and detail", () => {
    render(<ResultView result={rejectedResult} />);

    expect(screen.getByText(copy.outcome)).toBeInTheDocument();
    expect(screen.getByText(copy.riskLevel)).toBeInTheDocument();
    expect(screen.getByTestId("outcome")).toHaveTextContent("Rejected");
    expect(screen.getByTestId("risk-level")).toHaveTextContent("High");
    expect(screen.getByRole("heading", { name: copy.failedRules })).toBeInTheDocument();
    const items = within(screen.getByTestId("failed-rules")).getAllByRole("listitem");
    expect(items).toHaveLength(1);
    expect(items[0]).toHaveTextContent("BR-001");
    expect(items[0]).toHaveTextContent("Grant amount must be less than or equal to 25000");
  });

  it("TC-UI-033 two or more failed rules render as separate list items, each with id and detail", () => {
    const multi = {
      ...rejectedResult,
      failedRules: "BR-001,BR-002",
      failedRuleDetails: "detail for first rule; detail for second rule",
    };
    render(<ResultView result={multi} />);

    const items = within(screen.getByTestId("failed-rules")).getAllByRole("listitem");
    expect(items).toHaveLength(2);
    expect(items[0]).toHaveTextContent("BR-001");
    expect(items[0]).toHaveTextContent("detail for first rule");
    expect(items[0]).not.toHaveTextContent("BR-002");
    expect(items[1]).toHaveTextContent("BR-002");
    expect(items[1]).toHaveTextContent("detail for second rule");
    expect(items[1]).not.toHaveTextContent("BR-001");
  });

  it("TC-UI-018 Approved shows Approved and Low and no failed-rules list", () => {
    render(<ResultView result={approvedResult} />);

    expect(screen.getByTestId("outcome")).toHaveTextContent("Approved");
    expect(screen.getByTestId("risk-level")).toHaveTextContent("Low");
    expect(screen.queryByTestId("failed-rules")).not.toBeInTheDocument();
    expect(screen.queryByText(copy.failedRules)).not.toBeInTheDocument();
  });

  it("TC-UI-019 a null or absent risk leaves the risk slot empty and still shows the outcome", () => {
    const { rerender } = render(<ResultView result={{ ...rejectedResult, riskLevel: null }} />);
    expect(screen.getByTestId("outcome")).toHaveTextContent("Rejected");
    expect(screen.getByTestId("risk-slot")).toBeEmptyDOMElement();

    const { riskLevel: _omitted, ...withoutRisk } = rejectedResult;
    rerender(<ResultView result={withoutRisk} />);
    expect(screen.getByTestId("risk-slot")).toBeEmptyDOMElement();
    expect(screen.queryByTestId("risk-level")).not.toBeInTheDocument();
  });
});

describe("ResultView multi-rule details (TC-UI-056)", () => {
  it("TC-UI-056 three different failed rules render as three items with exact details (FR-005, BR-002, BR-003, BR-004, AC-003, AC-010, AC-013)", () => {
    const rejected = {
      ...rejectedResult,
      outcome: "Rejected" as const,
      riskLevel: "High" as const,
      failedRules: "BR-002,BR-003,BR-004",
      failedRuleDetails:
        "Only approved organizations may receive grants; Grants may not fund political activities; Annual donor limit of 500000 would be exceeded",
    };
    render(<ResultView result={rejected} />);

    const items = within(screen.getByTestId("failed-rules")).getAllByRole("listitem");
    expect(items).toHaveLength(3);
    expect(items[0]).toHaveTextContent("BR-002");
    expect(items[0]).toHaveTextContent("Only approved organizations may receive grants");
    expect(items[1]).toHaveTextContent("BR-003");
    expect(items[1]).toHaveTextContent("Grants may not fund political activities");
    expect(items[2]).toHaveTextContent("BR-004");
    expect(items[2]).toHaveTextContent("Annual donor limit of 500000 would be exceeded");
  });
});
