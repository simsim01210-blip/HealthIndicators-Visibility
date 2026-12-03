package safehealth;

import net.minecraft.class_269;
import net.minecraft.class_8113;
import org.joml.Vector3f;

final class MinecraftCompat {
    private MinecraftCompat() {}

    static boolean hasBelowNameScore(class_269 scoreboard) {
        return scoreboard.method_1189(2) != null;
    }

    static void rotateFixedDisplay(class_8113 display, float delta, Vector3f corner) {
        display.method_48863().transform(corner);
    }
}
