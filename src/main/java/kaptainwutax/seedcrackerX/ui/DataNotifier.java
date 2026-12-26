package kaptainwutax.seedcrackerX.ui;

import com.seedfinding.mcfeature.Feature;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** Short message above the hotbar and a quiet sound when new data is collected. */
public final class DataNotifier {

    private static long lastSound = 0;

    private DataNotifier() {
    }

    public static void onAdded(DataStorage storage, Feature.Data<?> data) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            Collected.Role role = Collected.role(data);
            String text = "+ " + Collected.name(data);
            if (role == Collected.Role.STEP1 || role == Collected.Role.STEP2) {
                double total = 0;
                for (DataStorage.Entry<Feature.Data<?>> e : storage.baseSeedData.snapshot()) {
                    if (Collected.role(e.data) == role) total += Collected.bits(e.data);
                }
                double need = role == Collected.Role.STEP1 ? Hints.LIFTING_BITS : Hints.DECORATOR_BITS;
                text += "  |  " + role.label + ": " + (int) total + " / " + (int) need;
            }
            mc.player.sendOverlayMessage(Component.literal(text));

            long now = System.currentTimeMillis();
            if (now - lastSound > 1500) {
                lastSound = now;
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F));
            }
        });
    }
}
