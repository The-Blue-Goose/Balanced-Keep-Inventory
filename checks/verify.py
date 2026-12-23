"""Run policy checks against all 29 built JARs. Output SHA-256 sums in build/release."""
from pathlib import Path
from tempfile import TemporaryDirectory
import hashlib
import json
import os
import shutil
import struct
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]
VERSION = '0.2.11'
TARGETS = {
    '1.7.10':  {'Forge': 'build'},
    '1.12.2':  {'Forge': 'build'},
    '1.15.2':  {'Forge': 'build', 'Fabric': 'fabric15'},
    '1.19.2':  {'Forge': 'forge19', 'Fabric': 'fabric19'},
    '1.20.1':  {'Forge': 'forge20', 'NeoForge': 'neo20', 'Fabric': 'fabric20'},
    '1.21.1':  {'Forge': 'forge21', 'NeoForge': 'neo21', 'Fabric': 'fabric21'},
    **{f'1.21.{i}': {'Fabric': 'build'} for i in range(2,12)},
    **{v: {'Fabric': 'build'} for v in ('26.1','26.1.1','26.1.2','26.2','26.3','26.4','26.4.1')},
}
RELEASE = ROOT/'build/release'


def check(jar, loader, version, java, tmp):
    legacy = java == 8
    with zipfile.ZipFile(jar) as z:
        files = z.namelist()
        assert not any(n.endswith(('Probe.class', 'Check.class', 'Test.class', '.jar')) for n in files)
        if not legacy:
            for name in ['Bags','BagStorage','PackAdapters']:
                assert 'dev/balanced/'+name+'.class' in files
        assert z.testzip() is None
        assert all(not n.startswith('net/minecraft/') for n in files)
        classes = [n for n in files if n.endswith('.class')]
        assert classes and all(n.startswith('dev/balanced/') for n in classes)
        assert max(struct.unpack('>H',z.read(n)[6:8])[0] for n in classes) == java+44
        if loader == 'Fabric':
            info = json.loads(z.read('fabric.mod.json'))
            assert info['id']=='balancedkeep' and info['version']==VERSION
            assert info['depends']['minecraft']==version
        elif 'mcmod.info' in files:
            info = json.loads(z.read('mcmod.info'))[0]
            assert info['modid']=='balancedkeep' and info['mcversion']==version
        else:
            info = z.read(next(n for n in files if n.endswith('mods.toml'))).decode()
            assert 'modId="balancedkeep"' in info and f'[{version}]' in info
        assert 'dev/balanced/ItemSplit.class' in classes
        if not legacy and (loader == 'Forge' or loader == 'NeoForge' and version == '1.20.1'):
            assert b'MixinConfigs: balanced.mixins.json' in z.read('META-INF/MANIFEST.MF')
        if legacy and loader=='Forge':
            assert 'dev/balanced/Balanced.class' in classes
        else:
            mixins=json.loads(z.read('balanced.mixins.json'))
            for name in mixins['mixins']:
                assert mixins['package'].replace('.','/')+'/'+name+'.class' in classes
        if legacy:
            for name in ['LegacyEditor','LegacyScreen','ConfigFactory' if loader=='Forge' else 'LegacyMenu']:
                assert 'dev/balanced/'+name+'.class' in classes
            if loader=='Fabric':
                meta=json.loads(z.read('fabric.mod.json'))
                assert 'modmenu' not in meta['depends']
                assert meta['entrypoints']['modmenu']==['dev.balanced.LegacyMenu']
        else:
            assert 'dev/balanced/Editor.class' in classes
    home = os.environ.get(f'JAVA{java}_HOME',os.environ.get('JAVA25_HOME'))
    runtime = str(Path(home)/'bin/java') if home else 'java'
    source = 'legacy/LegacyCheck.java' if legacy else 'checks/PolicyCheck.java'
    compiler = str(Path(os.environ['JAVA25_HOME'])/'bin/javac') if 'JAVA25_HOME' in os.environ else 'javac'
    subprocess.run([compiler,'-proc:none','-Xlint:-options','--release','8' if legacy else '17',
                    '-cp',str(jar),'-d',tmp,str(ROOT/'checks/SharedCheck.java'),str(ROOT/source)],check=True,cwd=tmp)
    subprocess.run([runtime,'-ea','-Xverify:all','-cp',os.pathsep.join([tmp,str(jar)]),
                    'dev.balanced.'+Path(source).stem,loader+'-'+version],check=True,cwd=tmp)


def main():
    if not __debug__:
        raise RuntimeError('Run without -O so assertions are checked')
    RELEASE.mkdir(parents=True,exist_ok=True)
    sums=[]
    for version, loaders in TARGETS.items():
        java = 25 if version.startswith('26.') else 21 if version.startswith('1.21.') else 17 if version.startswith(('1.19.', '1.20.')) else 8
        for loader, folder in loaders.items():
            name=f'BalancedKeepInventory-{loader}-{version}-{VERSION}.jar'
            if folder=='build':
                jar=ROOT/'build'/version/name
            else:
                jar=ROOT/folder/'build/libs'/f'balancedkeep-{folder}-{version}-{VERSION}.jar'
            with TemporaryDirectory() as tmp:
                check(jar, loader, version, java, tmp)
            target=RELEASE/name
            shutil.copyfile(jar,target)
            sums.append(hashlib.sha256(target.read_bytes()).hexdigest()+'  '+name)
            print('PASS',name,flush=True)
    assert len(sums)==29
    (RELEASE/'SHA256SUMS.txt').write_text('\n'.join(sorted(sums))+'\n')


if __name__=='__main__':
    main()
