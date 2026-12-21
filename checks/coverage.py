"""Compare the Fabric release set to stable entries in Mojang's version manifest."""
import json
import re
import sys
from pathlib import Path
import subprocess
from verify import ROOT, TARGETS, VERSION

MANIFEST = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'


def check(manifest):
    releases = [row['id'] for row in manifest['versions'] if row['type'] == 'release']
    required = releases[:releases.index('1.21.1') + 1]
    missing = [v for v in required if 'Fabric' not in TARGETS.get(v, {})]
    if missing:
        raise SystemExit('Missing stable Fabric targets: ' + ', '.join(missing))
    expected = sorted(f'BalancedKeepInventory-{loader}-{v}-{VERSION}.jar'
                      for v, loaders in TARGETS.items() for loader in loaders)
    links = re.findall(r'releases/download/v' + re.escape(VERSION) + r'/([^/)]+\.jar)',
                       (ROOT/'README.md').read_text())
    if sorted(links) != expected:
        raise SystemExit('README download links differ from the build matrix')
    print(f'Covered {len(required)} stable Fabric releases from 1.21.1 through {required[0]}')
    print(f'Checked {len(expected)} README links against the build matrix')


if __name__ == '__main__':
    if len(sys.argv) > 1:
        check(json.loads(Path(sys.argv[1]).read_text()))
    else:
        check(json.loads(subprocess.check_output(['curl','-fsSL','--max-time','30',MANIFEST])))
