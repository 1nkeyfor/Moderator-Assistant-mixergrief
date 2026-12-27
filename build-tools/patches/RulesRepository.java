package ru.mixergrief.moderatorassistant;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RulesRepository {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<RuleEntry> rules = new ArrayList<>();
    private static String loadError = "";

    private RulesRepository() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve("moderator-assistant").resolve("rules.json");
        try {
            Files.createDirectories(file.getParent());

            List<RuleEntry> bundled = readBundledRules();
            bundled.removeIf(RulesRepository::invalidRule);
            if (bundled.isEmpty()) {
                throw new IllegalStateException("Встроенная база правил пуста или повреждена");
            }

            // Start with the complete built-in index. Preserve user edits for matching IDs,
            // but always add newly introduced official rules missing from an older config.
            Map<String, RuleEntry> merged = new LinkedHashMap<>();
            for (RuleEntry rule : bundled) merged.put(rule.id(), rule);

            String externalError = "";
            try {
                for (RuleEntry rule : readRules(file)) {
                    // Rule 2.6 has a fixed 7-day ban; do not let an older local config
                    // overwrite the corrected punishment data from the bundled rules.
                    if (!invalidRule(rule) && !"2.6".equals(rule.id())) {
                        merged.put(rule.id(), rule);
                    }
                }
            } catch (Exception ex) {
                externalError = message(ex);
            }

            rules = new ArrayList<>(merged.values());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(rules, writer);
            }

            loadError = "";
            System.out.println("[Moderator Assistant] Загружено правил: " + rules.size());
            if (!externalError.isBlank()) {
                System.out.println("[Moderator Assistant] Старый rules.json восстановлен: " + externalError);
            }
        } catch (Exception exception) {
            loadError = message(exception);
            System.err.println("[Moderator Assistant] Не удалось загрузить rules.json: " + loadError);
            rules = new ArrayList<>();
        }
    }

    private static boolean invalidRule(RuleEntry rule) {
        return rule == null || rule.id() == null || rule.id().isBlank()
                || rule.title() == null || rule.title().isBlank();
    }

    private static String message(Exception exception) {
        return exception.getMessage() == null
                ? exception.getClass().getSimpleName() : exception.getMessage();
    }

    private static List<RuleEntry> readRules(Path file) throws Exception {
        if (Files.notExists(file)) return new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<RuleEntry> loaded = GSON.fromJson(reader, new TypeToken<List<RuleEntry>>() {}.getType());
            return loaded == null ? new ArrayList<>() : loaded;
        }
    }

    private static List<RuleEntry> readBundledRules() throws Exception {
        try (InputStream in = RulesRepository.class.getResourceAsStream("/rules.json")) {
            if (in == null) throw new IllegalStateException("Встроенный rules.json не найден");
            try (Reader reader = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
                List<RuleEntry> loaded = GSON.fromJson(reader, new TypeToken<List<RuleEntry>>() {}.getType());
                return loaded == null ? new ArrayList<>() : loaded;
            }
        }
    }

    public static List<RuleEntry> all() { return List.copyOf(rules); }
    public static String loadError() { return loadError; }
    public static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("moderator-assistant/rules.json");
    }
}
