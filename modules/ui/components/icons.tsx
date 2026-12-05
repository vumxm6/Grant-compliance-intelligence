// Decorative inline icons (aria-hidden). Original drawings; no reference assets copied.
const common = { width: 18, height: 18, viewBox: "0 0 24 24", fill: "currentColor", "aria-hidden": true } as const;

export function UserIcon() {
  return (
    <svg {...common}>
      <circle cx="12" cy="8" r="4" />
      <path d="M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7z" />
    </svg>
  );
}

export function LockIcon() {
  return (
    <svg {...common}>
      <rect x="5" y="11" width="14" height="10" rx="1" />
      <path d="M8 11V8a4 4 0 0 1 8 0v3" fill="none" stroke="currentColor" strokeWidth="2" />
    </svg>
  );
}

export function AmountIcon() {
  return (
    <svg {...common}>
      <rect x="3" y="6" width="18" height="12" rx="1" />
    </svg>
  );
}

export function OrganizationIcon() {
  return (
    <svg {...common}>
      <path d="M12 3 3 11h2v9h5v-6h4v6h5v-9h2z" />
    </svg>
  );
}

export function PurposeIcon() {
  return (
    <svg {...common}>
      <path d="M5 7h14v2H5zm0 4h14v2H5zm0 4h9v2H5z" />
    </svg>
  );
}
