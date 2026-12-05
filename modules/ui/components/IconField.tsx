import type { ReactNode } from "react";

interface IconFieldProps {
  id: string;
  label: string;
  /** login frame shows no visible label (placeholder only), so the label is visually hidden but still programmatic */
  labelHidden?: boolean;
  icon: ReactNode;
  children: ReactNode;
}

/** Label + light-grey input with a left icon block (mockup visual language). The control is passed as children. */
export function IconField({ id, label, labelHidden = false, icon, children }: IconFieldProps) {
  return (
    <div className="field">
      <label htmlFor={id} className={labelHidden ? "sr-only" : "field-label"}>
        {label}
      </label>
      <div className="field-row">
        <span className="field-icon">{icon}</span>
        {children}
      </div>
    </div>
  );
}
