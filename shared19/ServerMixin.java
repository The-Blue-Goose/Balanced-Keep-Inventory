package dev.balanced.mixin;
import dev.balanced.Rules;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MinecraftServer.class)
public abstract class ServerMixin {
    @Inject(method="loadLevel",at=@At("HEAD"))
    private void balanced$start(CallbackInfo ci) { Rules.start((MinecraftServer)(Object)this); }
}
