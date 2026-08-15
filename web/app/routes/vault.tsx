import { Outlet } from "@remix-run/react";

import { VaultTree } from "~/components/VaultTree";

/**
 * Layout route for the vault browser: a file tree on the left, the
 * active note (editor + backlinks) rendered by the child route on the
 * right. See app/routes/vault._index.tsx and vault.$noteId.tsx.
 */
export default function VaultLayout() {
  return (
    <div className="vault-layout">
      <VaultTree />
      <Outlet />
      <div className="panel" aria-label="placeholder-right-rail" />
    </div>
  );
}
