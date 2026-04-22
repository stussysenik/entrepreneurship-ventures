#!/usr/bin/env bun
/**
 * Interactive REPL for Entrepreneurship Ventures
 * Ask questions about the codebase or make edits in natural language.
 *
 * Usage:
 *   bun repl                    (interactive mode)
 *   bun repl "show files"       (single command)
 *   bun repl "change text on computer graphics to Visual Computing Studio"
 *   bun repl "add h2 with text 'Our Mission' to hardware"
 */

import { readFile, writeFile, readdir } from "fs/promises";
import { existsSync } from "fs";
import * as readline from "readline";

const PAGES_PATH = "cljs-src/app/pages.cljs";

// ─── Codebase Knowledge ─────────────────────────────────────────────────────

const KNOWLEDGE = {
  project: `This is a Ruby on Rails + ClojureScript + Inertia.js + Tailwind CSS app.

Key files:
  cljs-src/app/pages.cljs      - The 3 page components (edit text / elements here)
  cljs-src/app/core.cljs       - Inertia app bootstrap
  app/controllers/pages_controller.rb - Rails controllers
  config/routes.rb             - URL routes
  shadow-cljs.edn              - ClojureScript build config
  app/views/layouts/application.html.erb - HTML shell`,

  pages: `Pages are ClojureScript UIx components in cljs-src/app/pages.cljs.

Each page is a (defui name []) component returning hiccup-like syntax.
Example: ($ :h1 {:class-name "..."} "Text")

To change text: edit the string inside the component.
To add an element: add a new ($ :tag {:class-name "..."} "text") inside the div.`,

  repl: `Live browser REPL (ClojureScript):
  1. Start the app: bun start
  2. In another terminal: bun cljs-repl
  3. Type ClojureScript that runs in the browser!

Examples:
  (js/alert "Hello from REPL!")
  (repl/which-files)
  (repl/edit-text :computer-graphics "New Title")
  (repl/add-element :hardware :h2 "Subtitle" "text-slate-400 text-xl")

File editing REPL (this script):
  bun repl
  > show files
  > edit computer graphics text to My New Title
  > add h2 with text "We build GPUs" to hardware
  > help`,
};

// ─── File Utils ─────────────────────────────────────────────────────────────

async function readPages(): Promise<string> {
  return readFile(PAGES_PATH, "utf-8");
}

async function writePages(content: string): Promise<void> {
  await writeFile(PAGES_PATH, content, "utf-8");
  console.log("✏️  Updated", PAGES_PATH);
}

function findComponentBoundaries(source: string, componentName: string): { start: number; end: number } | null {
  const regex = new RegExp(`\\(defui ${componentName} \\[[^\\]]*\\]`, "i");
  const match = source.match(regex);
  if (!match) return null;

  let start = match.index!;
  let parenDepth = 0;
  let inString = false;
  let escape = false;
  let end = start;

  for (let i = start; i < source.length; i++) {
    const ch = source[i];
    if (escape) {
      escape = false;
      continue;
    }
    if (ch === "\\") {
      escape = true;
      continue;
    }
    if (ch === '"' && !inString) {
      inString = true;
      continue;
    }
    if (ch === '"' && inString) {
      inString = false;
      continue;
    }
    if (inString) continue;

    if (ch === "(") parenDepth++;
    if (ch === ")") {
      parenDepth--;
      if (parenDepth === 0) {
        end = i + 1;
        break;
      }
    }
  }

  return { start, end };
}

// ─── Commands ───────────────────────────────────────────────────────────────

async function cmdShowFiles(): Promise<void> {
  console.log(KNOWLEDGE.project);
  console.log("\n📁 cljs-src/app/");
  const files = await readdir("cljs-src/app");
  for (const f of files.sort()) console.log("   ", f);
}

