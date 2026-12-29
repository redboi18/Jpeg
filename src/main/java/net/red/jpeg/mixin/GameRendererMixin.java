package net.red.jpeg.mixin;

import net.minecraft.client.render.GameRenderer;
import net.red.jpeg.client.DctCompress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void jpeg$dct(CallbackInfo ci) {
        if (DctCompress.enabled) {
            DctCompress.run();
        }
    }
}
