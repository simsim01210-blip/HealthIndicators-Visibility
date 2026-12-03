package safehealth.mixin;

import net.minecraft.class_327;
import net.minecraft.class_4597;
import net.minecraft.class_5481;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import safehealth.LunarNameRender;

@Pseudo
@Mixin(targets = "com.moonsworth.lunar.f.g.e.e.a.f", remap = false)
abstract class LunarGlyphMixin {
    @Inject(method = "b(Lnet/minecraft/class_327;ZZLnet/minecraft/class_5481;FFIZLcom/moonsworth/lunar/c/c/b/b;Lnet/minecraft/class_4597;ZII)F",
            at = @At("RETURN"), require = 0)
    private static void safehealth$afterDepthTestedGlyphs(class_327 font, boolean first, boolean second,
            class_5481 glyphs, float x, float y, int color, boolean shadow, @Coerce Object matrix,
            class_4597 consumers, boolean seeThrough, int background, int light, CallbackInfoReturnable<Float> result) {
        if (!shadow && !seeThrough && (color >>> 24) > 0 && result.getReturnValueF() > x
                && matrix instanceof Matrix4f position) {
            LunarNameRender.record(glyphs, position, x, y, result.getReturnValueF());
        }
    }
}
