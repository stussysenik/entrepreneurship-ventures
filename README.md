# Entrepreneurship Ventures

A multi-page website built with Ruby on Rails, Inertia.js, ClojureScript (UIx), and Tailwind CSS.

## Tech Stack

- **Backend**: Ruby on Rails 8.1
- **Frontend**: ClojureScript compiled via Shadow-CLJS
- **UI Framework**: UIx (React wrapper for ClojureScript)
- **Routing/SPA**: Inertia.js React adapter
- **Styling**: Tailwind CSS v4

## Pages

1. `/` — Computer Graphics Company
2. `/hardware` — Hardware Company
3. `/design-studio` — Design Boutique Studio Agency

## One-Command Setup & Start

```bash
bun setup    # First time only
bun start    # Runs Rails + Shadow-CLJS together
```

Then open http://localhost:3000

## Releases

Releases are automated with `semantic-release` on pushes to `main`.

- Follow Conventional Commits such as `feat:`, `fix:`, and `perf:` to trigger version bumps.
- Release notes and tags are published to GitHub automatically.
- The generated changelog is written to `CHANGELOG.md`.

## Ask / Edit via REPL

Talk to your codebase in natural language:

```bash
bun ask                          # Interactive mode
bun ask "show files"             # List project files
bun ask "show hardware"          # Show a page's code
bun ask 'edit design studio text to "Creative Studio"'
bun ask 'add h2 with text "Our Mission" to hardware'
```

**Available commands:**
- `show files` — list key project files
- `show <page>` — print a page component
- `edit <page> text to <text>` — change the h1 title
- `add <tag> with text <text> to <page> [classes]` — add an element
- `help` — show all commands

Pages: `computer graphics`, `hardware`, `design studio`

## Live Browser REPL (ClojureScript)

While `bun start` is running:

```bash
bun cljs-repl
```

Type ClojureScript that runs live in the browser:

```clojure
(repl/which-files)
(repl/edit-text :computer-graphics "New Title")
(repl/add-element :hardware :h2 "Subtitle" "text-slate-400 text-xl")
(repl/inspect-page)
```

*Note: live REPL edits are ephemeral — refresh resets them. Use `bun ask` for permanent edits.*

## Architecture

- **Rails controllers** render Inertia responses with component names
- **Inertia.js** handles client-side navigation into `div#app`
- **ClojureScript pages** (`cljs-src/app/pages.cljs`) are UIx components
- **Shadow-CLJS** compiles to `app/assets/builds/cljs/main.js`
- **Propshaft** serves the compiled assets

## Key Files

| File | Purpose |
|------|---------|
| `cljs-src/app/pages.cljs` | Page components (edit text/elements here) |
| `cljs-src/app/core.cljs` | Inertia app bootstrap |
| `cljs-src/app/repl.cljs` | Browser REPL helpers |
| `scripts/repl.ts` | Natural language file editor |
| `app/controllers/pages_controller.rb` | Rails controllers |
| `config/routes.rb` | URL routes |
| `shadow-cljs.edn` | ClojureScript build config |
