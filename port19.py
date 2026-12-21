from pathlib import Path as P
import re
P('shared19').mkdir(exist_ok=True)
for f in P('common').glob('*.java'):
 s=f.read_text().replace('net.minecraft.core.registries.BuiltInRegistries','net.minecraft.core.Registry').replace('BuiltInRegistries.ITEM','Registry.ITEM').replace('.level()', '.level').replace('sendSuccess(()->','sendSuccess(')
 s=s.replace('net.minecraft.client.gui.GuiGraphics','com.mojang.blaze3d.vertex.PoseStack').replace('GuiGraphics g','PoseStack g').replace('g.drawCenteredString(','drawCenteredString(g,').replace('g.drawString(','drawString(g,').replace('g.fill(','fill(g,')
 s=re.sub(r'Button.builder\((.*),(press|action)\).bounds\(x,y,w,20\).build\(\)',r'new Button(x,y,w,20,\1,\2)',s)
 s=re.sub(r'^.*(?:setTooltip|setHint|setInitialFocus)\(.*$','',s,flags=re.M)
 (P('shared19')/f.name).write_text(s)
