import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { PortalApp } from "@/components/PortalApp";
import { copy } from "@/lib/copy";
import { FAKE_PASSWORD, FAKE_TOKEN, FAKE_USER, approvedResult, jsonResponse, rejectedResult } from "./fixtures";

const fetchMock = vi.fn();

beforeEach(() => {
  fetchMock.mockReset();
  vi.stubGlobal("fetch", fetchMock);
});

afterEach(() => {
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

async function logIn() {
  fetchMock.mockResolvedValueOnce(jsonResponse(200, { token: FAKE_TOKEN }));
  await userEvent.type(screen.getByLabelText(copy.username), FAKE_USER);
  await userEvent.type(screen.getByLabelText(copy.password), FAKE_PASSWORD);
  await userEvent.click(screen.getByRole("button", { name: copy.login }));
}

async function fillAndSubmit(amount: string) {
  await userEvent.type(await screen.findByLabelText(copy.grantAmount), amount);
  await userEvent.type(screen.getByLabelText(copy.granteeOrganization), "Red Cross");
  await userEvent.type(screen.getByLabelText(copy.purpose), "disaster relief");
  await userEvent.click(screen.getByRole("button", { name: copy.submit }));
}

describe("PortalApp journey", () => {
  it("TC-UI-032 initial render shows the login form and not the grant form or result", () => {
    render(<PortalApp />);

    expect(screen.getByRole("heading", { level: 1, name: copy.loginTitle })).toBeInTheDocument();
    expect(screen.getByLabelText(copy.username)).toBeInTheDocument();
    expect(screen.getByLabelText(copy.password)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: copy.login })).toBeInTheDocument();
    expect(screen.queryByRole("heading", { level: 1, name: copy.formTitle })).not.toBeInTheDocument();
    expect(screen.queryByLabelText(copy.grantAmount)).not.toBeInTheDocument();
    expect(screen.queryByRole("button", { name: copy.submit })).not.toBeInTheDocument();
    expect(screen.queryByTestId("result-view")).not.toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("TC-UI-020 successful login shows the grant form instead of the login form", async () => {
    render(<PortalApp />);
    await logIn();

    expect(await screen.findByRole("heading", { level: 1, name: copy.formTitle })).toBeInTheDocument();
    expect(screen.queryByLabelText(copy.username)).not.toBeInTheDocument();
  });

  it("TC-UI-021 a failed login keeps the login form and shows the failure slot", async () => {
    render(<PortalApp />);
    fetchMock.mockResolvedValueOnce(jsonResponse(401, { code: "UNAUTHORIZED", message: "x" }));
    await userEvent.type(screen.getByLabelText(copy.username), FAKE_USER);
    await userEvent.type(screen.getByLabelText(copy.password), "wrong");
    await userEvent.click(screen.getByRole("button", { name: copy.login }));

    expect(await screen.findByRole("alert")).toHaveTextContent(copy.loginFailed);
    expect(screen.getByRole("heading", { level: 1, name: copy.loginTitle })).toBeInTheDocument();
  });

  it("TC-UI-022 a submitted grant shows the server result: Approved/Low, then Rejected/High with failed rules", async () => {
    render(<PortalApp />);
    await logIn();

    fetchMock.mockResolvedValueOnce(jsonResponse(201, approvedResult));
    await fillAndSubmit("15000");
    expect(await screen.findByTestId("outcome")).toHaveTextContent("Approved");
    expect(screen.getByTestId("risk-level")).toHaveTextContent("Low");
    const [, submitInit] = fetchMock.mock.calls[1];
    expect(submitInit.headers.Authorization).toBe(`Bearer ${FAKE_TOKEN}`);
    expect(JSON.parse(submitInit.body)).toEqual({ amount: 15000, organization: "Red Cross", purpose: "disaster relief" });

    fetchMock.mockResolvedValueOnce(jsonResponse(201, rejectedResult));
    await userEvent.clear(screen.getByLabelText(copy.grantAmount));
    await userEvent.type(screen.getByLabelText(copy.grantAmount), "30000");
    await userEvent.click(screen.getByRole("button", { name: copy.submit }));
    expect(await screen.findByText("Rejected")).toBeInTheDocument();
    expect(screen.getByTestId("risk-level")).toHaveTextContent("High");
    expect(screen.getByTestId("failed-rules")).toHaveTextContent("BR-001");
  });

  it("TC-UI-023 a server 400 shows the field error slot and no result", async () => {
    render(<PortalApp />);
    await logIn();

    fetchMock.mockResolvedValueOnce(
      jsonResponse(400, { code: "VALIDATION_ERROR", message: "Invalid fields: organization" }),
    );
    await fillAndSubmit("15000");

    expect(await screen.findByRole("alert")).toHaveTextContent(copy.fieldError);
    expect(screen.queryByTestId("result-view")).not.toBeInTheDocument();
  });

  it("TC-UI-024 a 401 on submit returns the user to login", async () => {
    render(<PortalApp />);
    await logIn();

    fetchMock.mockResolvedValueOnce(jsonResponse(401, { code: "UNAUTHORIZED", message: "x" }));
    await fillAndSubmit("15000");

    expect(await screen.findByRole("heading", { level: 1, name: copy.loginTitle })).toBeInTheDocument();
  });

  it("TC-UI-025 the bearer token is never rendered or written to the console", async () => {
    const consoleSpies = (["log", "info", "warn", "error", "debug"] as const).map((m) =>
      vi.spyOn(console, m).mockImplementation(() => undefined),
    );
    const { container } = render(<PortalApp />);
    await logIn();
    fetchMock.mockResolvedValueOnce(jsonResponse(201, approvedResult));
    await fillAndSubmit("15000");
    await screen.findByTestId("outcome");

    expect(container.innerHTML).not.toContain(FAKE_TOKEN);
    for (const spy of consoleSpies) {
      expect(JSON.stringify(spy.mock.calls)).not.toContain(FAKE_TOKEN);
    }
    expect(window.sessionStorage.length).toBe(0);
    expect(window.localStorage.length).toBe(0);
  });
});

describe("PortalApp submit failures (TC-UI-060)", () => {
  it("TC-UI-060 HTTP 500 (html body) then a network TypeError show the error slot, no result, form kept (FR-002)", async () => {
    render(<PortalApp />);
    await logIn();

    fetchMock.mockResolvedValueOnce(
      new Response("<html>", { status: 500, headers: { "Content-Type": "text/html" } }),
    );
    await fillAndSubmit("15000");

    const expectFailureState = async () => {
      expect(await screen.findByRole("alert")).toHaveTextContent(copy.fieldError);
      expect(screen.queryByTestId("result-view")).not.toBeInTheDocument();
      expect(screen.getByLabelText(copy.grantAmount)).toHaveValue(15000);
      expect(screen.getByLabelText(copy.granteeOrganization)).toHaveValue("Red Cross");
      expect(screen.getByLabelText(copy.purpose)).toHaveValue("disaster relief");
      expect(screen.queryByRole("heading", { level: 1, name: copy.loginTitle })).not.toBeInTheDocument();
    };
    await expectFailureState();
    expect(fetchMock.mock.calls[1][0]).toBe("/api/v1/grant-submissions");

    fetchMock.mockRejectedValueOnce(new TypeError("Failed to fetch"));
    await userEvent.click(screen.getByRole("button", { name: copy.submit }));
    await vi.waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(3));
    await expectFailureState();
  });
});
