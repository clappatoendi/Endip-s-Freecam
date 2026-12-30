package it.endip.freecam.mixin;

import it.endip.freecam.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void endips_freecam$move(float partialTicks, CallbackInfo ci) {
        if (!Freecam.isActive()) return;
        setRotation(Freecam.yaw(), Freecam.pitch());
        setPosition(Freecam.position(partialTicks));
        detached = true; // così vedi il tuo corpo
    }
}
