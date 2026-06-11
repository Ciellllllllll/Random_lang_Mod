package com.randomlangmod.forge.gui;

import com.randomlangmod.forge.config.ForgeRandomLangConfig;
import com.randomlangmod.forge.item.ForgeRandomItemImages;
import com.randomlangmod.forge.lang.ForgeRandomLanguageManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ForgeRandomLangConfigScreen extends Screen {
    private final Screen parent;
    private EditBox languages;

    public ForgeRandomLangConfigScreen(Screen parent) {
        super(ForgeConfigScreenLabels.title());
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 78;

        this.languages = new EditBox(this.font, center - 150, top + 24, 300, 20, ForgeConfigScreenLabels.languages());
        this.languages.setMaxLength(512);
        this.languages.setValue(ForgeRandomLangConfig.languageCodesAsText());
        this.addRenderableWidget(this.languages);

        this.addRenderableWidget(Button.builder(randomizeImagesText(), button -> {
            ForgeRandomLangConfig.toggleRandomizeImages();
            button.setMessage(randomizeImagesText());
            ForgeRandomLangConfig.save();
            ForgeRandomItemImages.rebuildPool();
        }).bounds(center - 150, top + 56, 145, 20).build());

        this.addRenderableWidget(Button.builder(shuffleTextText(), button -> {
            ForgeRandomLangConfig.toggleShuffleText();
            button.setMessage(shuffleTextText());
            ForgeRandomLangConfig.save();
            ForgeRandomLanguageManager.clearCache();
        }).bounds(center + 5, top + 56, 145, 20).build());

        this.addRenderableWidget(Button.builder(ForgeConfigScreenLabels.configLanguage(), button -> {
            ForgeRandomLangConfig.toggleConfigScreenLanguage();
            button.setMessage(ForgeConfigScreenLabels.configLanguage());
            ForgeRandomLangConfig.save();
        }).bounds(center - 150, top + 88, 300, 20).build());

        this.addRenderableWidget(Button.builder(ForgeConfigScreenLabels.resetCache(), button -> {
            ForgeRandomLanguageManager.clearCache();
            ForgeRandomItemImages.clearCache();
        }).bounds(center - 150, top + 120, 300, 20).build());

        this.addRenderableWidget(Button.builder(ForgeConfigScreenLabels.done(), button -> saveAndClose()).bounds(center - 100, top + 154, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, ForgeConfigScreenLabels.title(), this.width / 2, this.height / 2 - 104, 0xFFFFFF);
        graphics.drawString(this.font, ForgeConfigScreenLabels.languages(), this.width / 2 - 150, this.height / 2 - 58, 0xA0A0A0);
    }

    @Override
    public void onClose() {
        saveAndClose();
    }

    private void saveAndClose() {
        ForgeRandomLangConfig.setLanguageCodesFromText(this.languages.getValue());
        ForgeRandomLangConfig.save();
        ForgeRandomLanguageManager.clearCache();
        Minecraft.getInstance().setScreen(this.parent);
    }

    private static Component randomizeImagesText() {
        return ForgeConfigScreenLabels.randomizeImages(ForgeRandomLangConfig.get().randomizeItemImages);
    }

    private static Component shuffleTextText() {
        return ForgeConfigScreenLabels.shuffleText(ForgeRandomLangConfig.get().shuffleTranslatedText);
    }
}
