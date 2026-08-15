export function BacklinksPanel({ backlinks }: { backlinks: string[] }) {
  return (
    <aside className="panel" aria-label="backlinks">
      <h2>Backlinks</h2>
      {backlinks.length === 0 ? (
        <p>No notes link here yet.</p>
      ) : (
        <ul>
          {backlinks.map((title) => (
            <li key={title}>{title}</li>
          ))}
        </ul>
      )}
    </aside>
  );
}
