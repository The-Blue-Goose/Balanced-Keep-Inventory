"""Build the unobfuscated Fabric releases with a JDK 25 compiler."""
import os,sys,json,subprocess as sp,shutil,zipfile,re
from pathlib import Path as P
from concurrent.futures import ThreadPoolExecutor
os.chdir(P(__file__).parent)
cache=P(os.environ.get('BKI_CACHE','build/cache')).absolute()
cache.mkdir(exist_ok=True,parents=True)
def download(url,path):
 if not path.exists():
  temp=path.with_suffix('.part')
  sp.run(['curl','-fsSL','--retry','2',url,'-o',temp],check=True)
  temp.replace(path)
 return path
VERSIONS = ('26.1','26.1.1','26.1.2','26.2','26.3','26.4','26.4.1')
def build(v):
 if v not in VERSIONS: raise ValueError(v)
 target=P('build')/v
 classes=target/'classes'
 shutil.rmtree(target,ignore_errors=True)
 classes.mkdir(parents=True)
 jar=target/('BalancedKeepInventory-Fabric-'+v+'-0.2.11.jar')
 meta=json.load(open(download('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json',cache/'metamc')))
 data=json.load(open(download(next(x['url'] for x in meta['versions'] if x['id']==v),cache/(v+'.json'))))
 cp=[download(data['downloads']['client']['url'],cache/(v+'.jar'))]
 urls=[a['downloads']['artifact']['url'] for a in data['libraries'] if a['name'].split(':')[1] in ('datafixerupper','brigadier','guava','joml','fastutil','gson','slf4j-api','authlib')]
 urls+=['https://maven.fabricmc.net/net/fabricmc/sponge-mixin/0.15.5+mixin.0.8.7/sponge-mixin-0.15.5+mixin.0.8.7.jar',
 {'26.2':'https://cdn.modrinth.com/data/mOgUt4GM/versions/tYTaNv6M/modmenu-20.0.5.jar',
 '26.3':'https://cdn.modrinth.com/data/mOgUt4GM/versions/l3vdx2pJ/modmenu-21.0.3.jar',
 '26.1':'https://cdn.modrinth.com/data/mOgUt4GM/versions/CKhti9T9/modmenu-18.1.0-beta.2.jar',
 '26.4':'https://cdn.modrinth.com/data/mOgUt4GM/versions/YGfRZrvk/modmenu-22.0.0-rc.3.jar'}[v[:4]]]
 with ThreadPoolExecutor(6) as pool: cp+=list(pool.map(lambda url:download(url,cache/url.split('/')[-1]),urls))
 latest=v.startswith('26.4')
 for f in [*P('common').glob('*.java'),P('mc21/Version.java'),P('mc21/BagStorage.java'),P('mc21/Panel.java'),P('fabric21/src/main/java/Menu.java')]:
  s=f.read_text().replace('key.location()', 'key.identifier()')
  s=s.replace('world.level.GameRules','world.level.gamerules.GameRules').replace('getBoolean(GameRules.RULE_KEEPINVENTORY)','get(GameRules.KEEP_INVENTORY)').replace('getBoolean(net.minecraft.world.level.gamerules.GameRules.RULE_KEEPINVENTORY)','get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)')
  s=s.replace('player.getServer()','player.level().getServer()').replace('stack.getTags()','stack.typeHolder().tags()')
  s=s.replace('.getString(key)', '.getStringOr(key,"")').replace('p.getServer()', 'p.level().getServer()')
  if latest or v=='26.3':
   s=s.replace('itemCopyStream()', 'itemCopies()').replace('new BundleContents.Mutable(BundleContents.EMPTY)','BundleContents.EMPTY.asMutable()')
  if f.name=='Rules.java':
   s=s[:s.index('        boolean isArmor')] + '''        var equipment = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        boolean isArmor = (equipment != null && equipment.slot().isArmor()) || matches(armor,stack);
        boolean tool = stack.has(net.minecraft.core.component.DataComponents.TOOL)
            || stack.has(net.minecraft.core.component.DataComponents.WEAPON)
            || (!isArmor && stack.isDamageableItem()) || matches(tools,stack);
''' + s[s.index('        return Policy.keep'):]
  s=s.replace('CompoundTag tag, CallbackInfo ci) {\n        if','net.minecraft.world.level.storage.ValueOutput tag, CallbackInfo ci) {\n        if').replace('CompoundTag tag,','net.minecraft.world.level.storage.ValueInput tag,').replace('tag.getLong("BalancedSlots")','tag.getLongOr("BalancedSlots",0L)').replace('tag.getInt("BalancedXP")','tag.getIntOr("BalancedXP",0)').replace('tag.getInt("BalancedWear")','tag.getIntOr("BalancedWear",0)')
  s=s.replace('tag.getLong("BalancedTaxSlots")','tag.getLongOr("BalancedTaxSlots",0L)').replace('tag.getInt("BalancedFloor")','tag.getIntOr("BalancedFloor",0)')
  s=s.replace('s.hasPermission(2)','s.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)')
  s=s.replace('GuiGraphics','GuiGraphicsExtractor').replace('void render(','void extractRenderState(').replace('super.render(g,mx,my,delta)','super.extractRenderState(g)').replace('g.drawString(','g.text(').replace('g.drawCenteredString(','g.centeredText(').replace('renderBackground(','extractBackground(')
  s=re.sub(r'GuiGraphicsExtractor g,int mx,int my,float delta','GuiGraphicsExtractor g',s)
  s=re.sub(r'if \(number\) field.setFilter.*','',s)
  s=re.sub(r'0x([a-f0-9]{6})\b',r'0xff\1',s)
  if not v.startswith('26.1'):
   s=s.replace('minecraft.setScreen(','minecraft.gui.setScreen(')
  if (latest or v=='26.3') and f.name=='Bags.java':
   s=s.replace('p.drop(cargo, false)', 'p.drop(cargo, false, net.minecraft.util.Prediction.SERVER_ONLY)')
  if (latest or v=='26.3') and f.name=='PlayerMixin.java':
   s=s.replace(',false);',',false,net.minecraft.util.Prediction.SERVER_ONLY);')
  if not latest:
   s=s.replace('extractRenderState(GuiGraphicsExtractor g)','extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta)').replace('super.extractRenderState(g)','super.extractRenderState(g,mx,my,delta)')
  if latest:
   s=s.replace('control.visible=visible(draft,key,server==null)', 'control.setVisible(visible(draft,key,server==null))')
   s=s.replace('row.visible=offset+i<results.size();','row.setVisible(offset+i<results.size());').replace('if(row.visible)','if(row.isVisible())')

   s=s.replace('GuiGraphicsExtractor g,int x,int y,float delta','GuiGraphicsExtractor g')
   if f.name=='CommandsMixin.java':
    s=s[:s.index('    @Inject')]+'''    @Inject(method="registerVanillaCommands",at=@At("RETURN"))
    private static void balanced$register(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher,
           Commands.CommandSelection selection, net.minecraft.commands.CommandBuildContext ctx, CallbackInfo ci) {
        Admin.register(dispatcher);
    }
    // Since 26.4, the suggestion tree is built before the execution tree.
    @ModifyArg(method="<init>", at=@At(value="INVOKE", target="Lnet/minecraft/commands/ParseBox;fromFullTree(Lcom/mojang/brigadier/CommandDispatcher;)Lnet/minecraft/commands/ParseBox;"), index=0)
    private com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> balanced$aliases(
            com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher) {
        Admin.aliases(dispatcher);
        return dispatcher;
    }
}
'''
   if f.name=='Admin.java':
    s=s.replace('        aliases(dispatcher);','')
    # Both 26.4 command trees require a serializable vanilla permission check.
    s=s.replace('s -> s.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)',
                'Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)')
    s=s.replace('s -> SYNCING.get() == null && root.canUse(s)', 'root.getRequirement()')
    s=s.replace('SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(),b)', 'suggest(BuiltInRegistries.ITEM.keySet(),b)').replace('SharedSuggestionProvider.suggest(options(key),b)', 'suggest(options(key),b)')
    s=s.replace('com.mojang.brigadier.arguments.StringArgumentType','net.minecraft.commands.arguments.StringArgument').replace('StringArgumentType.', 'StringArgument.')
    s=re.sub(r'\.suggests\(\(c,b\)->(.*?)\)\s*\.executes', r'.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server,c,b)->\1))\n                .executes',s,flags=re.S)
    s=s.replace('    public static void register(','''    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggest(
            Iterable<?> values, com.mojang.brigadier.suggestion.SuggestionsBuilder b) {
        String prefix=b.getRemainingLowerCase();
        for(Object v:values) {
            String id=v.toString();
            if(id.toLowerCase(Locale.ROOT).startsWith(prefix) || id.startsWith("minecraft:"+prefix)) b.suggest(id);
        }
        return b.buildFuture();
    }
    public static void register(''')
  (target/f.name).write_text(s)
 meta=json.loads(P('fabric21/src/main/resources/fabric.mod.json').read_text())
 meta['depends'].update(minecraft=v,java='>=25',fabricloader='>=0.19.0')
 (classes/'fabric.mod.json').write_text(json.dumps(meta,indent=2))
 (classes/'balanced.mixins.json').write_text(P('fabric21/src/main/resources/balanced.mixins.json').read_text().replace('JAVA_17','JAVA_25'))
 sp.run(['javac','--release','25','-proc:none','-cp',os.pathsep.join(map(str,cp)),'-d',classes,*target.glob('*.java')],check=True)
 with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob('*'):
   if f.is_file():z.write(f,f.relative_to(classes))
 print(jar)
if __name__=='__main__':
 for v in sys.argv[1:] or VERSIONS:build(v)
