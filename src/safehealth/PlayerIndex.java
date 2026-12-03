package safehealth;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.class_1297;
import net.minecraft.class_638;

public final class PlayerIndex {
    // The original tracker runs entirely on the client tick thread.
    private static final Map<UUID, class_1297> PLAYERS = new HashMap<>();

    private PlayerIndex() {}

    public static void start(class_638 world) {
        PLAYERS.clear();
        for (var player : world.method_18456()) PLAYERS.put(player.method_5667(), player);
    }

    public static class_1297 find(UUID id) {
        return PLAYERS.get(id);
    }

    public static void clear() {
        PLAYERS.clear();
    }
}
