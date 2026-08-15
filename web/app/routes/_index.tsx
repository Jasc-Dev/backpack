import type { MetaFunction } from "@remix-run/node";

export const meta: MetaFunction = () => [
  { title: "Backpack" },
  { name: "description", content: "A local-first Markdown knowledge graph." },
];

export default function Index() {
  return (
    <div className="panel">
      <h1>Backpack</h1>
      <p>
        A local-first, Obsidian-style knowledge graph for your Markdown notes.
        Use the nav to browse your vault, search, or view the note graph.
      </p>
    </div>
  );
}
