// Package vault scans a local Markdown vault directory and computes a
// content-addressed snapshot of it. This is the Phase 0 building block
// for the sync agent: Phase 3 (see docs/ROADMAP.md) adds an fsnotify-based
// watcher and a push/pull loop against the Spring Boot API's sync
// endpoint on top of this scan.
package vault

import (
	"crypto/sha256"
	"encoding/hex"
	"io"
	"os"
	"path/filepath"
	"sort"
	"strings"
)

// FileState is the hash and metadata for a single Markdown file in the vault.
type FileState struct {
	// RelPath is the file's path relative to the vault root, using forward slashes.
	RelPath string
	// SHA256 is the hex-encoded content hash.
	SHA256 string
	// Size is the file size in bytes.
	Size int64
}

// Scan walks root and returns a FileState for every ".md" file found,
// sorted by RelPath for deterministic output (and easy diffing between
// two scans).
func Scan(root string) ([]FileState, error) {
	var results []FileState

	err := filepath.WalkDir(root, func(path string, d os.DirEntry, err error) error {
		if err != nil {
			return err
		}
		if d.IsDir() {
			return nil
		}
		if !strings.EqualFold(filepath.Ext(path), ".md") {
			return nil
		}

		hash, size, err := hashFile(path)
		if err != nil {
			return err
		}

		rel, err := filepath.Rel(root, path)
		if err != nil {
			return err
		}

		results = append(results, FileState{
			RelPath: filepath.ToSlash(rel),
			SHA256:  hash,
			Size:    size,
		})
		return nil
	})
	if err != nil {
		return nil, err
	}

	sort.Slice(results, func(i, j int) bool { return results[i].RelPath < results[j].RelPath })
	return results, nil
}

func hashFile(path string) (string, int64, error) {
	f, err := os.Open(path)
	if err != nil {
		return "", 0, err
	}
	defer f.Close()

	h := sha256.New()
	size, err := io.Copy(h, f)
	if err != nil {
		return "", 0, err
	}

	return hex.EncodeToString(h.Sum(nil)), size, nil
}

// Diff compares two scans (typically "last known" vs. "current") and
// returns the relative paths that were created, updated, and deleted.
func Diff(previous, current []FileState) (created, updated, deleted []string) {
	prevByPath := make(map[string]FileState, len(previous))
	for _, f := range previous {
		prevByPath[f.RelPath] = f
	}
	currByPath := make(map[string]FileState, len(current))
	for _, f := range current {
		currByPath[f.RelPath] = f
	}

	for path, curr := range currByPath {
		prev, existed := prevByPath[path]
		if !existed {
			created = append(created, path)
		} else if prev.SHA256 != curr.SHA256 {
			updated = append(updated, path)
		}
	}
	for path := range prevByPath {
		if _, stillExists := currByPath[path]; !stillExists {
			deleted = append(deleted, path)
		}
	}

	sort.Strings(created)
	sort.Strings(updated)
	sort.Strings(deleted)
	return created, updated, deleted
}
