# Drawing tools for the screens

| To do this | Run, from the repository root |
|---|---|
| Draw one screen and check it | `node tools/design/preview.js docs/design/canvas/Home.dc.html docs/design/screens/Home.png 2` |
| Draw every screen | `python3 tools/design/render.py` |
| Rebuild the list of screens, `docs/ux/screens.md` | `python3 tools/design/screens_md.py` |
| Check every relative link in the documents | `python3 tools/design/linkcheck.py` |

They need Python 3, Node and Playwright with Chromium. The rules for drawing a screen are in [`kit.md`](kit.md), pieces to copy in [`parts/`](parts/), icons and Bead outlines in `icons.json` and `shapes.json`. Fonts load from Google Fonts. To draw offline, save them in `tools/design/fonts/` with a `local.css`.
