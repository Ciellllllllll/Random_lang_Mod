package com.randomlangmod.gui;

import com.randomlangmod.config.RandomLangConfig;
import com.randomlangmod.item.RandomItemImages;
import com.randomlangmod.lang.RandomLanguageManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class RandomLangConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget languages;

    public RandomLangConfigScreen(Screen parent) {
        super(Text.translatable("randomlangmod.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 78;

        this.languages = new TextFieldWidget(this.textRenderer, center - 150, top + 24, 300, 20, Text.translatable("randomlangmod.config.languages"));
        this.languages.setMaxLength(512);
        this.languages.setText(RandomLangConfig.languageCodesAsText());
        this.addDrawableChild(this.languages);

        this.addDrawableChild(ButtonWidget.builder(randomizeImagesText(), button -> {
            RandomLangConfig.toggleRandomizeImages();
            button.setMessage(randomizeImagesText());
            RandomLangConfig.save();
            RandomItemImages.rebuildPool();
        }).dimensions(center - 150, top + 56, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(shuffleTextText(), button -> {
            RandomLangConfig.toggleShuffleText();
            button.setMessage(shuffleTextText());
            RandomLangConfig.save();
            RandomLanguageManager.clearCache();
        }).dimensions(center + 5, top + 56, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("randomlangmod.config.reset_cache"), button -> {
            RandomLanguageManager.clearCache();
            RandomItemImages.clearCache();
        }).dimensions(center - 150, top + 88, 300, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("randomlangmod.config.save"), button -> saveAndClose()).dimensions(center - 100, top + 122, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 104, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.translatable("randomlangmod.config.languages"), this.width / 2 - 150, this.height / 2 - 58, 0xA0A0A0);
    }

    @Override
    public void close() {
        saveAndClose();
    }

    private void saveAndClose() {
        RandomLangConfig.setLanguageCodesFromText(this.languages.getText());
        RandomLangConfig.save();
        RandomLanguageManager.clearCache();
        MinecraftClient.getInstance().setScreen(this.parent);
    }

    private static Text randomizeImagesText() {
        return Text.translatable(
                "randomlangmod.config.randomize_images",
                Text.translatable(RandomLangConfig.get().randomizeItemImages ? "randomlangmod.config.on" : "randomlangmod.config.off")
        );
    }

    private static Text shuffleTextText() {
        return Text.translatable(
                "randomlangmod.config.shuffle_text",
                Text.translatable(RandomLangConfig.get().shuffleTranslatedText ? "randomlangmod.config.on" : "randomlangmod.config.off")
        );
    }
}
