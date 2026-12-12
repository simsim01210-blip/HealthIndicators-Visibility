package safehealth.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import safehealth.HealthDraw;
import safehealth.LunarNameRender;
import safehealth.MountedHealth;
import safehealth.SafeVisibility;

@Mixin(targets = "net.minecraft.class_1007", remap = false)
abstract class LunarLabelMixin {
    @WrapMethod(method = "method_4213(Lnet/minecraft/class_742;Lnet/minecraft/class_2561;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V", require = 0)
    private void safehealth$drawAfterLunarName(class_742 player, class_2561 label, class_4587 matrices,
            class_4597 consumers, int light, Operation<Void> next) {
        LunarNameRender.Scope scope = LunarNameRender.begin(player, null);
        try {
            next.call(player, label, matrices, consumers, light);
        } finally {
            LunarNameRender.end(scope);
        }
        safehealth$finish(scope, player, matrices, consumers, light);
    }

    // Some clients draw names directly in PlayerEntityRenderer.render.
    @WrapMethod(method = "method_4215(Lnet/minecraft/class_742;FFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V", require = 0)
    private void safehealth$player(class_742 player, float yaw, float delta, class_4587 matrices,
            class_4597 consumers, int light, Operation<Void> next) {
        LunarNameRender.Scope scope = LunarNameRender.begin(player, matrices.method_23760().method_23761());
        try {
            next.call(player, yaw, delta, matrices, consumers, light);
        } finally {
            LunarNameRender.end(scope);
        }
        safehealth$finish(scope, player, matrices, consumers, light);
    }

    @org.spongepowered.asm.mixin.Unique
    private void safehealth$finish(LunarNameRender.Scope scope, class_742 player, class_4587 matrices,
            class_4597 consumers, int light) {
        if (!scope.needsIndicator() || !((Object) this instanceof HealthDraw health)) return;
        class_310 client = class_310.method_1551();
        if (client == null || client.field_1724 == null) return;
        float delta = client.method_1488();
        // Custom nameplates finish after the player's score translation has been popped.
        // Vanilla draws inside that translation and never reaches this fallback.
        float lift = SafeVisibility.scoreboardLift(player, client.method_1561().method_23168(player));
        if (lift != 0) {
            matrices.method_22903();
            matrices.method_22904(0, lift, 0);
        }
        try {
            health.safehealth$draw(player, 0, delta, matrices, consumers, light);
            MountedHealth.drawAbove(player, delta, client, matrices, consumers, light);
        } finally {
            if (lift != 0) matrices.method_22909();
        }
    }
}
