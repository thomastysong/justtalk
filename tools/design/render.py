"""Draw every screen in docs/design/canvas to docs/design/screens. Run: python3 tools/design/render.py [Name ...]"""
import json, os, subprocess, sys
from concurrent.futures import ThreadPoolExecutor
here = os.path.dirname(os.path.abspath(__file__))
root = os.path.dirname(os.path.dirname(here))
src, out = root + '/docs/design/canvas', root + '/docs/design/screens'
names = sys.argv[1:] or [f[:-8] for f in json.load(open(src + '/canvas.json'))['order']]
def draw(n):
    if n == 'BeadTry':  # interactive: open the prototype instead
        return
    r = subprocess.run(['node', here + '/preview.js', f'{src}/{n}.dc.html', f'{out}/{n}.png', '2'], capture_output=True, text=True)
    if r.returncode or 'LINT: clean' not in r.stdout:
        print(n, (r.stdout + r.stderr).strip()[:400])
with ThreadPoolExecutor(4) as pool:
    list(pool.map(draw, names))
print(len(names), 'screens')
