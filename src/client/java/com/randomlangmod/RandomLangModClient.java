package com.randomlangmod;

import com.randomlangmod.config.RandomLangConfig;
import com.randomlangmod.gui.RandomLangConfigScreen;
import com.randomlangmod.item.RandomItemImages;
import com.randomlangmod.lang.RandomLanguageManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class RandomLangModClient implements ClientModInitializer {
    public static final String MOD_ID = "randomlangmod";

    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        RandomLangConfig.load();

        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Identifier.of(MOD_ID, "language_reload");
            }

            @Override
            public void reload(ResourceManager manager) {
                RandomLanguageManager.reload(manager);
            }
        });

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.randomlangmod.open_config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.randomlangmod"
        ));

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> RandomItemImages.rebuildPool());
        ClientTickEvents.END_CLIENT_TICK.register(RandomLangModClient::openPendingConfig);
    }

    private static void openPendingConfig(MinecraftClient client) {
        while (openConfigKey.wasPressed()) {
            client.setScreen(new RandomLangConfigScreen(client.currentScreen));
        }
    }
}
