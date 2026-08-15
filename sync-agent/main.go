// Command sync-agent will eventually watch a local Markdown vault and
// keep it in sync with the Backpack API (see docs/ROADMAP.md, Phase 3).
// Phase 0 scaffold: parse flags, scan the vault once, and print a
// summary — the building block the watcher and push/pull loop build on.
package main

import (
	"flag"
	"fmt"
	"log"
	"os"

	"github.com/jasc5797/backpack/sync-agent/internal/vault"
)

type config struct {
	vaultPath string
	apiURL    string
}

func parseFlags(args []string) (config, error) {
	fs := flag.NewFlagSet("sync-agent", flag.ContinueOnError)
	vaultPath := fs.String("vault", "", "path to the local Markdown vault (required)")
	apiURL := fs.String("api-url", "http://localhost:8080", "base URL of the Backpack API")

	if err := fs.Parse(args); err != nil {
		return config{}, err
	}
	if *vaultPath == "" {
		return config{}, fmt.Errorf("-vault is required")
	}
	return config{vaultPath: *vaultPath, apiURL: *apiURL}, nil
}

func run(cfg config, stdout *os.File) error {
	fmt.Fprintf(stdout, "backpack sync-agent\n")
	fmt.Fprintf(stdout, "  vault:   %s\n", cfg.vaultPath)
	fmt.Fprintf(stdout, "  api-url: %s\n", cfg.apiURL)

	files, err := vault.Scan(cfg.vaultPath)
	if err != nil {
		return fmt.Errorf("scanning vault: %w", err)
	}

	fmt.Fprintf(stdout, "found %d markdown file(s):\n", len(files))
	for _, f := range files {
		fmt.Fprintf(stdout, "  %-40s %s (%d bytes)\n", f.RelPath, f.SHA256[:12], f.Size)
	}

	fmt.Fprintln(stdout, "\npush/pull sync against the API is not implemented yet (see docs/ROADMAP.md, Phase 3).")
	return nil
}

func main() {
	cfg, err := parseFlags(os.Args[1:])
	if err != nil {
		log.Fatal(err)
	}
	if err := run(cfg, os.Stdout); err != nil {
		log.Fatal(err)
	}
}
