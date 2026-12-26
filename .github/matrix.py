"""Writes the CI build matrices. Pull requests get a small set covering every code path; main gets all."""
import json
import os

FABRIC = ['1.19', '1.19.1', '1.19.2', '1.19.3', '1.19.4', '1.20', '1.20.1', '1.20.2', '1.20.3', '1.20.4', '1.20.5', '1.20.6',
          '1.21', '1.21.1', '1.21.2', '1.21.3', '1.21.4', '1.21.5', '1.21.6', '1.21.7', '1.21.8', '1.21.9', '1.21.10',
          '26.1', '26.1.1', '26.1.2', '26.2', '26.3', '26.4', '26.4.1']  # 1.21.11 is the "build" job
NEOFORGE = ['1.20.4', '1.20.6', '1.21', '1.21.1', '1.21.2', '1.21.3', '1.21.4', '1.21.5', '1.21.6', '1.21.7', '1.21.8',
            '1.21.9', '1.21.10', '1.21.11', '26.1', '26.1.1', '26.1.2', '26.2', '26.3', '26.4', '26.4.1']
FORGE = ['1.19', '1.19.1', '1.19.2', '1.19.3', '1.19.4', '1.20', '1.20.1', '1.20.2', '1.20.3', '1.20.4', '1.20.6',
         '1.21', '1.21.1', '1.21.3', '1.21.4', '1.21.5', '1.21.6', '1.21.7', '1.21.8', '1.21.9', '1.21.10', '1.21.11',
         '26.1', '26.1.1', '26.1.2', '26.2', '26.3', '26.4', '26.4.1']

PULL_REQUEST = {
    'fabric': ['1.19.2', '1.20.1', '1.21.1', '1.21.9', '26.1', '26.2', '26.4.1'],
    'neoforge': ['1.20.4', '1.21.1', '1.21.9', '26.4.1'],
    'forge': ['1.19.2', '1.20.1', '1.20.4', '1.21.1', '1.21.6', '26.4.1'],
}

# Versions the launch-test tool cannot start (no test mod for them, or, from 26.3, no window on the CI machine). They are still compiled.
NO_LAUNCH = {
    'fabric': ['1.20', '1.20.5', '1.21.2', '1.21.9', '26.3', '26.4', '26.4.1'],
    'neoforge': ['1.21.2', '1.21.9', '26.3', '26.4', '26.4.1'],
    'forge': ['1.20', '1.21.9', '26.3', '26.4', '26.4.1'],
}


def java(mc):
    if not mc.startswith('1.'):
        return 25
    parts = [int(p) for p in mc.split('.')] + [0]
    return 21 if (parts[1], parts[2]) >= (20, 5) else 17


def forge_toolchain(mc):
    if mc in ('1.20.2', '1.20.3', '1.20.4'):
        return 'fg6', '8.14.3'
    if mc.startswith('1.19') or mc in ('1.20', '1.20.1'):
        return 'legacy', '8.14.3'
    return 'fg7', 'current'


def matrix(loader, versions, full):
    if ONLY_LOADER not in ('all', loader):
        versions = []
    elif ONLY_VERSION:
        versions, full = [v for v in versions if v == ONLY_VERSION], True
    include = []
    for mc in versions:
        if not full and mc not in PULL_REQUEST[loader]:
            continue
        entry = {'minecraft': mc, 'java': java(mc), 'launch': mc not in NO_LAUNCH[loader]}
        if loader == 'forge':
            entry['toolchain'], entry['gradle'] = forge_toolchain(mc)
        include.append(entry)
    return json.dumps({'include': include})


# Set when the workflow is started by hand for one loader and/or version.
ONLY_LOADER = os.environ.get('ONLY_LOADER') or 'all'
ONLY_VERSION = os.environ.get('ONLY_VERSION', '').strip()

full_run = os.environ.get('EVENT') != 'pull_request'
# Fabric 1.21.11 is built and play-tested by the "build" and "gametest" jobs.
main_target = ONLY_LOADER in ('all', 'fabric') and ONLY_VERSION in ('', '1.21.11')

outputs = {name: matrix(name, versions, full_run)
           for name, versions in (('fabric', FABRIC), ('neoforge', NEOFORGE), ('forge', FORGE))}
if not main_target and not any(json.loads(value)['include'] for value in outputs.values()):
    raise SystemExit(f'::error::Nothing to build for loader "{ONLY_LOADER}" and version "{ONLY_VERSION}"')

with open(os.environ['GITHUB_OUTPUT'], 'a') as out:
    out.write(f'main_target={str(main_target).lower()}\n')
    for name, value in outputs.items():
        out.write(f'{name}={value}\n')
        out.write(f'has_{name}={str(bool(json.loads(value)["include"])).lower()}\n')
