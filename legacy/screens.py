"""Generate the same layout against the three historical GUI APIs."""
from pathlib import Path

def screen(out,version,fabric=False):
    classic=version!='1.15.2'
    oldest=version=='1.7.10'
    if classic:
        args=('' if oldest else '0,')+'field_146289_q,x-139,y+91,278,18'
        options=dict(IMPORTS='import net.minecraft.client.gui.*;',Screen='GuiScreen',Field='GuiTextField',
            SUPER='',INIT='func_73866_w_',WIDTH='field_146294_l',HEIGHT='field_146295_m',
            BUTTON='field_146292_n.add(new GuiButton(id,left,top,width,20,label));',
            CLEAR='field_146292_n.clear();',ARGS=args,GET='func_146179_b',LIMIT='func_146203_f',SET='func_146180_a',
            FOCUS='input.func_146195_b(true);',CLOSE='field_146297_k.func_147108_a(parent);',
            FONT='field_146289_q',CENTER='func_73732_a',LEFT='func_73731_b',RENDER='func_73863_a',
            BACKGROUND='func_146276_q_',DRAWFIELD='input.func_146194_f();',
            EVENTS="""@Override protected void func_146284_a(GuiButton button) { click(button.field_146127_k); }
    @Override public void func_73876_c() { if(input!=null) input.func_146178_a(); }
    @Override protected void func_73869_a(char c,int key) {
        if(key==1) click(100);
        else if(input!=null && (key==28 || key==156)) click(101);
        else if(input!=null) input.func_146201_a(c,key);
    }
    @Override protected void func_73864_a(int mx,int my,int b) {
        if(input!=null) input.func_146192_a(mx,my,b);
        super.func_73864_a(mx,my,b);
    }""")
    else:
        imports=('net.minecraft.client.gui.screens.Screen','net.minecraft.client.gui.components.EditBox',
                 'net.minecraft.client.gui.components.Button','net.minecraft.network.chat.TextComponent') if fabric else (
                 'net.minecraft.client.gui.screen.Screen','net.minecraft.client.gui.widget.TextFieldWidget',
                 'net.minecraft.client.gui.widget.button.Button','net.minecraft.util.text.StringTextComponent')
        options=dict(IMPORTS='\n'.join('import '+i+';' for i in imports),Screen='Screen',
            Field=imports[1].split('.')[-1],SUPER='super(new '+imports[3].split('.')[-1]+'("Balanced Keep Inventory"));',
            INIT='init',WIDTH='width',HEIGHT='height',BUTTON='addButton(new Button(left,top,width,20,label,b->click(id)));',
            CLEAR='buttons.clear(); children.clear(); setFocused(null);',ARGS='font,x-139,y+91,278,18,model.edit.label',
            GET='getValue' if fabric else 'func_146179_b',LIMIT='setMaxLength' if fabric else 'func_146203_f',
            SET='setValue' if fabric else 'func_146180_a',
            FOCUS='addButton(input); setFocused(input); input.'+('setFocus' if fabric else 'func_146195_b')+'(true);',
            CLOSE='minecraft.'+('setScreen' if fabric else 'func_147108_a')+'(parent);',
            FONT='font',CENTER='drawCenteredString',LEFT='drawString',RENDER='render',
            BACKGROUND='renderBackground',DRAWFIELD='',EVENTS="""@Override public void onClose() { click(100); }
    @Override public void tick() { if(input!=null) input."""+('tick' if fabric else 'func_146178_a')+"""(); }
    @Override public boolean keyPressed(int key,int scan,int modifiers) {
        if(input!=null && (key==257 || key==335)) { click(101); return true; }
        return super.keyPressed(key,scan,modifiers);
    }""")
    options['OLDEST']=str(oldest).lower()
    s=Path('legacy/LegacyScreen.java.in').read_text()
    for key in sorted(options,key=len,reverse=True):s=s.replace('$'+key,options[key])
    (out/'LegacyScreen.java').write_text(s)

def factory(out,fml,old,modern):
    if modern:
        code="""import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import java.util.function.*;

public final class ConfigFactory implements Supplier<BiFunction<Minecraft, Screen, Screen>> {
    public BiFunction<Minecraft, Screen, Screen> get() {
        return Client.create();
    }
    // The dedicated server verifies ConfigFactory when registering the supplier.
    // Keep the lambda's Screen signature inside a class only the client loads.
    private static final class Client {
        static BiFunction<Minecraft, Screen, Screen> create() {
            return (client,parent)->new LegacyScreen(parent);
        }
    }
}"""
    else:
        code="""import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import %s.client.IModGuiFactory;

public final class ConfigFactory implements IModGuiFactory {
    public void initialize(Minecraft client) {}
    public java.util.Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return java.util.Collections.emptySet();
    }
"""%fml
        code+=("""    public Class<? extends GuiScreen> mainConfigGuiClass() { return LegacyScreen.class; }
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) { return null; }
""" if old else """    public boolean hasConfigGui() { return true; }
    public GuiScreen createConfigGui(GuiScreen parent) { return new LegacyScreen(parent); }
""")+'}'
    (out/'ConfigFactory.java').write_text('package dev.balanced;\n'+code+'\n')
