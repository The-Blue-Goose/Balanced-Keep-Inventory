"""Generate the 1.19.2 API adaptations in the invoking Gradle project's build tree."""
import re
import sys
from pathlib import Path

OUTPUT = Path(sys.argv[1])
if OUTPUT.name != "port19" or OUTPUT.parent.name != "generated":
    raise ValueError("Expected a Gradle generated/port19 output directory")
OUTPUT.mkdir(parents=True, exist_ok=True)
for stale in OUTPUT.glob("*.java"):
    if not (Path("common") / stale.name).exists():
        stale.unlink()

REPLACEMENTS = {
    "net.minecraft.core.registries.BuiltInRegistries": "net.minecraft.core.Registry",
    "BuiltInRegistries.ITEM": "Registry.ITEM",
    ".level()": ".level",
    "sendSuccess(()->": "sendSuccess(",
    "net.minecraft.client.gui.GuiGraphics": "com.mojang.blaze3d.vertex.PoseStack",
    "GuiGraphics g": "PoseStack g",
    "g.drawCenteredString(": "drawCenteredString(g,",
    "g.drawString(": "drawString(g,",
    "g.fill(": "fill(g,",
}

for source in Path("common").glob("*.java"):
    text = source.read_text()
    for current, legacy in REPLACEMENTS.items():
        text = text.replace(current, legacy)
    text = re.sub(r'Button.builder\((.*),(press|action)\).bounds\(x,y,w,20\).build\(\)',
                  r'new Button(x,y,w,20,\1,\2)', text)
    text = re.sub(r'^.*(?:setTooltip|setHint|setInitialFocus)\(.*$', '', text, flags=re.M)
    (OUTPUT / source.name).write_text(text)
