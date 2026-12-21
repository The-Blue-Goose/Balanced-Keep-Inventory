package dev.balanced;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.*;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.Consumer;

/** This index lives only while the selection screen is open. */
final class Picker extends Panel {
    private final Editor parent;
    private final Consumer<String> apply;
    private final Set<String> selected = new LinkedHashSet<>();
    private final List<String> all = Registry.ITEM.keySet().stream()
        .map(Object::toString).sorted().toList();
    private List<String> results;
    private final Button[] rows = new Button[6];
    private Button prev,next;
    private int offset,top;
    private String query="";
    Picker(Editor parent,String label,String value,Consumer<String> apply) {
        super(Component.literal(label));
        this.parent=parent;
        this.apply=apply;
        for(String entry:value.split(",")) if(!entry.isBlank()) selected.add(entry.trim());
    }
    private Button button(int x,int y,int w,String text,Button.OnPress action) {
        return addRenderableWidget(new Button(x,y,w,20,Component.literal(text),action));
    }
    @Override protected void init() {
        int x=width/2;
        top=Math.max(2,(height-230)/2);
        EditBox search=addRenderableWidget(new EditBox(font,x-143,top+23,286,18,Component.literal("Search item IDs")));
        search.setMaxLength(256);

        search.setValue(query);
        for(int i=0;i<rows.length;i++) {
            int index=i;
            rows[i]=button(x-145,top+46+22*i,290,"",b->{
                String id=results.get(offset+index);
                if(!selected.remove(id)) selected.add(id);
                refresh();
            });
        }
        prev=button(x-145,top+180,55,"<",b->{offset-=rows.length;refresh();});
        next=button(x+90,top+180,55,">",b->{offset+=rows.length;refresh();});
        button(x-145,top+205,143,"Cancel",b->onClose());
        button(x+2,top+205,143,"Apply",b->{apply.accept(String.join(",",selected));onClose();});
        search.setResponder(text->{query=text;filter();});
        filter();

    }
    private void filter() {
        String part=query.toLowerCase(Locale.ROOT).trim();
        results=part.isEmpty()?all:all.stream().filter(id->id.contains(part)).toList();
        offset=0;
        refresh();
    }
    private void refresh() {
        for(int i=0;i<rows.length;i++) {
            Button row=rows[i];
            row.visible=offset+i<results.size();
            if(row.visible) {
                String id=results.get(offset+i);
                row.setMessage(Component.literal((selected.contains(id)?"[x]  ":"[ ]  ")+id));

            }
        }
        prev.active=offset>0;
        next.active=offset+rows.length<results.size();
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public void render(PoseStack g,int mx,int my,float delta) {
        fill(g,0,0,width,height,0xff171b20);
        drawCenteredString(g,font,title,width/2,top+7,0x84ddc3);
        String status=results.isEmpty()?"No matches":(offset+1)+"–"+Math.min(offset+rows.length,results.size())+" of "+results.size();
        drawCenteredString(g,font,status,width/2,top+186,0xffffff);
        super.render(g,mx,my,delta);
    }
}
