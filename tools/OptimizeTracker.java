import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;

final class OptimizeTracker {
    private OptimizeTracker() {}

    static void patch(ClassNode tracker) {
        MethodNode tick = method(tracker, "tick");
        int changed = 0;
        for (AbstractInsnNode insn : tick.instructions.toArray()) {
            if (insn instanceof MethodInsnNode call && call.name.equals("method_18112")) {
                // ClientWorld.getPlayers() is already maintained by the client.
                call.name = "method_18456";
                call.desc = "()Ljava/util/List;";
                changed++;
            }
        }
        if (changed != 1) throw new IllegalStateException("Expected one entity loop in tick");

        // Index only the player's list for each cleanup pass. No renderer or world accessor mixin is needed.
        MethodNode trim = method(tracker, "trimEntities");
        InsnList startIndex = new InsnList();
        startIndex.add(new VarInsnNode(ALOAD, 0));
        startIndex.add(new MethodInsnNode(INVOKESTATIC, "safehealth/PlayerIndex", "start", "(Lnet/minecraft/class_638;)V", false));
        trim.instructions.insert(startIndex);
        for (AbstractInsnNode node : trim.instructions.toArray())
            if (node.getOpcode() == RETURN)
                trim.instructions.insertBefore(node, new MethodInsnNode(INVOKESTATIC, "safehealth/PlayerIndex", "clear", "()V", false));

        MethodNode lookup = method(tracker, "getEntityFromUUID");
        lookup.instructions.clear();
        lookup.tryCatchBlocks.clear();
        if (lookup.localVariables != null) lookup.localVariables.clear();
        InsnList body = lookup.instructions;
        body.add(new VarInsnNode(ALOAD, 0));
        body.add(new MethodInsnNode(INVOKESTATIC, "safehealth/PlayerIndex", "find",
                "(Ljava/util/UUID;)Lnet/minecraft/class_1297;", false));
        body.add(new InsnNode(ARETURN));
    }

    static void patchConfig(ClassNode config) {
        // A fresh profile has no legacy toggle file. Keep the initialized defaults.
        MethodNode load = method(config, "load");
        LabelNode read = new LabelNode();
        InsnList guard = new InsnList();
        guard.add(new MethodInsnNode(INVOKESTATIC, "safehealth/ModeControls", "hasToggleFile", "()Z", false));
        guard.add(new JumpInsnNode(IFNE, read));
        guard.add(new InsnNode(RETURN));
        guard.add(read);
        guard.add(new FrameNode(F_SAME, 0, null, 0, null));
        load.instructions.insert(guard);

        // Holding the override key used to rewrite the same JSON every client tick.
        skipUnchanged(config, "setOverrideAllFiltersEnabled", "getOverrideAllFiltersEnabled");
        skipUnchanged(config, "setRenderingEnabled", "getRenderingEnabled");
    }

    private static void skipUnchanged(ClassNode config, String setter, String getter) {
        MethodNode target = method(config, setter);
        LabelNode changed = new LabelNode();
        InsnList check = new InsnList();
        check.add(new VarInsnNode(ILOAD, 0));
        check.add(new MethodInsnNode(INVOKESTATIC, config.name, getter, "()Z", false));
        check.add(new JumpInsnNode(IF_ICMPNE, changed));
        check.add(new InsnNode(RETURN));
        check.add(changed);
        check.add(new FrameNode(F_SAME, 0, null, 0, null));
        target.instructions.insert(check);
    }

    private static MethodNode method(ClassNode type, String name) {
        return type.methods.stream().filter(m -> name.equals(m.name)).findFirst().orElseThrow();
    }
}
