package safehealth;

import net.minecraft.class_5481;
import net.minecraft.class_742;
import org.joml.Matrix4f;

public final class LunarNameRender {
    // All access is on the render thread. Nesting restores the outer player scope.
    private static Scope current;

    public static final class Scope {
        private final Scope previous = current;
        private final class_742 player;
        private boolean lunarNameDrawn;
        private boolean vanillaNameDrawn;

        private Scope(class_742 player) { this.player = player; }

        public boolean needsIndicator() { return lunarNameDrawn && !vanillaNameDrawn; }
    }

    private LunarNameRender() {}

    public static Scope begin(class_742 player) {
        current = new Scope(player);
        return current;
    }

    public static void end(Scope scope) { current = scope.previous; }

    public static void vanillaNameDrawn(Object player) {
        if (current != null && player == current.player) current.vanillaNameDrawn = true;
    }

    public static void record(class_5481 glyphs, Matrix4f position, float x, float y, float end) {
        Scope scope = current;
        if (scope == null || scope.lunarNameDrawn || scope.vanillaNameDrawn) return;
        StringBuilder value = new StringBuilder();
        glyphs.accept((index, style, codePoint) -> {
            value.appendCodePoint(style.method_10987() ? 0xFFFD : codePoint);
            return value.length() < 256;
        });
        String visible = value.toString();
        String displayName = scope.player.method_5476().getString();
        if (!displayName.isBlank() && displayName.equals(visible)
                && SafeVisibility.labelOnScreen(position, x, y, end)) scope.lunarNameDrawn = true;
    }
}
