interface StatusBadgeProps {
  /** literal BRD term to display: Approved, Rejected, Low or High */
  text: string;
  tone: "positive" | "negative";
  testId: string;
}

/** Outcome or risk badge. Status color is never the only cue: the text is always shown (rule 04 accessibility). */
export function StatusBadge({ text, tone, testId }: StatusBadgeProps) {
  return (
    <span className={`badge badge-${tone}`} data-testid={testId}>
      {text}
    </span>
  );
}
