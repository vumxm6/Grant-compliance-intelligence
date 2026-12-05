// DQ-API-10 / ASSUMPTION-UI-01: the API has no CORS configuration, so the browser calls same-origin /api/*
// and Next.js proxies it to the API host. The API base URL comes from the API_BASE_URL environment variable.
const apiBase = process.env.API_BASE_URL ?? "http://localhost:8080";

/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  poweredByHeader: false,
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${apiBase}/api/:path*` }];
  },
};

export default nextConfig;
