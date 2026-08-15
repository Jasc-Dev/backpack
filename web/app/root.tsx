import {
  Links,
  Meta,
  Outlet,
  Scripts,
  ScrollRestoration,
} from "@remix-run/react";

import "./styles/app.css";

export function Layout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <head>
        <meta charSet="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <title>Backpack</title>
        <Meta />
        <Links />
      </head>
      <body>
        <div className="app-shell">
          <nav className="app-nav">
            <a href="/">Backpack</a>
            <a href="/vault">Vault</a>
            <a href="/search">Search</a>
            <a href="/graph">Graph</a>
            <a href="/settings">Settings</a>
          </nav>
          <main className="app-main">{children}</main>
        </div>
        <ScrollRestoration />
        <Scripts />
      </body>
    </html>
  );
}

export default function App() {
  return <Outlet />;
}
