import { json, type ActionFunctionArgs } from "@remix-run/node";
import { Form, useActionData } from "@remix-run/react";

import { api, type NoteSummary } from "~/lib/api";

export async function action({ request }: ActionFunctionArgs) {
  const formData = await request.formData();
  const query = String(formData.get("q") ?? "");
  if (!query.trim()) {
    return json({ results: [] as NoteSummary[], error: null as string | null });
  }
  try {
    const results = await api.search(query);
    return json({ results, error: null as string | null });
  } catch (err) {
    return json({
      results: [] as NoteSummary[],
      error: err instanceof Error ? err.message : "Search failed",
    });
  }
}

export default function Search() {
  const data = useActionData<typeof action>();

  return (
    <div className="panel">
      <h1>Search</h1>
      <Form method="post">
        <input type="text" name="q" placeholder="Search notes..." />
        <button type="submit">Search</button>
      </Form>
      {data?.error && <p>{data.error} (expected until the search endpoint exists)</p>}
      {data?.results && data.results.length > 0 && (
        <ul>
          {data.results.map((note) => (
            <li key={note.id}>{note.title}</li>
          ))}
        </ul>
      )}
    </div>
  );
}
