/**
 * Pure helper for working with `[[wiki links]]` in Markdown note content.
 *
 * The API is the source of truth for parsed links once a note is saved
 * (see api/.../domain), but the editor uses this client-side to highlight
 * links live as the user types, before the note round-trips through
 * the API.
 */

const WIKI_LINK_PATTERN = /\[\[([^\]|]+)(?:\|([^\]]+))?\]\]/g;

export interface WikiLink {
  /** The raw target inside the brackets, e.g. "Some Note" */
  target: string;
  /** Optional display text after a `|`, e.g. [[Some Note|shown text]] */
  label: string;
  /** Index in the source string where the match starts */
  index: number;
}

export function extractWikiLinks(content: string): WikiLink[] {
  const links: WikiLink[] = [];
  for (const match of content.matchAll(WIKI_LINK_PATTERN)) {
    const [, target, label] = match;
    links.push({
      target: target.trim(),
      label: (label ?? target).trim(),
      index: match.index ?? 0,
    });
  }
  return links;
}

export function uniqueLinkTargets(content: string): string[] {
  return Array.from(new Set(extractWikiLinks(content).map((l) => l.target)));
}
