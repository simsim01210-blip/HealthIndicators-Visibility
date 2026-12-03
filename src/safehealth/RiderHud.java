package safehealth;

import io.github.adytech99.healthindicators.config.Config;
import io.github.adytech99.healthindicators.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class RiderHud {
    private RiderHud() {}

    static void register() {
        HudRenderCallback.EVENT.register(RiderHud::render);
    }

    private static void render(class_332 context, float delta) {
        var client = class_310.method_1551();
        var rider = client.field_1724;
        if (ModeControls.isStacked() || !Config.getRenderingEnabled() || rider == null
                || !class_310.method_1498() || client.field_1755 != null || client.method_18506() != null
                || client.method_1560() != rider || rider.method_7325()
                || !client.field_1690.method_31044().method_31034()
                || !(rider.method_5854() instanceof class_1309 mount)
                || !IndicatorPlacement.isMount(mount) || !mount.method_5805()
                || !Geometry.visible(mount, delta, client, rider.method_5836(delta))) return;

        int center = context.method_51421() / 2;
        int y = context.method_51443() - 87;
        var config = ModConfig.HANDLER.instance();
        context.method_25300(client.field_1772, healthLine(mount instanceof net.minecraft.class_7689 ? "낙타" : "말", mount),
                center, y, IndicatorPlacement.numberColor(0xFFFFFFFF, mount));
        if (config.players)
            context.method_25300(client.field_1772, healthLine("플레이어", rider), center, y - 11, 0xFFFF6666);
    }

    private static String healthLine(String name, class_1309 entity) {
        return name + " " + (int)Math.ceil(entity.method_6032() + entity.method_6067())
                + " / " + (int)Math.ceil(entity.method_6063());
    }
}
