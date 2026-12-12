package safehealth;

import net.minecraft.class_5481;
import net.minecraft.class_742;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import io.github.adytech99.healthindicators.HealthIndicatorsMod;

public final class LunarNameRender {
    // All access is on the render thread. Nesting restores the outer player scope.
    private static final java.util.regex.Pattern COLORS =
            java.util.regex.Pattern.compile("(?i)§[0-9a-fl-or]");
    private static Scope current;
    private static boolean reported;

    public static final class Scope {
        private final Scope previous = current;
        private final class_742 player;
        private final Vector3f head;
        private boolean customNameDrawn;
        private boolean vanillaNameDrawn;

        private Scope(class_742 player, Matrix4f origin) {
            this.player = player;
            head = origin == null ? null : origin.transformPosition(0, player.method_51152(), 0, new Vector3f());
        }

        // Outside the label method, reject text elsewhere on the player model.
        private boolean atHead(Matrix4f pose, float x, float y, float end) {
            if (head == null) return true;
            Vector3f center = pose.transformPosition((x + end) * 0.5f, y, 0, new Vector3f());
            return center.distanceSquared(head) < 0.25f;
        }

        public boolean needsIndicator() {
            if (!customNameDrawn || vanillaNameDrawn) return false;
            if (!reported) {
                reported = true;
                HealthIndicatorsMod.LOGGER.info("Health bar matched a custom nameplate in the {} renderer",
                        head == null ? "label" : "player");
            }
            return true;
        }
    }

    private LunarNameRender() {}

    public static Scope begin(class_742 player, Matrix4f origin) {
        current = new Scope(player, origin);
        return current;
    }

    public static void end(Scope scope) {
        current = scope.previous;
        if (current != null && current.player == scope.player
                && (scope.vanillaNameDrawn || scope.customNameDrawn)) current.vanillaNameDrawn = true;
    }

    public static void vanillaNameDrawn(Object player) {
        if (current != null && player == current.player) current.vanillaNameDrawn = true;
    }

    public static boolean listening() {
        return current != null && !current.customNameDrawn && !current.vanillaNameDrawn;
    }

    public static void record(class_5481 glyphs, Matrix4f position, float x, float y, float end) {
        Scope scope = current;
        if (scope == null || scope.customNameDrawn || scope.vanillaNameDrawn) return;
        StringBuilder value = new StringBuilder();
        glyphs.accept((index, style, codePoint) -> {
            value.appendCodePoint(style.method_10987() ? 0xFFFD : codePoint);
            return value.length() < 256;
        });
        recordText(value.toString(), position, x, y, end);
    }

    public static void recordText(String visible, Matrix4f position, float x, float y, float end) {
        if (!listening() || visible.isBlank() || visible.length() >= 256 || visible.indexOf(0xFFFD) >= 0) return;
        Scope scope = current;
        // A client may send legacy team colors as part of the raw name.
        // Leave obfuscation (§k) and unknown codes unmatched.
        if (visible.indexOf('§') >= 0) {
            if (visible.contains("§k") || visible.contains("§K")) return;
            visible = COLORS.matcher(visible).replaceAll("");
            if (visible.isBlank()) return;
        }
        String displayName = scope.player.method_5476().getString();
        if (!displayName.isBlank() && (displayName.equals(visible) || scope.player.method_7334().getName().equals(visible))
                && scope.atHead(position, x, y, end) && SafeVisibility.labelOnScreen(position, x, y, end)) {
            scope.customNameDrawn = true;
        }
    }
}
