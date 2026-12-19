#!/usr/bin/env python3
"""Read only sanitized task names/durations from the local Gradle HTML profile."""
import os
import re
from pathlib import Path
from html.parser import HTMLParser

DURATION = re.compile(r'(?:(\d+)h\s*)?(?:(\d+)m\s*)?(\d+(?:\.\d+)?)s\Z')
TASK = re.compile(r'(?::[A-Za-z0-9_.-]+)+\Z')

class Profile(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.cells = None
        self.cell = None
        self.tasks = {}
    def handle_starttag(self, tag, attrs):
        if tag == 'tr': self.cells = []
        if tag == 'td' and self.cells is not None: self.cell = []
    def handle_data(self, data):
        if self.cell is not None: self.cell.append(data)
    def handle_endtag(self, tag):
        if tag == 'td' and self.cell is not None and self.cells is not None:
            self.cells.append(''.join(self.cell).strip()); self.cell = None
        if tag == 'tr' and self.cells is not None:
            cells = self.cells; self.cells = None; self.cell = None
            if len(cells) < 3 or not TASK.fullmatch(cells[0]): return
            m = DURATION.fullmatch(cells[1])
            if not m: return
            seconds = 3600*int(m[1] or 0) + 60*int(m[2] or 0) + float(m[3])
            # Ignore repeated aggregate rows; keep the slowest observation for a task.
            self.tasks[cells[0]] = max(seconds, self.tasks.get(cells[0], 0.0))

def summarize(text):
    p = Profile(); p.feed(text); p.close()
    return sorted(p.tasks.items(), key=lambda t: (-t[1], t[0]))[:10]

def main():
    reports = list(Path('build/reports/profile').glob('profile-*.html'))
    summary = os.environ.get('GITHUB_STEP_SUMMARY')
    if not reports or not summary: return
    try:
        path = max(reports, key=lambda p: (p.stat().st_mtime, p.name))
        rows = summarize(path.read_text(encoding='utf-8'))
        if not rows: return
        with open(summary, 'a', encoding='utf-8') as f:
            f.write('\n### Slowest Gradle tasks (profile, not total job time)\n\n| Task | Duration |\n|---|---:|\n')
            for task, seconds in rows: f.write(f'| `{task}` | {seconds:.3f}s |\n')
    except (OSError, ValueError, OverflowError) as exc:
        print(f'Profile summary skipped: {type(exc).__name__}')

if __name__ == '__main__': main()
