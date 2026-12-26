"""Uploads the jars of a GitHub release to Modrinth and CurseForge.

A site is skipped unless both its token and project id are set.
"""
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid
from pathlib import Path

USER_AGENT = 'F4ress01/Sneak-addons (release publisher)'
FABRIC_API_MODRINTH_ID = 'P7dR8mSH'
JAR = re.compile(r'sneak-addons-(?P<version>[\d.]+)\+mc(?P<mc>[\d.]+)-(?P<loader>fabric|neoforge|forge)\.jar$')


def request(url, headers, data=None):
    for attempt in range(5):
        try:
            req = urllib.request.Request(url, data=data, headers={'User-Agent': USER_AGENT, **headers})
            with urllib.request.urlopen(req, timeout=120) as response:
                return json.load(response)
        except urllib.error.HTTPError as error:
            if error.code != 429 or attempt == 4:
                sys.exit(f'{url}: HTTP {error.code} {error.read().decode(errors="replace")[:500]}')
            time.sleep(60)


def multipart(fields, file_field, path):
    boundary = uuid.uuid4().hex
    body = b''
    for name, value in fields.items():
        body += f'--{boundary}\r\nContent-Disposition: form-data; name="{name}"\r\n\r\n{value}\r\n'.encode()
    body += (f'--{boundary}\r\nContent-Disposition: form-data; name="{file_field}"; filename="{path.name}"\r\n'
             'Content-Type: application/java-archive\r\n\r\n').encode()
    body += path.read_bytes() + f'\r\n--{boundary}--\r\n'.encode()
    return body, f'multipart/form-data; boundary={boundary}'


def modrinth(jars, changelog, token, project):
    api = 'https://api.modrinth.com/v2'
    headers = {'Authorization': token}
    info = request(f'{api}/project/{urllib.parse.quote(project)}', headers)
    existing = {v['version_number'] for v in request(f'{api}/project/{info["id"]}/version', headers)}
    for path, jar in jars:
        number = f'{jar["version"]}+mc{jar["mc"]}-{jar["loader"]}'
        if number in existing:
            print(f'Modrinth: {number} already there')
            continue
        data = {
            'project_id': info['id'], 'name': f'Sneak addons {jar["version"]} ({jar["loader"]} {jar["mc"]})',
            'version_number': number, 'changelog': changelog, 'version_type': 'release', 'featured': False,
            'game_versions': [jar['mc']], 'loaders': [jar['loader']], 'file_parts': ['file'], 'primary_file': 'file',
            'dependencies': [{'project_id': FABRIC_API_MODRINTH_ID, 'dependency_type': 'required'}]
            if jar['loader'] == 'fabric' else [],
        }
        body, content_type = multipart({'data': json.dumps(data)}, 'file', path)
        request(f'{api}/version', {**headers, 'Content-Type': content_type}, body)
        print(f'Modrinth: uploaded {number}')
        time.sleep(1)


def curseforge(jars, changelog, token, project):
    api = 'https://minecraft.curseforge.com/api'
    headers = {'X-Api-Token': token}
    types = {t['id']: t['slug'] for t in request(f'{api}/game/version-types', headers)}
    ids = {}
    for version in request(f'{api}/game/versions', headers):
        slug = types.get(version['gameVersionTypeID'], '')
        # Plugin ("Bukkit") versions share names with Minecraft versions, so filter by type.
        if re.match(r'minecraft-\d', slug) or slug in ('modloader', 'environment'):
            ids[version['name'].lower()] = version['id']
    for path, jar in jars:
        wanted = [jar['mc'], jar['loader'], 'client']
        missing = [name for name in wanted if name not in ids]
        if missing:
            print(f'::warning::CurseForge does not know {missing}; skipped {path.name}')
            continue
        metadata = {
            'changelog': changelog, 'changelogType': 'markdown', 'releaseType': 'release',
            'displayName': path.name, 'gameVersions': [ids[name] for name in wanted],
        }
        if jar['loader'] == 'fabric':
            metadata['relations'] = {'projects': [{'slug': 'fabric-api', 'type': 'requiredDependency'}]}
        body, content_type = multipart({'metadata': json.dumps(metadata)}, 'file', path)
        request(f'{api}/projects/{project}/upload-file', {**headers, 'Content-Type': content_type}, body)
        print(f'CurseForge: uploaded {path.name}')
        time.sleep(1)


def main():
    jars = [(path, JAR.match(path.name)) for path in sorted(Path('dist').glob('*.jar'))]
    jars = [(path, match.groupdict()) for path, match in jars if match]
    if not jars:
        sys.exit('No jars found in dist/')
    changelog = os.environ.get('CHANGELOG', '')
    sites = [
        ('Modrinth', modrinth, 'MODRINTH_TOKEN', 'MODRINTH_PROJECT_ID'),
        ('CurseForge', curseforge, 'CURSEFORGE_TOKEN', 'CURSEFORGE_PROJECT_ID'),
    ]
    chosen = os.environ.get('SITE', 'all')
    for name, upload, token_name, project_name in sites:
        if chosen not in ('all', name.lower()):
            continue
        token, project = os.environ.get(token_name), os.environ.get(project_name)
        if token and project:
            upload(jars, changelog, token, project)
        else:
            print(f'::notice::{name} skipped: set the {token_name} secret and the {project_name} variable')


if __name__ == '__main__':
    main()
