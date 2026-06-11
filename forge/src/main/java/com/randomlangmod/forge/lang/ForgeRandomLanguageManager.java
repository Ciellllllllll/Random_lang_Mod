package com.randomlangmod.forge.lang;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.randomlangmod.forge.config.ForgeRandomLangConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public final class ForgeRandomLanguageManager {
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {
    }.getType();

    private static final Map<String, Map<String, String>> LANGUAGES = new LinkedHashMap<>();
    private static final Map<String, String> TRANSLATION_CACHE = new ConcurrentHashMap<>();

    private ForgeRandomLanguageManager() {
    }

    public static CompletableFuture<Void> reload(net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier barrier, ResourceManager manager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
        return CompletableFuture.runAsync(() -> loadLanguages(manager), backgroundExecutor).thenCompose(barrier::wait).thenRunAsync(ForgeRandomLanguageManager::clearCache, gameExecutor);
    }

    public static void loadLanguages(ResourceManager manager) {
        LANGUAGES.clear();

        for (String code : ForgeRandomLangConfig.get().normalized().languageCodes) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("minecraft", "lang/" + code + ".json");
            Map<String, String> merged = new HashMap<>();
            for (Resource resource : manager.getResourceStack(id)) {
                try (Reader reader = resource.openAsReader()) {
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
        if (!ForgeRandomLangConfig.get().shuffleTranslatedText || text == null || text.length() < 2) {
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
        return key + "\u0000" + original + "\u0000" + ForgeRandomLangConfig.get().shuffleTranslatedText;
    }
}
