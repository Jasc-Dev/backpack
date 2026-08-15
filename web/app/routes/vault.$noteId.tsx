import { json, type LoaderFunctionArgs } from "@remix-run/node";
import { useLoaderData } from "@remix-run/react";

import { api, type NoteDetail } from "~/lib/api";
import { BacklinksPanel } from "~/components/BacklinksPanel";
import { Editor } from "~/components/Editor";

export async function loader({ params }: LoaderFunctionArgs) {
  const noteId = params.noteId!;
  try {
    const note = await api.getNote(noteId);
    return json({ note, error: null as string | null });
  } catch (err) {
    // Expected until api/ implements GET /api/notes/:id (Phase 1).
    return json({
      note: null as NoteDetail | null,
      error: err instanceof Error ? err.message : "Failed to load note",
    });
  }
}

export default function NoteRoute() {
  const { note, error } = useLoaderData<typeof loader>();

  if (error || !note) {
    return (
      <div className="panel">
        <p>Couldn&apos;t load this note yet: {error}</p>
        <p>This is expected until the API&apos;s note endpoints are implemented.</p>
      </div>
    );
  }

  return (
    <>
      <Editor note={note} />
      <BacklinksPanel backlinks={note.backlinks} />
    </>
  );
}
