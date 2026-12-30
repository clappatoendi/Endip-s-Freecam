package it.endip.freecam.mixin;

import it.endip.freecam.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    // Il mouse gira la camera, non il corpo
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void endips_freecam$turn(double dx, double dy, CallbackInfo ci) {
        if (Freecam.isActive() && (Object) this == Minecraft.getInstance().player) {
            Freecam.turn(dx, dy);
            ci.cancel();
        }
    }
}
