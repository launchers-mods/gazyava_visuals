package dev.gazyava.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.HashSet;
import java.util.Set;

public final class GazyavaVisualsClient implements ClientModInitializer {
    private static KeyMapping openMenu;
    private static final String[] MODULES = {"HUDArmor","HUDCooldowns","HUDCoordinates","HUDEffects","HUDInventory","HUDIsland","HUDKeyBinds","HUDKeyStrokes","HUDTarget","HUDTotems","FPSCounter","CPSCounter","Keystrokes","FullBright","Weather","Trails"};
    private static final Set<String> heldBinds = new HashSet<>();
    private static boolean windowTitleSet = false;

    @Override
    public void onInitializeClient() {
        VisualsHud.register();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.gazyava_visuals.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("gazyava_visuals", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!windowTitleSet && client.getWindow() != null) {
                client.getWindow().setTitle("Minecraft 1.21.11 | GAZYAVA VISUALS");
                windowTitleSet = true;
            }
            VisualsHud.tick(client);
            if (client.player != null && client.getWindow() != null && client.screen == null) {
                long window = GLFW.glfwGetCurrentContext();
                for (String module : MODULES) {
                    int key = BindManager.get(module);
                    if (key == 0) continue;
                    boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
                    if (down && heldBinds.add(module)) ModuleManager.toggle(module);
                    if (!down) heldBinds.remove(module);
                }
            }
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new GazyavaScreen());
            }
        });
    }
}