async function cmdShowPage(pageName: string): Promise<void> {
  const source = await readPages();
  const normalized = pageName.toLowerCase().replace(/\s+/g, "-");
  const componentMap: Record<string, string> = {
    "computer-graphics": "computer-graphics",
    "hardware": "hardware",
    "design-studio": "design-studio",
    "computer": "computer-graphics",
    "graphics": "computer-graphics",
    "design": "design-studio",
  };
  const component = componentMap[normalized] || normalized;
  const bounds = findComponentBoundaries(source, component);
  if (!bounds) {
    console.log("❌ Page not found:", pageName);
    return;
  }
  console.log(`\n📄 Component: ${component}\n`);
  console.log(source.slice(bounds.start, bounds.end));
}

async function cmdEditText(pageName: string, newText: string): Promise<void> {
  const source = await readPages();
  const normalized = pageName.toLowerCase().replace(/\s+/g, "-");
  const componentMap: Record<string, string> = {
    "computer-graphics": "computer-graphics",
    "hardware": "hardware",
    "design-studio": "design-studio",
    "computer": "computer-graphics",
    "graphics": "computer-graphics",
    "design": "design-studio",
  };
  const component = componentMap[normalized] || normalized;

  const bounds = findComponentBoundaries(source, component);
  if (!bounds) {
    console.log("❌ Page not found:", pageName);
    return;
  }

  let componentCode = source.slice(bounds.start, bounds.end);

  // Replace the h1 text inside the component
  // Pattern: ($ :h1 {...} "OLD TEXT")
  const h1Regex = /(\(\$ :h1 \{[^}]*\}\s+)"([^"]*)"\)/;
  if (!h1Regex.test(componentCode)) {
    console.log("❌ Could not find h1 text to edit in", component);
    return;
  }

  componentCode = componentCode.replace(h1Regex, `$1"${newText}")`);

  const newSource = source.slice(0, bounds.start) + componentCode + source.slice(bounds.end);
  await writePages(newSource);
  console.log(`✅ Changed "${component}" h1 to: "${newText}"`);
  console.log("   Refresh your browser to see the change.");
}

async function cmdAddElement(pageName: string, tag: string, text: string, classes?: string): Promise<void> {
  const source = await readPages();
  const normalized = pageName.toLowerCase().replace(/\s+/g, "-");
  const componentMap: Record<string, string> = {
    "computer-graphics": "computer-graphics",
    "hardware": "hardware",
    "design-studio": "design-studio",
    "computer": "computer-graphics",
    "graphics": "computer-graphics",
    "design": "design-studio",
  };
  const component = componentMap[normalized] || normalized;

  const bounds = findComponentBoundaries(source, component);
  if (!bounds) {
    console.log("❌ Page not found:", pageName);
    return;
  }

  let componentCode = source.slice(bounds.start, bounds.end);
  const cls = classes || "text-lg text-slate-300 mt-4";

  const newElement = `($ :${tag} {:class-name "${cls}"}\n        "${text}")`;

  // Insert before the closing of the innermost content div (the one with space-y-6)
  const insertRegex = new RegExp('(space-y-6"\\}\\n)(\\s*\\(\\$ :h1)');
  if (insertRegex.test(componentCode)) {
    componentCode = componentCode.replace(insertRegex, `$1        ${newElement}\n$2`);
  } else {
    // Fallback: insert before the last closing div
    const lastDivRegex = new RegExp('(\\n)(\\s*\\)\\)\\))');
    componentCode = componentCode.replace(lastDivRegex, `$1        ${newElement}$1$2`);
  }

  const newSource = source.slice(0, bounds.start) + componentCode + source.slice(bounds.end);
  await writePages(newSource);
  console.log(`✅ Added <${tag}> to "${component}": "${text}"`);
  console.log("   Refresh your browser to see the change.");
}

