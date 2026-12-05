"use client";

import { useState, type FormEvent } from "react";
import { copy } from "@/lib/copy";
import { IconField } from "./IconField";
import { LockIcon, UserIcon } from "./icons";

interface LoginFormProps {
  onSubmit: (username: string, password: string) => void;
  /** true after a failed login attempt (AC-011); shows the failure message slot */
  failed: boolean;
  pending: boolean;
}

/** FR-001, AC-001, AC-011. No remember-me and no forgot-password (DQ-006). */
export function LoginForm({ onSubmit, failed, pending }: LoginFormProps) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSubmit(username, password);
  }

  return (
    <section className="screen">
      <h1 className="screen-title">{copy.loginTitle}</h1>
      <form className="card" onSubmit={handleSubmit} noValidate aria-busy={pending}>
        <IconField id="username" label={copy.username} labelHidden icon={<UserIcon />}>
          <input
            id="username"
            name="username"
            type="text"
            autoComplete="username"
            placeholder={copy.username}
            value={username}
            onChange={(e) => setUsername(e.target.value)}
          />
        </IconField>
        <IconField id="password" label={copy.password} labelHidden icon={<LockIcon />}>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete="current-password"
            placeholder={copy.password}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </IconField>
        {failed && (
          <p className="error-slot" role="alert" data-testid="login-error">
            {copy.loginFailed}
          </p>
        )}
        <button type="submit" className="primary-button" disabled={pending}>
          {copy.login}
        </button>
      </form>
    </section>
  );
}
