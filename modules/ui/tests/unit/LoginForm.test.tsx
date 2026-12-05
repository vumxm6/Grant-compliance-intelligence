import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { LoginForm } from "@/components/LoginForm";
import { copy } from "@/lib/copy";
import { FAKE_PASSWORD, FAKE_USER } from "./fixtures";

describe("LoginForm", () => {
  it("TC-UI-010 renders username, password and login button; no remember-me or forgot-password", () => {
    render(<LoginForm onSubmit={vi.fn()} failed={false} pending={false} />);

    expect(screen.getByRole("heading", { level: 1, name: copy.loginTitle })).toBeInTheDocument();
    expect(screen.getByLabelText(copy.username)).toBeInTheDocument();
    expect(screen.getByLabelText(copy.password)).toHaveAttribute("type", "password");
    expect(screen.getByRole("button", { name: copy.login })).toBeInTheDocument();
    expect(screen.queryByRole("checkbox")).not.toBeInTheDocument();
    expect(screen.queryByRole("link")).not.toBeInTheDocument();
  });

  it("TC-UI-011 submits the entered username and password", async () => {
    const onSubmit = vi.fn();
    render(<LoginForm onSubmit={onSubmit} failed={false} pending={false} />);

    await userEvent.type(screen.getByLabelText(copy.username), FAKE_USER);
    await userEvent.type(screen.getByLabelText(copy.password), FAKE_PASSWORD);
    await userEvent.click(screen.getByRole("button", { name: copy.login }));

    expect(onSubmit).toHaveBeenCalledWith(FAKE_USER, FAKE_PASSWORD);
  });

  it("TC-UI-012 shows the login failure slot only after a failed attempt", () => {
    const { rerender } = render(<LoginForm onSubmit={vi.fn()} failed={false} pending={false} />);
    expect(screen.queryByTestId("login-error")).not.toBeInTheDocument();

    rerender(<LoginForm onSubmit={vi.fn()} failed pending={false} />);
    expect(screen.getByRole("alert")).toHaveTextContent(copy.loginFailed);
  });
});
