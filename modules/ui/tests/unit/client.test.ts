import { ApiError, createGrantSubmission, login } from "@/lib/api/client";
import { FAKE_PASSWORD, FAKE_WRONG_PASSWORD, FAKE_TOKEN, FAKE_USER, approvedResult, jsonResponse } from "./fixtures";

const fetchMock = vi.fn();

beforeEach(() => {
  fetchMock.mockReset();
  vi.stubGlobal("fetch", fetchMock);
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("API client: login (operationId login)", () => {
  it("TC-UI-004 POSTs credentials as JSON to /api/v1/auth/login without an Authorization header", async () => {
    fetchMock.mockResolvedValue(jsonResponse(200, { token: FAKE_TOKEN }));

    const response = await login({ username: FAKE_USER, password: FAKE_PASSWORD });

    expect(response).toEqual({ token: FAKE_TOKEN });
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/v1/auth/login");
    expect(init.method).toBe("POST");
    expect(JSON.parse(init.body)).toEqual({ username: FAKE_USER, password: FAKE_PASSWORD });
    expect(init.headers.Authorization).toBeUndefined();
  });

  it("TC-UI-005 maps 401 UNAUTHORIZED to ApiError with status 401 and the contract code", async () => {
    fetchMock.mockResolvedValue(jsonResponse(401, { code: "UNAUTHORIZED", message: "x" }));

    await expect(login({ username: FAKE_USER, password: FAKE_WRONG_PASSWORD })).rejects.toMatchObject({
      name: "ApiError",
      status: 401,
      code: "UNAUTHORIZED",
    });
  });
});

describe("API client: createGrantSubmission (operationId createGrantSubmission)", () => {
  const request = { amount: 15000, organization: "Red Cross", purpose: "disaster relief" };

  it("TC-UI-006 POSTs only amount, organization and purpose with the bearer token and returns the typed record", async () => {
    fetchMock.mockResolvedValue(jsonResponse(201, approvedResult));

    const response = await createGrantSubmission(FAKE_TOKEN, request);

    expect(response).toEqual(approvedResult);
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe("/api/v1/grant-submissions");
    expect(init.headers.Authorization).toBe(`Bearer ${FAKE_TOKEN}`);
    expect(JSON.parse(init.body)).toEqual(request);
  });

  it("TC-UI-007 maps 400 VALIDATION_ERROR to ApiError", async () => {
    fetchMock.mockResolvedValue(
      jsonResponse(400, { code: "VALIDATION_ERROR", message: "Invalid fields: organization" }),
    );

    await expect(createGrantSubmission(FAKE_TOKEN, request)).rejects.toMatchObject({
      status: 400,
      code: "VALIDATION_ERROR",
    });
  });

  it("TC-UI-008 maps 401 on the protected operation to ApiError with status 401", async () => {
    fetchMock.mockResolvedValue(jsonResponse(401, { code: "UNAUTHORIZED", message: "x" }));

    await expect(createGrantSubmission(FAKE_TOKEN, request)).rejects.toMatchObject({ status: 401 });
  });

  it("TC-UI-009 non-JSON error bodies and network failures give ApiError with code null", async () => {
    fetchMock.mockResolvedValueOnce(new Response("<html>", { status: 500 }));
    await expect(createGrantSubmission(FAKE_TOKEN, request)).rejects.toMatchObject({ status: 500, code: null });

    fetchMock.mockRejectedValueOnce(new TypeError("fetch failed"));
    const error = await createGrantSubmission(FAKE_TOKEN, request).catch((e: unknown) => e);
    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 0, code: null });
  });
});
