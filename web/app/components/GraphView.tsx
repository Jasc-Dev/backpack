export interface GraphNode {
  id: string;
  title: string;
}

export interface GraphEdge {
  source: string;
  target: string;
}

/**
 * Phase 0 placeholder: renders nodes/edges as plain text. A real force-
 * directed layout (e.g. d3-force or a canvas renderer) replaces this
 * once the API returns a full link graph (Phase 2).
 */
export function GraphView({ nodes, edges }: { nodes: GraphNode[]; edges: GraphEdge[] }) {
  if (nodes.length === 0) {
    return <p>No notes to visualize yet.</p>;
  }

  return (
    <div>
      <p>{nodes.length} notes, {edges.length} links</p>
    </div>
  );
}
