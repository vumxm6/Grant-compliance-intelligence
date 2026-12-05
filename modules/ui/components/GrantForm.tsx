"use client";

import { useState, type FormEvent } from "react";
import { copy } from "@/lib/copy";
import type { GrantSubmissionRequest } from "@/lib/api/types";
import { IconField } from "./IconField";
import { AmountIcon, OrganizationIcon, PurposeIcon } from "./icons";

interface GrantFormProps {
  onSubmit: (request: GrantSubmissionRequest) => void;
  /** true when the server rejected or failed the request; shows the field error slot */
  failed: boolean;
  pending: boolean;
}

/**
 * FR-002. Captures grant amount, grantee organization and purpose. No business rules here (BR-001..BR-004 live in
 * the API). The only client check is the schema boundary: amount must be a number (contract type: number).
 */
export function GrantForm({ onSubmit, failed, pending }: GrantFormProps) {
  const [amount, setAmount] = useState("");
  const [organization, setOrganization] = useState("");
  const [purpose, setPurpose] = useState("");
  const [amountInvalid, setAmountInvalid] = useState(false);

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const trimmed = amount.trim();
    const parsed = Number(trimmed);
    if (trimmed === "" || !Number.isFinite(parsed)) {
      setAmountInvalid(true);
      return;
    }
    setAmountInvalid(false);
    onSubmit({ amount: parsed, organization, purpose });
  }

  const showError = failed || amountInvalid;

  return (
    <section className="screen">
      <h1 className="screen-title">{copy.formTitle}</h1>
      <form className="card" onSubmit={handleSubmit} noValidate aria-busy={pending}>
        <IconField id="amount" label={copy.grantAmount} icon={<AmountIcon />}>
          <input
            id="amount"
            name="amount"
            type="number"
            step="any"
            inputMode="decimal"
            placeholder={copy.amountPlaceholder}
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
          />
        </IconField>
        <IconField id="organization" label={copy.granteeOrganization} icon={<OrganizationIcon />}>
          <input
            id="organization"
            name="organization"
            type="text"
            placeholder={copy.organizationPlaceholder}
            value={organization}
            onChange={(e) => setOrganization(e.target.value)}
          />
        </IconField>
        <IconField id="purpose" label={copy.purpose} icon={<PurposeIcon />}>
          <textarea
            id="purpose"
            name="purpose"
            rows={4}
            placeholder={copy.purposePlaceholder}
            value={purpose}
            onChange={(e) => setPurpose(e.target.value)}
          />
        </IconField>
        {showError && (
          <p className="error-slot" role="alert" data-testid="field-error">
            {copy.fieldError}
          </p>
        )}
        <button type="submit" className="primary-button" disabled={pending}>
          {copy.submit}
        </button>
      </form>
    </section>
  );
}
