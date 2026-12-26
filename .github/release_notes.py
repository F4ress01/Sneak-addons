"""Prints the release notes: the CHANGELOG section and a table of which jar to download."""
import re
import sys
from pathlib import Path

version, dist = sys.argv[1], Path(sys.argv[2])

section, inside = [], False
for line in Path('CHANGELOG.md').read_text().splitlines():
    if line.startswith('## ['):
        inside = line.startswith(f'## [{version}]')
    elif inside:
        section.append(line)

jars = {}
for jar in dist.glob('*.jar'):
    match = re.search(r'\+mc([\d.]+)-(fabric|neoforge|forge)\.jar$', jar.name)
    if match:
        jars.setdefault(match[1], {})[match[2]] = jar.name

print('\n'.join(section).strip())
print('\n## Which file do I need?\n\nPick the file with your Minecraft version and loader. Fabric also needs Fabric API.\n')
print('| Minecraft | Fabric | NeoForge | Forge |\n|---|---|---|---|')
for mc in sorted(jars, key=lambda v: [int(p) for p in v.split('.')], reverse=True):
    cells = [f'`{jars[mc][loader]}`' if loader in jars[mc] else '-' for loader in ('fabric', 'neoforge', 'forge')]
    print(f'| {mc} | ' + ' | '.join(cells) + ' |')
