import { useMemo, useState } from "react";

import { extractWikiLinks } from "~/lib/links";
import type { NoteDetail } from "~/lib/api";

/**
 * Minimal Markdown editor. Phase 0: plain textarea with live
 * `[[wiki link]]` detection. A real Markdown-aware editor (e.g.
 * CodeMirror) is a later enhancement — the link-extraction contract
 * here is what that upgrade needs to preserve.
 */
export function Editor({ note }: { note: NoteDetail }) {
  const [content, setContent] = useState(note.content);
  const links = useMemo(() => extractWikiLinks(content), [content]);

  return (
    <section className="panel" aria-label="editor">
      <h2>{note.title}</h2>
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        rows={20}
        style={{ width: "100%", fontFamily: "monospace" }}
      />
      <p>
        {links.length} link{links.length === 1 ? "" : "s"} detected
        {links.length > 0 && `: ${links.map((l) => l.target).join(", ")}`}
      </p>
    </section>
  );
}
