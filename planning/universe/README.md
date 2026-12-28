# AXIOM Universe design atlas

[Read the proposal](plan.md) · [Open the self-contained atlas](index.html) · [Art and prompts](art/README.md) · [Current app](../implementation.md)

The atlas is a planning document with three small interactive teaching cases. It is independent of the APK. Open the generated `index.html` in a browser. The four region buttons change the map. Choose a landmark or its named row. The Departure worlds include a decision you can change. **All games** searches across 1,080 ideas. Use a star to keep a personal shortlist. The viewer does not call a server or read the player's saves.

## Editing

- [plan.md](plan.md) contains the product decision, worked examples, replay policy, design and engineering guidance, phases and study gates. Keep its main headings and subsection structure aligned with the paper template.
- [worlds.mjs](worlds.mjs) contains the world order, map positions, first inputs, visual direction and design risks. One map plate represents three consecutive worlds.
- [catalog](catalog/) contains twelve UTF-8 source files. In each file, ten families each have one header and nine individually written entries. Use three pipe-separated fields per line. Keep IDs stable by preserving order. The planner uses the family position and game position to number each world from 01 to 90.
- [screen.html](screen.html), [screen.js](screen.js) and [diagrams.js](diagrams.js) render the illustrated browser. [paper.html](paper.html) and [paper.js](paper.js) render the A4 edition. The two editions use the same discrete teaching examples. Edit the sources and regenerate the HTML instead of editing the embedded data.

## Regenerate and review

Use a recent Node runtime. The renderer uses built-in modules. ImageMagick is optional for a compact PDF, and a headless Chromium-compatible browser is used for document review and print. Set `CHROME_BIN` to your browser executable if it is not named `chromium`. Run from the project root, one command at a time.

```sh
node planning/universe/build.mjs --compact
node planning/universe/review.mjs screen
node planning/universe/review.mjs pdf
```

Omit `--compact` if ImageMagick is unavailable. These operations only build or inspect the design documents. The browser uses a temporary profile in the ignored output folder. The screen review checks five widths, map navigation, all twelve world filters, 120 family panels, all 90 pages of search results, selecting and removing a favorite, and the original and reversed examples. The PDF review checks page fit, internal links and 1,080 rows before printing.

| Output | Location |
|---|---|
| Standalone illustrated atlas, tracked | `planning/universe/index.html` |
| PDF, generated | `build/universe/AXIOM-Universe.pdf` |
| CSV with eight columns, generated | `build/universe/axiom-1080.csv` |
| Print source and layout previews, generated | `build/universe/` |

The current A4 edition contains 149 pages. Pages 1–17 cover navigation and the plan. Pages 18–149 contain twelve world introductions and 120 family pages. The count validates entries and titles, while final acceptance as a separate game requires the [decision review](plan.md#what-earns-a-separate-game-type). No Android or Rust tests are run by these publishing commands.
