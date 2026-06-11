package com.randomlangmod.forge;

import com.mojang.blaze3d.platform.InputConstants;
import com.randomlangmod.forge.config.ForgeRandomLangConfig;
import com.randomlangmod.forge.gui.ForgeRandomLangConfigScreen;
import com.randomlangmod.forge.item.ForgeRandomItemImages;
import com.randomlangmod.forge.lang.ForgeRandomLanguageManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod(RandomLangModForge.MOD_ID)
public final class RandomLangModForge {
    public static final String MOD_ID = "randomlangmod";

    private static KeyMapping openConfigKey;

    public RandomLangModForge() {
        ForgeRandomLangConfig.load();
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(ForgeRandomLangConfigScreen::new)
        );
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(ForgeRandomItemImages::rebuildPool);
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            openConfigKey = new KeyMapping(
                    "key.randomlangmod.open_config",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    "category.randomlangmod"
            );
            event.register(openConfigKey);
        }

        @SubscribeEvent
        public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(ForgeRandomLanguageManager::reload);
        }
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || openConfigKey == null) {
                return;
            }

            Minecraft client = Minecraft.getInstance();
            while (openConfigKey.consumeClick()) {
                client.setScreen(new ForgeRandomLangConfigScreen(client.screen));
            }
        }
    }
}
