package it.endip.freecam.mixin;

import it.endip.freecam.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    // La rotellina cambia velocità invece dello slot dell'hotbar
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void endips_freecam$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (Freecam.isActive() && Minecraft.getInstance().gui.screen() == null) {
            Freecam.scroll(yOffset);
            ci.cancel();
        }
    }
}
