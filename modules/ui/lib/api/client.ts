import type {
  ErrorCode,
  ErrorResponse,
  GrantSubmissionRequest,
  GrantSubmissionResponse,
  LoginRequest,
  LoginResponse,
} from "./types";

// Same-origin path; next.config.mjs rewrites /api/* to the API host (DQ-API-10, ASSUMPTION-UI-01).
const BASE_PATH = "/api/v1";

const ERROR_CODES: readonly string[] = [
  "VALIDATION_ERROR",
  "UNAUTHORIZED",
  "NOT_FOUND",
  "NOT_REJECTED",
  "AI_UNAVAILABLE",
  "INTERNAL_ERROR",
];

/** Non-2xx or unreachable API. `status` is 0 when no response arrived. `code` is null when the body is not an ErrorResponse. */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly code: ErrorCode | null,
  ) {
    super(code ?? `HTTP ${status}`);
    this.name = "ApiError";
  }
}

async function toApiError(res: Response): Promise<ApiError> {
  let code: ErrorCode | null = null;
  try {
    const body = (await res.json()) as Partial<ErrorResponse>;
    if (typeof body.code === "string" && ERROR_CODES.includes(body.code)) {
      code = body.code as ErrorCode;
    }
  } catch {
    // body is not JSON: leave code null
  }
  return new ApiError(res.status, code);
}

async function post<T>(path: string, body: unknown, token?: string): Promise<T> {
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  let res: Response;
  try {
    res = await fetch(`${BASE_PATH}${path}`, { method: "POST", headers, body: JSON.stringify(body) });
  } catch {
    throw new ApiError(0, null);
  }
  if (!res.ok) {
    throw await toApiError(res);
  }
  return (await res.json()) as T;
}

/** operationId: login (POST /api/v1/auth/login), unauthenticated. FR-001, AC-001, AC-011. */
export function login(request: LoginRequest): Promise<LoginResponse> {
  return post<LoginResponse>("/auth/login", request);
}

/** operationId: createGrantSubmission (POST /api/v1/grant-submissions), bearer token. FR-002, FR-004..FR-006. */
export function createGrantSubmission(
  token: string,
  request: GrantSubmissionRequest,
): Promise<GrantSubmissionResponse> {
  return post<GrantSubmissionResponse>("/grant-submissions", request, token);
}
