import { GraphView } from "~/components/GraphView";

export default function Graph() {
  return (
    <div className="panel">
      <h1>Graph</h1>
      <p>Visualizes how your notes link to each other.</p>
      <GraphView nodes={[]} edges={[]} />
    </div>
  );
}
