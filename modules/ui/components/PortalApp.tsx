"use client";

import { useState } from "react";
import { ApiError, createGrantSubmission, login } from "@/lib/api/client";
import type { GrantSubmissionRequest, GrantSubmissionResponse } from "@/lib/api/types";
import { GrantForm } from "./GrantForm";
import { LoginForm } from "./LoginForm";
import { ResultView } from "./ResultView";

/**
 * SP-09 journey: login -> grant form -> result. The bearer token is held in component state only
 * (ASSUMPTION-UI-02, DQ-A2): never persisted, never logged. Reload returns to login (UIG-06 session behavior open).
 */
export function PortalApp() {
  const [token, setToken] = useState<string | null>(null);
  const [loginFailed, setLoginFailed] = useState(false);
  const [formFailed, setFormFailed] = useState(false);
  const [result, setResult] = useState<GrantSubmissionResponse | null>(null);
  const [pending, setPending] = useState(false);

  async function handleLogin(username: string, password: string) {
    setPending(true);
    setLoginFailed(false);
    try {
      const response = await login({ username, password });
      setToken(response.token);
    } catch {
      setLoginFailed(true);
    } finally {
      setPending(false);
    }
  }

  async function handleSubmit(request: GrantSubmissionRequest) {
    if (token === null) {
      return;
    }
    setPending(true);
    setFormFailed(false);
    setResult(null);
    try {
      setResult(await createGrantSubmission(token, request));
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        // ASSUMPTION-UI-03: an invalid token returns the user to login (FR-001: must log in before using the portal)
        setToken(null);
        setLoginFailed(false);
      } else {
        setFormFailed(true);
      }
    } finally {
      setPending(false);
    }
  }

  if (token === null) {
    return <LoginForm onSubmit={handleLogin} failed={loginFailed} pending={pending} />;
  }

  return (
    <>
      <GrantForm onSubmit={handleSubmit} failed={formFailed} pending={pending} />
      {result !== null && <ResultView result={result} />}
    </>
  );
}
