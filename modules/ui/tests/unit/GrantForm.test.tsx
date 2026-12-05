import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { GrantForm } from "@/components/GrantForm";
import { copy } from "@/lib/copy";

describe("GrantForm", () => {
  it("TC-UI-013 renders grant amount, grantee organization, multi-line purpose and submit", () => {
    render(<GrantForm onSubmit={vi.fn()} failed={false} pending={false} />);

    expect(screen.getByLabelText(copy.grantAmount)).toBeInTheDocument();
    expect(screen.getByLabelText(copy.granteeOrganization)).toBeInTheDocument();
    expect(screen.getByLabelText(copy.purpose).tagName).toBe("TEXTAREA");
    expect(screen.getByRole("button", { name: copy.submit })).toBeInTheDocument();
    expect(screen.queryByTestId("field-error")).not.toBeInTheDocument();
  });

  it("TC-UI-014 submits amount as a number with organization and purpose as typed", async () => {
    const onSubmit = vi.fn();
    render(<GrantForm onSubmit={onSubmit} failed={false} pending={false} />);

    await userEvent.type(screen.getByLabelText(copy.grantAmount), "15000");
    await userEvent.type(screen.getByLabelText(copy.granteeOrganization), "Red Cross");
    await userEvent.type(screen.getByLabelText(copy.purpose), "disaster relief");
    await userEvent.click(screen.getByRole("button", { name: copy.submit }));

    expect(onSubmit).toHaveBeenCalledWith({ amount: 15000, organization: "Red Cross", purpose: "disaster relief" });
  });

  it("TC-UI-015 an empty amount shows the field error slot and does not submit", async () => {
    const onSubmit = vi.fn();
    render(<GrantForm onSubmit={onSubmit} failed={false} pending={false} />);

    await userEvent.type(screen.getByLabelText(copy.granteeOrganization), "Red Cross");
    await userEvent.click(screen.getByRole("button", { name: copy.submit }));

    expect(onSubmit).not.toHaveBeenCalled();
    expect(screen.getByRole("alert")).toHaveTextContent(copy.fieldError);
  });

  it("TC-UI-016 shows the field error slot when the server failed the request, and disables submit while pending", () => {
    const { rerender } = render(<GrantForm onSubmit={vi.fn()} failed pending={false} />);
    expect(screen.getByRole("alert")).toHaveTextContent(copy.fieldError);

    rerender(<GrantForm onSubmit={vi.fn()} failed={false} pending />);
    expect(screen.getByRole("button", { name: copy.submit })).toBeDisabled();
  });
});
