"""Generate each 1.21 patch port in isolation, then remap with Loom."""
import json, shutil, subprocess, sys, os, re
from pathlib import Path as P

MENU = ['12.0.1','12.0.1','13.0.4','14.0.2','15.0.2','15.0.2','15.0.2','16.0.1','16.0.1','17.1.0-beta.2']
VERSIONS = {f'1.21.{i}':m for i,m in enumerate(MENU,2)}

def port(f, patch):
    s = f.read_text()
    if f.name == 'Rules.java':
        s = s[:s.index('        Item item = stack')] + """        var equipment = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        boolean isArmor = (equipment != null && equipment.slot().isArmor()) || matches(armor,stack);
        boolean tool = stack.has(net.minecraft.core.component.DataComponents.TOOL)
            || (!isArmor && stack.isDamageableItem()) || matches(tools,stack);
""" + s[s.index('        return Policy.keep'):]
    s = s.replace('server.getGameRules()', 'server.overworld().getGameRules()')
    if patch < 6:
        s = s.replace('.level().getGameRules()', '.serverLevel().getGameRules()')
    if patch >= 5:
        s = s.replace('.getString(key)', '.getStringOr(key,"")')
        s = re.sub(r'tag.get(Int|Long)\(("Balanced\w+")\)',r'tag.get\1Or(\2,0)',s)
    if patch >= 6:
        s = s.replace('p.getServer()', 'p.level().getServer()').replace('player.getServer()', 'player.level().getServer()')
        s = s.replace('CompoundTag tag, CallbackInfo ci) {\n        if','net.minecraft.world.level.storage.ValueOutput tag, CallbackInfo ci) {\n        if').replace('CompoundTag tag,','net.minecraft.world.level.storage.ValueInput tag,')
        s = re.sub(r'0x([a-f0-9]{6})\b',r'0xff\1',s)
    if patch >= 11:
        s = s.replace('key.location()', 'key.identifier()')
        s = s.replace('world.level.GameRules','world.level.gamerules.GameRules').replace('getBoolean(GameRules.RULE_KEEPINVENTORY)','get(GameRules.KEEP_INVENTORY)').replace('getBoolean(net.minecraft.world.level.gamerules.GameRules.RULE_KEEPINVENTORY)','get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)')
        s = s.replace('s.hasPermission(2)','s.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)')
    return s

def build(v):
    menu = VERSIONS[v]
    project = P('build')/v/'loom'
    src = project/'src/main'
    shutil.rmtree(project/'src',ignore_errors=True)
    (src/'java').mkdir(parents=True)
    shutil.copytree('fabric21/src/main/resources',src/'resources')
    meta = src/'resources/fabric.mod.json'
    data = json.loads(meta.read_text())
    data['depends'].update(minecraft=v,fabricloader='>=0.18.4')
    meta.write_text(json.dumps(data,indent=2))
    for f in [*P('common').glob('*.java'),*P('mc21').glob('*.java'),P('fabric21/src/main/java/Menu.java')]:
        (src/'java'/f.name).write_text(port(f,int(v.split('.')[-1])))
    shutil.copy('fabric21/settings.gradle',project)
    shutil.copy('fabricUpdates/build.gradle',project)
    (project/'gradle.properties').write_text(f'game={v}\nmenu={menu}\n')
    subprocess.run(['./fabricUpdates/gradlew','-p',project,'--max-workers','3','-Dorg.gradle.jvmargs=-Xmx3G','remapJar'],check=True)
    shutil.copy(project/'build/libs'/f"BalancedKeepInventory-Fabric-{v}-{data['version']}.jar",project.parent)

if __name__=='__main__':
    os.chdir(P(__file__).parent)
    for v in sys.argv[1:] or VERSIONS:
        build(v)
