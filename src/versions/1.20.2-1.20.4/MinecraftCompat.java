package safehealth;

import net.minecraft.class_269;
import net.minecraft.class_3532;
import net.minecraft.class_8113;
import net.minecraft.class_8646;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class MinecraftCompat {
    private MinecraftCompat() {}

    static boolean hasBelowNameScore(class_269 scoreboard) {
        return scoreboard.method_1189(class_8646.field_45158) != null;
    }

    static void rotateFixedDisplay(class_8113 display, float delta, Vector3f corner) {
        // Match DisplayEntityRenderer's interpolated yaw and pitch for FIXED billboards.
        float yaw = class_3532.method_17821(delta, display.field_5982, display.method_36454());
        float pitch = class_3532.method_16439(delta, display.field_6004, display.method_36455());
        float radians = (float) (Math.PI / 180.0);
        new Quaternionf().rotationYXZ(-yaw * radians, pitch * radians, 0).transform(corner);
    }
}
