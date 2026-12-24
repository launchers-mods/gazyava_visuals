package dev.gazyava.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class GazyavaVisualsClient implements ClientModInitializer {
    private static KeyMapping openMenu;
    private static boolean fullBrightWasEnabled;
    private static double previousGamma = 0.0;

    @Override
    public void onInitializeClient() {
        VisualsHud.register();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.gazyava_visuals.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("gazyava_visuals", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            VisualsHud.tick(client);
            boolean fullBright = ModuleManager.isEnabled("FullBright");
            if (fullBright && !fullBrightWasEnabled) {
                previousGamma = client.options.gamma().get();
                client.options.gamma().set(1.0);
                fullBrightWasEnabled = true;
            } else if (!fullBright && fullBrightWasEnabled) {
                client.options.gamma().set(previousGamma);
                fullBrightWasEnabled = false;
            }
            if (fullBright && client.options.gamma().get() < 1.0) {
                client.options.gamma().set(1.0);
            }
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new GazyavaScreen());
            }
        });
    }
}