function cmdHelp(): void {
  console.log(`\n🧠 Entrepreneurship Ventures — Code REPL\n`);
  console.log(KNOWLEDGE.repl);
  console.log(`\n📝 File editing commands (via this script):\n`);
  console.log("  show files                          List project files");
  console.log("  show <page>                         Show a page component code");
  console.log("  edit <page> text to <text>          Change the h1 title of a page");
  console.log("  add <tag> with text <text> to <page> [classes]");
  console.log("                                      Add an HTML element to a page");
  console.log("  help                                Show this message");
  console.log("  exit / quit                         Leave REPL\n");
  console.log("Examples:");
  console.log('  edit computer graphics text to "Visual Computing Lab"');
  console.log('  add h2 with text "Our Mission" to hardware');
  console.log('  add p with text "Founded in 2024." to design-studio text-sm text-white/60');
}

// ─── NLP Router ─────────────────────────────────────────────────────────────

async function routeCommand(rawInput: string): Promise<boolean> {
  const input = rawInput.trim();
  if (!input) return true;

  const text = input.toLowerCase();

  // Exit
  if (text === "exit" || text === "quit" || text === "q") {
    console.log("👋 Bye!");
    return false;
  }

  // Help
  if (text === "help" || text === "?" || text === "h") {
    cmdHelp();
    return true;
  }

  // Show files
  if (/^show\s+files?/.test(text)) {
    await cmdShowFiles();
    return true;
  }

  // Show page
  const showMatch = text.match(/^show\s+(computer graphics|hardware|design studio|computer-graphics|design-studio)$/);
  if (showMatch) {
    await cmdShowPage(showMatch[1]);
    return true;
  }

  // Edit text: "edit computer graphics text to ..."
  const editMatch = text.match(/^edit\s+(computer graphics|hardware|design studio|computer-graphics|design-studio)\s+text\s+to\s+(.+)$/i);
  if (editMatch) {
    const newText = input.slice(editMatch[0].indexOf(" to ") + 4).trim().replace(/^"|"$/g, "");
    await cmdEditText(editMatch[1], newText);
    return true;
  }

  // Add element: "add h2 with text "..." to hardware"
  const addMatch = text.match(/^add\s+(\w+)\s+with\s+text\s+"?([^"]+)"?\s+to\s+(computer graphics|hardware|design studio|computer-graphics|design-studio)(?:\s+(.+))?$/i);
  if (addMatch) {
    const textStart = input.toLowerCase().indexOf(" with text ") + 11;
    const textEnd = input.toLowerCase().lastIndexOf(" to ");
    const elementText = input.slice(textStart, textEnd).trim().replace(/^"|"$/g, "");
    await cmdAddElement(addMatch[3], addMatch[1], elementText, addMatch[4]?.trim());
    return true;
  }

  // Fallback: try to interpret as "edit <page> ..."
  if (text.includes("computer graphics") || text.includes("hardware") || text.includes("design studio")) {
    console.log("🤔 Did you mean one of these?");
    console.log('  edit computer graphics text to "..."');
    console.log('  add h2 with text "..." to hardware');
    console.log('  show design-studio');
    return true;
  }

  console.log("❓ Unknown command. Type 'help' for available commands.");
  return true;
}

// ─── Main ───────────────────────────────────────────────────────────────────

async function runInteractive(): Promise<void> {
  console.log("🧠 Entrepreneurship Ventures — Code REPL");
  console.log("Type 'help' for commands, 'exit' to quit.\n");

  const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    prompt: "repl> ",
  });

  rl.prompt();

  for await (const line of rl) {
    const keepGoing = await routeCommand(line);
    if (!keepGoing) {
      rl.close();
      break;
    }
    rl.prompt();
  }
}

async function main(): Promise<void> {
  const args = process.argv.slice(2);
  if (args.length > 0) {
    const input = args.join(" ");
    await routeCommand(input);
    return;
  }

  // Check if stdin is piped
  if (!process.stdin.isTTY) {
    let input = "";
    for await (const chunk of Bun.stdin.stream()) {
      input += Buffer.from(chunk).toString("utf-8");
    }
    const lines = input.split("\n").map(l => l.trim()).filter(l => l.length > 0);
    for (const line of lines) {
      const keepGoing = await routeCommand(line);
      if (!keepGoing) break;
    }
    return;
  }

  await runInteractive();
}

main().catch(console.error);
