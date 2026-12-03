package kaptainwutax.seedcrackerX.mixin;

import kaptainwutax.seedcrackerX.ui.SeedCrackerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a big "SeedCracker" button to the chat screen, so the panel opens without typing commands.
 */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"), require = 0)
    private void seedcracker$addButton(CallbackInfo ci) {
        int w = Math.min(this.width / 3, 160);
        int h = this.height < 250 ? 24 : 32;
        this.addRenderableWidget(Button.builder(Component.literal("SeedCracker"),
                        b -> Minecraft.getInstance().setScreen(new SeedCrackerScreen(null)))
                .bounds(6, 6, w, h).build());
    }
}
