package com.randomlangmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class RandomLangConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("randomlangmod.json");

    private static RandomLangConfigData data = RandomLangConfigData.defaults();

    private RandomLangConfig() {
    }

    public static RandomLangConfigData get() {
        return data;
    }

    public static void load() {
        if (Files.notExists(CONFIG_PATH)) {
            data = RandomLangConfigData.defaults();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            RandomLangConfigData loaded = GSON.fromJson(reader, RandomLangConfigData.class);
            data = loaded == null ? RandomLangConfigData.defaults() : loaded.normalized();
        } catch (IOException exception) {
            data = RandomLangConfigData.defaults();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data.normalized(), writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static void setLanguageCodesFromText(String text) {
        List<String> codes = new ArrayList<>();
        for (String part : text.split(",")) {
            String code = part.trim().toLowerCase(Locale.ROOT);
            if (!code.isEmpty() && !codes.contains(code)) {
                codes.add(code);
            }
        }
        data.languageCodes = codes.isEmpty() ? RandomLangConfigData.defaults().languageCodes : codes;
    }

    public static String languageCodesAsText() {
        return String.join(", ", data.normalized().languageCodes);
    }

    public static void toggleRandomizeImages() {
        data.randomizeItemImages = !data.randomizeItemImages;
    }

    public static void toggleShuffleText() {
        data.shuffleTranslatedText = !data.shuffleTranslatedText;
    }

    public static void toggleConfigScreenLanguage() {
        data.configScreenLanguage = "ja_jp".equals(data.configScreenLanguage) ? "en_us" : "ja_jp";
    }

    public static final class RandomLangConfigData {
        public List<String> languageCodes = new ArrayList<>();
        public boolean randomizeItemImages = true;
        public boolean shuffleTranslatedText = false;
        public String configScreenLanguage = "ja_jp";

        public static RandomLangConfigData defaults() {
            RandomLangConfigData defaults = new RandomLangConfigData();
            defaults.languageCodes = new ArrayList<>(Arrays.asList("en_us", "ja_jp", "de_de", "fr_fr", "es_es", "ko_kr", "zh_cn"));
            defaults.randomizeItemImages = true;
            defaults.shuffleTranslatedText = false;
            defaults.configScreenLanguage = "ja_jp";
            return defaults;
        }

        public RandomLangConfigData normalized() {
            if (languageCodes == null || languageCodes.isEmpty()) {
                languageCodes = defaults().languageCodes;
            }

            List<String> normalizedCodes = new ArrayList<>();
            for (String code : languageCodes) {
                if (code == null) {
                    continue;
                }
                String normalized = code.trim().toLowerCase(Locale.ROOT);
                if (!normalized.isEmpty() && !normalizedCodes.contains(normalized)) {
                    normalizedCodes.add(normalized);
                }
            }
            languageCodes = normalizedCodes.isEmpty() ? defaults().languageCodes : normalizedCodes;
            if (!"ja_jp".equals(configScreenLanguage) && !"en_us".equals(configScreenLanguage)) {
                configScreenLanguage = defaults().configScreenLanguage;
            }
            return this;
        }
    }
}
