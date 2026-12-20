package dev.cosmeticosplus.mixin;

import dev.cosmeticosplus.CapeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class CapeMixin {
    @Inject(method = "getCapeTexture", at = @At("HEAD"), cancellable = true)
    private void cosmeticosplus$cape(CallbackInfoReturnable<Identifier> cir) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            Identifier id = CapeManager.current();
            if (id != null) cir.setReturnValue(id);
        }
    }
}
