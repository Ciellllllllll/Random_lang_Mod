package com.randomlangmod.gui;

import com.randomlangmod.config.RandomLangConfig;
import net.minecraft.text.Text;

public final class ConfigScreenLabels {
    private ConfigScreenLabels() {
    }

    public static Text title() {
        return text("Random Lang Mod 設定", "Random Lang Mod Settings");
    }

    public static Text languages() {
        return text("言語リスト", "Language list");
    }

    public static Text randomizeImages(boolean enabled) {
        return text("アイテム画像ランダム: " + onOff(enabled), "Randomize item images: " + onOff(enabled));
    }

    public static Text shuffleText(boolean enabled) {
        return text("文字並べ替え: " + onOff(enabled), "Shuffle translated text: " + onOff(enabled));
    }

    public static Text configLanguage() {
        String value = isJapanese() ? "日本語" : "English";
        return text("設定画面言語: " + value, "Settings language: " + value);
    }

    public static Text resetCache() {
        return text("ランダム選択を再生成", "Reset random choices");
    }

    public static Text done() {
        return text("完了", "Done");
    }

    private static Text text(String japanese, String english) {
        return Text.literal(isJapanese() ? japanese : english);
    }

    private static boolean isJapanese() {
        return "ja_jp".equals(RandomLangConfig.get().normalized().configScreenLanguage);
    }

    private static String onOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }
}
