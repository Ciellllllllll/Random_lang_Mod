package com.randomlangmod.forge.gui;

import com.randomlangmod.forge.config.ForgeRandomLangConfig;
import net.minecraft.network.chat.Component;

public final class ForgeConfigScreenLabels {
    private ForgeConfigScreenLabels() {
    }

    public static Component title() {
        return text("Random Lang Mod 設定", "Random Lang Mod Settings");
    }

    public static Component languages() {
        return text("言語リスト", "Language list");
    }

    public static Component randomizeImages(boolean enabled) {
        return text("アイテム画像ランダム: " + onOff(enabled), "Randomize item images: " + onOff(enabled));
    }

    public static Component shuffleText(boolean enabled) {
        return text("文字並べ替え: " + onOff(enabled), "Shuffle translated text: " + onOff(enabled));
    }

    public static Component configLanguage() {
        String value = isJapanese() ? "日本語" : "English";
        return text("設定画面言語: " + value, "Settings language: " + value);
    }

    public static Component resetCache() {
        return text("ランダム選択を再生成", "Reset random choices");
    }

    public static Component done() {
        return text("完了", "Done");
    }

    private static Component text(String japanese, String english) {
        return Component.literal(isJapanese() ? japanese : english);
    }

    private static boolean isJapanese() {
        return "ja_jp".equals(ForgeRandomLangConfig.get().normalized().configScreenLanguage);
    }

    private static String onOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }
}
