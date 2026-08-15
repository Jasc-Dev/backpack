import { useEffect, useState } from "react";

import { api, type NoteSummary } from "~/lib/api";

/**
 * File-tree style browser for the vault. Phase 0: flat list fetched from
 * the API (falls back to an empty state if the endpoint isn't up yet).
 * Nested folders are a later enhancement once notes carry real paths.
 */
export function VaultTree() {
  const [notes, setNotes] = useState<NoteSummary[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    api
      .listNotes()
      .then((result) => {
        if (!cancelled) setNotes(result);
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof Error ? err.message : "Failed to load vault");
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <aside className="panel" aria-label="vault-tree">
      <h2>Vault</h2>
      {error && <p>Not connected to the API yet.</p>}
      {!error && !notes && <p>Loading...</p>}
      {notes && notes.length === 0 && <p>No notes yet.</p>}
      {notes && notes.length > 0 && (
        <ul>
          {notes.map((note) => (
            <li key={note.id}>{note.title}</li>
          ))}
        </ul>
      )}
    </aside>
  );
}
