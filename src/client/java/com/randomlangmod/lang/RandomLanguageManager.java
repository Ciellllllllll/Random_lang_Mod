package com.randomlangmod.lang;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.randomlangmod.config.RandomLangConfig;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public final class RandomLanguageManager {
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {
    }.getType();

    private static final Map<String, Map<String, String>> LANGUAGES = new LinkedHashMap<>();
    private static final Map<String, String> TRANSLATION_CACHE = new ConcurrentHashMap<>();

    private RandomLanguageManager() {
    }

    public static void reload(ResourceManager manager) {
        LANGUAGES.clear();
        TRANSLATION_CACHE.clear();

        for (String code : RandomLangConfig.get().normalized().languageCodes) {
            Identifier id = Identifier.of("minecraft", "lang/" + code + ".json");
            Map<String, String> merged = new HashMap<>();
            for (Resource resource : manager.getAllResources(id)) {
                try (Reader reader = resource.getReader()) {
                    Map<String, String> loaded = GSON.fromJson(reader, MAP_TYPE);
                    if (loaded != null) {
                        merged.putAll(loaded);
                    }
                } catch (RuntimeException | IOException ignored) {
                }
            }
            if (!merged.isEmpty()) {
                LANGUAGES.put(code, merged);
            }
        }
    }

    public static String translate(String key, String original) {
        if (LANGUAGES.isEmpty() || key == null || key.isEmpty()) {
            return maybeShuffle(key, original);
        }

        return TRANSLATION_CACHE.computeIfAbsent(cacheKey(key, original), unused -> {
            List<String> candidates = new ArrayList<>();
            for (Map<String, String> language : LANGUAGES.values()) {
                String translated = language.get(key);
                if (translated != null && !translated.isBlank()) {
                    candidates.add(translated);
                }
            }

            String selected = candidates.isEmpty() ? original : candidates.get(stableRandom(key).nextInt(candidates.size()));
            return maybeShuffle(key, selected);
        });
    }

    public static void clearCache() {
        TRANSLATION_CACHE.clear();
    }

    private static String maybeShuffle(String key, String text) {
        if (!RandomLangConfig.get().shuffleTranslatedText || text == null || text.length() < 2) {
            return text;
        }

        List<Integer> codePoints = new ArrayList<>();
        text.codePoints().forEach(codePoints::add);
        Collections.shuffle(codePoints, stableRandom(key + ":" + text));

        StringBuilder builder = new StringBuilder(text.length());
        for (Integer codePoint : codePoints) {
            builder.appendCodePoint(codePoint);
        }
        return builder.toString();
    }

    private static Random stableRandom(String seed) {
        return new Random(seed == null ? 0L : seed.hashCode() * 31L + 0x6A09E667F3BCC909L);
    }

    private static String cacheKey(String key, String original) {
        return key + "\u0000" + original + "\u0000" + RandomLangConfig.get().shuffleTranslatedText;
    }
}
