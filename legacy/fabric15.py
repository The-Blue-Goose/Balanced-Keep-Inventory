"""Generate the Java 8 port. Fail the build if a shared mixin edit invalidates its adaptations."""
from pathlib import Path as P
import shutil,json,sys
root=P(sys.argv[1])
(root/'resources').mkdir(parents=True,exist_ok=True)
out=root/'java'
out.mkdir(exist_ok=True)
from screens import screen
screen(out,'1.15.2',True)
shutil.copy('legacy/LegacyEditor.java',out)
shutil.copy('common/PortableItems.java',out)
shutil.copy('legacy/Legacy.java',out)
shutil.copy('common/DurabilityTax.java',out)
shutil.copy('common/Soulbound.java',out)
shutil.copy('common/ItemSplit.java',out)
shutil.copy('legacy/defaults.properties',root/'resources/balancedkeep-defaults.properties')
s=P('common/PlayerMixin.java').read_text()
s=s[:s.index('    @Unique private Bags')] + s[s.index('    @Unique private int balanced$floor'):]
s='\n'.join(line for line in s.split('\n') if 'balanced$bags' not in line).replace('!rules.portable(balanced$held[i])','!rules.portable(net.minecraft.core.Registry.ITEM.getKey(balanced$held[i].getItem()).toString())')
s=s.replace('Rules rules = Rules.forPlayer(p);','Legacy rules = Legacy.INSTANCE;').replace('if (rules == null) return;', '''if (!rules.enabled || p.isSpectator() || p.level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) return;
        if (rules.pvp && cause!=null && cause.getEntity() instanceof ServerPlayer && cause.getEntity()!=p) return;''')
s=s.replace('.getInventory()', '.inventory').replace('.level()', '.level').replace('var inv =','net.minecraft.world.entity.player.Inventory inv =')
s=s.replace('int decision = rules.decision(s,i);','''if (s.isEmpty() || rules.vanishing && net.minecraft.world.item.enchantment.EnchantmentHelper.hasVanishingCurse(s)) continue;
            if (!rules.soulbound.isEmpty() && s.isEnchanted()) {
                net.minecraft.nbt.ListTag tags=s.getEnchantmentTags();
                boolean delegated=false;
                for(int j=0;j<tags.size();j++) {
                    net.minecraft.nbt.CompoundTag tag=tags.getCompound(j);
                    if(tag.getInt("lvl")>0 && Soulbound.matches(rules.soulbound,tag.getString("id"))) { delegated=true; break; }
                }
                if(delegated)continue;
            }
            net.minecraft.world.item.Item item=s.getItem();
            String id=net.minecraft.core.Registry.ITEM.getKey(item).toString();
            boolean armor = item instanceof net.minecraft.world.item.ArmorItem || item instanceof net.minecraft.world.item.ElytraItem;
            boolean tool = item instanceof net.minecraft.world.item.TieredItem || item instanceof net.minecraft.world.item.BowItem ||
                item instanceof net.minecraft.world.item.ShearsItem || item instanceof net.minecraft.world.item.FishingRodItem ||
                item instanceof net.minecraft.world.item.TridentItem || item instanceof net.minecraft.world.item.ShieldItem ||
                item instanceof net.minecraft.world.item.CrossbowItem || item instanceof net.minecraft.world.item.FlintAndSteelItem;
            int decision=rules.decision(id,s.isDamageableItem(),tool,armor,i);''')
s=s.replace('var rng =','java.util.Random rng =').replace('int points = Policy.points','balanced$points = rules.retained').replace('        balanced$points = Policy.retained(rules.xp,balanced$level,points,rules.percent);','').replace('rules.xp != Policy.XP.NONE','!rules.xp.equals("NONE")')
for token in ('rules.decision(', 'rules.split.allocate(', 'rules.retained(', 'rules.portable(', 'Soulbound.matches('):
    if token not in s:
        raise ValueError(f'Missing Fabric 1.15 adaptation: {token}')
(out/'PlayerMixin.java').write_text(s.replace('.isDeadOrDying()', '.getHealth() <= 0'))
(root/'resources/balanced.mixins.json').write_text(json.dumps(dict(required=True,package='dev.balanced.mixin',compatibilityLevel='JAVA_8',minVersion='0.8',mixins=['PlayerMixin'],injectors=dict(defaultRequire=1))))
