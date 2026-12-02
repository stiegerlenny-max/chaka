package de.pbil.client;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;

/** Lokale Trainingsanzeigen: geben Timing-/Ausrüstungshinweise, führen aber keine Angriffe aus. */
final class TrainingModules {
    static void register(List<Module> list) {
        list.add(new MinecartTrainer());
        list.add(new AnchorTrainer());
        list.add(new CrystalTrainer());
        list.add(new MaceMovementTrainer());
    }

    private abstract static class Trainer extends Module {
        private final String readyText;
        private final String missingText;
        private final net.minecraft.world.item.Item required;

        Trainer(String name, String description, net.minecraft.world.item.Item required,
                String readyText, String missingText) {
            super(name, Category.MACRO, description);
            this.required = required;
            this.readyText = readyText;
            this.missingText = missingText;
        }

        @Override
        public void onRender(GuiGraphics g, float partialTick) {
            if (mc.player == null) return;
            boolean hasItem = mc.player.getMainHandItem().is(required)
                || mc.player.getOffhandItem().is(required);
            Hud.line(g, name + ": " + (hasItem ? readyText : missingText),
                hasItem ? 0xFF63E6A3 : 0xFFFFC45C);
        }
    }

    private static final class MinecartTrainer extends Trainer {
        MinecartTrainer() {
            super("Auto Kart", "Zeigt an, ob ein TNT-Minecart gehalten wird; Rechtsklick bleibt manuell.",
                Items.TNT_MINECART, "TNT-Minecart bereit – Rechtsklick manuell", "TNT-Minecart in die Hand nehmen");
        }
    }

    private static final class AnchorTrainer extends Trainer {
        AnchorTrainer() {
            super("Anchor Macro", "Trainingsanzeige für Respawn-Anker; keine automatischen Klicks.",
                Items.RESPAWN_ANCHOR, "Anker bereit – Ablauf manuell üben", "Respawn-Anker in die Hand nehmen");
        }
    }

    private static final class CrystalTrainer extends Trainer {
        CrystalTrainer() {
            super("Crystal Macro", "Trainingsanzeige für End-Kristalle; keine automatischen Platzierungen oder Angriffe.",
                Items.END_CRYSTAL, "Kristall bereit – Platzierung manuell üben", "End-Kristall in die Hand nehmen");
        }
    }

    private static final class MaceMovementTrainer extends Trainer {
        MaceMovementTrainer() {
            super("Mace Movement", "Zeigt Ausrüstung und Fallbewegung als Timing-Hilfe; greift nicht automatisch an.",
                Items.MACE, "Mace bereit – Falltiming beobachten", "Mace in die Hand nehmen");
        }

        @Override
        public void onRender(GuiGraphics g, float partialTick) {
            if (mc.player == null) return;
            boolean hasMace = mc.player.getMainHandItem().is(Items.MACE)
                || mc.player.getOffhandItem().is(Items.MACE);
            String motion = mc.player.getDeltaMovement().y < -0.08 ? "Fallphase" :
                mc.player.getDeltaMovement().y > 0.08 ? "Aufwärts" : "Neutral";
            Hud.line(g, name + ": " + (hasMace ? motion + " – manuell timen" : "Mace in die Hand nehmen"),
                hasMace ? 0xFF63E6A3 : 0xFFFFC45C);
        }
    }

    private TrainingModules() {}
}
