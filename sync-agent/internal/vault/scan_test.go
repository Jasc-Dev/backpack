package vault

import (
	"os"
	"path/filepath"
	"testing"
)

func writeFile(t *testing.T, dir, name, content string) {
	t.Helper()
	path := filepath.Join(dir, name)
	if err := os.MkdirAll(filepath.Dir(path), 0o755); err != nil {
		t.Fatalf("mkdir: %v", err)
	}
	if err := os.WriteFile(path, []byte(content), 0o644); err != nil {
		t.Fatalf("write file: %v", err)
	}
}

func TestScanFindsMarkdownFilesOnly(t *testing.T) {
	dir := t.TempDir()
	writeFile(t, dir, "note-a.md", "# A")
	writeFile(t, dir, "note-b.md", "# B")
	writeFile(t, dir, "attachment.png", "not markdown")
	writeFile(t, dir, "sub/nested.md", "# Nested")

	files, err := Scan(dir)
	if err != nil {
		t.Fatalf("Scan returned error: %v", err)
	}

	if len(files) != 3 {
		t.Fatalf("expected 3 markdown files, got %d: %+v", len(files), files)
	}

	want := []string{"note-a.md", "note-b.md", "sub/nested.md"}
	for i, w := range want {
		if files[i].RelPath != w {
			t.Errorf("files[%d].RelPath = %q, want %q", i, files[i].RelPath, w)
		}
		if files[i].SHA256 == "" {
			t.Errorf("files[%d].SHA256 is empty", i)
		}
	}
}

func TestScanIsDeterministicForSameContent(t *testing.T) {
	dir := t.TempDir()
	writeFile(t, dir, "note.md", "same content")

	first, err := Scan(dir)
	if err != nil {
		t.Fatalf("Scan returned error: %v", err)
	}
	second, err := Scan(dir)
	if err != nil {
		t.Fatalf("Scan returned error: %v", err)
	}

	if first[0].SHA256 != second[0].SHA256 {
		t.Errorf("hash changed between scans of unchanged content: %q vs %q", first[0].SHA256, second[0].SHA256)
	}
}

func TestDiffDetectsCreatedUpdatedDeleted(t *testing.T) {
	previous := []FileState{
		{RelPath: "keep.md", SHA256: "aaa"},
		{RelPath: "change.md", SHA256: "bbb"},
		{RelPath: "remove.md", SHA256: "ccc"},
	}
	current := []FileState{
		{RelPath: "keep.md", SHA256: "aaa"},
		{RelPath: "change.md", SHA256: "bbb-new"},
		{RelPath: "new.md", SHA256: "ddd"},
	}

	created, updated, deleted := Diff(previous, current)

	if len(created) != 1 || created[0] != "new.md" {
		t.Errorf("created = %v, want [new.md]", created)
	}
	if len(updated) != 1 || updated[0] != "change.md" {
		t.Errorf("updated = %v, want [change.md]", updated)
	}
	if len(deleted) != 1 || deleted[0] != "remove.md" {
		t.Errorf("deleted = %v, want [remove.md]", deleted)
	}
}
