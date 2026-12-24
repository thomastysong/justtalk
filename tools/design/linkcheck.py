"""Report relative Markdown links in the repo that point at files which do not exist."""
import os, re, sys
R=os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); bad=0
for d,_,fs in os.walk(R):
    if '/.git' in d: continue
    for f in fs:
        if not f.endswith('.md'): continue
        p=os.path.join(d,f); s=open(p,encoding='utf-8').read()
        for m in re.finditer(r'\]\(([^)\s]+)\)',s):
            t=m.group(1)
            if re.match(r'^(https?:|mailto:|#)',t): continue
            t=t.split('#')[0]
            if not t: continue
            q=os.path.normpath(os.path.join(d,t))
            if not os.path.exists(q):
                bad+=1; print(os.path.relpath(p,R),'->',m.group(1))
print('broken:',bad)
