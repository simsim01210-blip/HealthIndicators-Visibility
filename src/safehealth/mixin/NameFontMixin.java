package safehealth.mixin;

import net.minecraft.class_327;
import net.minecraft.class_4597;
import net.minecraft.class_5481;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import safehealth.LunarNameRender;

// Client nameplates can bypass EntityRenderer's Text overload entirely.
// Observe completed foreground runs only while a player label is being rendered.
@Mixin(value = class_327.class, remap = false)
abstract class NameFontMixin {
    @ModifyReturnValue(method = "method_27530", at = @At("RETURN"), require = 0)
    private float safehealth$ordered(float end, class_5481 glyphs, float x, float y, int color, boolean shadow,
            Matrix4f pose, class_4597 buffers, class_327.class_6415 layer, int background,
            int light) {
        if (!shadow && layer == class_327.class_6415.field_33993 && (color >>> 24) != 0
                && LunarNameRender.listening() && end > x)
            LunarNameRender.record(glyphs, pose, x, y, end);
        return end;
    }

    @ModifyReturnValue(method = "method_1724", at = @At("RETURN"), require = 0)
    private float safehealth$string(float end, String text, float x, float y, int color, boolean shadow,
            Matrix4f pose, class_4597 buffers, class_327.class_6415 layer, int background,
            int light) {
        if (!shadow && layer == class_327.class_6415.field_33993 && (color >>> 24) != 0
                && LunarNameRender.listening() && end > x)
            LunarNameRender.recordText(text, pose, x, y, end);
        return end;
    }
}
