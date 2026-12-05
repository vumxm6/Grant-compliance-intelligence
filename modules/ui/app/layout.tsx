import type { Metadata } from "next";
import type { ReactNode } from "react";
import { copy } from "@/lib/copy";
import "./globals.css";

// Page title uses the login title placeholder: the app title is not specified (UIG-01, UIG-08 brand name).
export const metadata: Metadata = { title: copy.loginTitle };

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body>
        <main className="page">{children}</main>
      </body>
    </html>
  );
}
