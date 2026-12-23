"""Generate and compile Forge SRG ports from official binaries and public mappings."""
import os,sys,zipfile,subprocess as sp,shutil,json
from pathlib import Path as P
sys.path.insert(0,str(P(__file__).resolve().parents[1]))
from build26 import download,cache
from screens import screen,factory
versions={'1.7.10':'1.7.10-10.13.4.1614-1.7.10','1.12.2':'1.12.2-14.23.5.2860','1.15.2':'1.15.2-31.2.57'}
def build(v):
 old=v=='1.7.10'; modern=v=='1.15.2'; fv=versions[v]
 out=P('build')/v
 shutil.rmtree(out,ignore_errors=True)
 classes=out/'classes';classes.mkdir(parents=True)
 base='https://maven.minecraftforge.net/'
 ss=download('https://repo.maven.apache.org/maven2/net/md-5/SpecialSource/1.11.4/SpecialSource-1.11.4-shaded.jar',cache/'ss.jar')
 meta=json.load(open(download('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json',cache/'metamc')))
 info=json.load(open(download(next(x['url'] for x in meta['versions'] if x['id']==v),cache/(v+'.json'))))
 game=download(info['downloads']['client']['url'],cache/(v+'.jar'))
 forge=download(base+'net/minecraftforge/forge/'+fv+'/forge-'+fv+'-universal.jar',cache/(v+'-forge.jar'))
 mcp='mcp_config/1.15.2/mcp_config-1.15.2.zip' if modern else 'mcp/'+v+'/mcp-'+v+'-srg.zip'
 mappings=zipfile.ZipFile(download(base+'de/oceanlabs/mcp/'+mcp,cache/(v+'-srg.zip')))
 srg=cache/(v+'.srg');srg.write_bytes(mappings.read('config/joined.tsrg' if modern else 'joined.srg'))
 def remap(source,name):
  dst=cache/(v+name+'.jar')
  if not dst.exists():sp.run(['java','-jar',ss,'-i',source,'-o',dst,'-m',srg],check=True)
  return dst
 jars=[remap(game,'-mapped'),forge if modern else remap(forge,'-fm')]
 if modern:jars.append(download(base+'net/minecraftforge/eventbus/2.2.1/eventbus-2.2.1.jar',cache/'bus.jar'))
 fml='cpw.mods.fml' if old else 'net.minecraftforge.fml'
 init='''@Mod.EventHandler public void init(%s.common.event.FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }'''%fml
 mod='@Mod(modid="balancedkeep",name="Balanced Keep Inventory",version="0.2.10",guiFactory="dev.balanced.ConfigFactory",acceptableRemoteVersions="*")'
 if modern:
  mod='@Mod("balancedkeep")';init='public Balanced() { net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.ExtensionPoint.CONFIGGUIFACTORY, new ConfigFactory()); MinecraftForge.EVENT_BUS.register(this); }'
  (classes/'META-INF').mkdir()
  (classes/'META-INF/mods.toml').write_text(P('neo20/src/main/resources/META-INF/mods.toml').read_text().replace('1.20.1',v).replace('[47,','[31,'))
 else:
  (classes/'mcmod.info').write_text(json.dumps([dict(modid='balancedkeep',name='Balanced Keep Inventory',version='0.2.10',mcversion=v)]))
 tool=['Tool','Sword','Bow','Shears','FishingRod','FlintAndSteel']+([] if old else ['Shield'])+(['Crossbow','Trident'] if modern else [])
 def types(names):return ' || '.join('item instanceof '+(i+'Item' if modern else 'Item'+i) for i in names)
 keys=dict(DROP='ItemEntity' if modern else 'EntityItem',PLAYER='PlayerEntity' if modern else 'EntityPlayer',
 NBT='CompoundNBT' if modern else 'NBTTagCompound',FML=fml,EVENT='net.minecraftforge.eventbus.api' if modern else fml+'.common.eventhandler',MOD=mod,INIT=init,
 EMPTY='s.field_77994_a<=0' if old else 's.func_190926_b()',COUNT='s.field_77994_a' if old else 's.func_190916_E()',
 DATA='getPersistentData' if modern else 'getEntityData',GAMERULE='p.field_70170_p.func_82736_K().'+('func_223586_b(net.minecraft.world.GameRules.field_223600_c)' if modern else 'func_82766_b("keepInventory")'),
 LIVING='entityLiving' if old else 'getEntityLiving()',SOURCE='source' if old else 'getSource()',ATTACKER='func_76346_g()',
 VANISH='false' if old else 'rules.vanishing && net.minecraft.enchantment.EnchantmentHelper.func_190939_c(s)',
 ID='net.minecraft.util.registry.Registry.field_212630_s.func_177774_c(item)' if modern else 'Item.field_150901_e.'+('func_148750_c' if old else 'func_177774_c')+'(item)',
 TOOL=types(tool),ARMOR=types(['Armor'] if old else ['Armor','Elytra']),PUT='func_218657_a' if modern else 'func_74782_a',
 DROPS='drops' if old else 'getDrops()',DEATH='wasDeath' if old else 'isWasDeath()',OLD='original' if old else 'getOriginal()',
 NEW='entityPlayer' if old else 'getPlayer()' if modern else 'getEntityPlayer()',READ='ItemStack.func_77949_a(entry)' if old else 'ItemStack.func_199557_a(entry)' if modern else 'new ItemStack(entry)',
 DAMAGE='func_196085_b' if modern else 'func_77964_b',XP='func_195068_e' if modern else 'func_71023_q')
 keys.update(LIST='ListNBT' if modern else 'NBTTagList',LENGTH='size()' if modern else 'func_74745_c()')
 keys['ENCHANTMENT']='String id=tag.func_74779_i("id");'
 if old:
  keys['ENCHANTMENT']='''int index=tag.func_74765_d("id");
            net.minecraft.enchantment.Enchantment[] all=net.minecraft.enchantment.Enchantment.field_77331_b;
            if(index<0 || index>=all.length || all[index]==null)continue;
            if(Soulbound.legacy(rules.soulbound,all[index].func_77320_a()))return true;'''
 elif not modern:
  keys['ENCHANTMENT']='''net.minecraft.enchantment.Enchantment ench=net.minecraft.enchantment.Enchantment.func_185262_c(tag.func_74765_d("id"));
            if(ench==null)continue;
            String id=String.valueOf(net.minecraft.enchantment.Enchantment.field_185264_b.func_177774_c(ench));'''
 s=P('legacy/Forge.java.in').read_text()
 if old:s=s.replace('if(Soulbound.matches(rules.soulbound,id))return true;','')
 for key in sorted(keys,key=len,reverse=True):s=s.replace('$'+key,keys[key])
 screen(out,v)
 factory(out,fml,old,modern)
 (out/'Balanced.java').write_text(s)
 policy=P('legacy/Legacy.java').read_text()
 if old:policy=policy.replace('return l<17?l*(l+6d):l<32?2.5*l*l-40.5*l+360:4.5*l*l-162.5*l+2220;', 'return l<=16?17d*l:l<=31?1.5*l*l-29.5*l+360:3.5*l*l-151.5*l+2220;')
 (out/'Legacy.java').write_text(policy)
 shutil.copy('legacy/defaults.properties',classes/'balancedkeep-defaults.properties')
 sp.run(['javac','--release','8','-proc:none','-cp',os.pathsep.join(map(str,jars)),'-d',classes,out/'ConfigFactory.java',out/'LegacyScreen.java','legacy/LegacyEditor.java','common/PortableItems.java',out/'Balanced.java',out/'Legacy.java','common/DurabilityTax.java','common/Soulbound.java','common/ItemSplit.java'],check=True)
 with zipfile.ZipFile(out/('BalancedKeepInventory-Forge-'+v+'-0.2.10.jar'),'w',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob('*'):
   if f.is_file():z.write(f,f.relative_to(classes))
 print('Compiled',v)
for v in sys.argv[1:] or versions:build(v)
