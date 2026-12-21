package dev.balanced.mixin;
import dev.balanced.Admin;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Inject(method="sendCommands", at=@At("HEAD"))
    private void balanced$beginSync(CallbackInfo ci) { Admin.beginSync(); }
    @Inject(method="sendCommands", at=@At("RETURN"))
    private void balanced$endSync(CallbackInfo ci) { Admin.endSync(); }
    @Inject(method="<init>", at=@At("RETURN"))
    private void balanced$register(CallbackInfo ci) { Admin.register(((Commands)(Object)this).getDispatcher()); }
}
