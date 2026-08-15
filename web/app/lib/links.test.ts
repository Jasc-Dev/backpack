import { describe, expect, it } from "vitest";

import { extractWikiLinks, uniqueLinkTargets } from "./links";

describe("extractWikiLinks", () => {
  it("returns an empty array for content with no links", () => {
    expect(extractWikiLinks("just plain text")).toEqual([]);
  });

  it("extracts a simple wiki link", () => {
    const links = extractWikiLinks("See [[Project Ideas]] for more.");
    expect(links).toHaveLength(1);
    expect(links[0].target).toBe("Project Ideas");
    expect(links[0].label).toBe("Project Ideas");
  });

  it("extracts a piped wiki link with a custom label", () => {
    const links = extractWikiLinks("See [[Project Ideas|ideas]] for more.");
    expect(links[0].target).toBe("Project Ideas");
    expect(links[0].label).toBe("ideas");
  });

  it("extracts multiple links", () => {
    const links = extractWikiLinks("[[A]] and [[B]] and [[A]] again");
    expect(links.map((l) => l.target)).toEqual(["A", "B", "A"]);
  });
});

describe("uniqueLinkTargets", () => {
  it("de-duplicates repeated targets", () => {
    expect(uniqueLinkTargets("[[A]] and [[B]] and [[A]] again")).toEqual(["A", "B"]);
  });
});
