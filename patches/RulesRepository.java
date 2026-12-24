package ru.mixergrief.moderatorassistant;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class RulesRepository {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<RuleEntry> rules = new ArrayList<>();
    private static String loadError = "";

    private RulesRepository() {}

    public static void load() {
        try {
            Path folder = FabricLoader.getInstance().getConfigDir().resolve("moderator-assistant");
            Files.createDirectories(folder);
            Path file = folder.resolve("rules.json");

            List<RuleEntry> loaded = readRules(file);
            if (loaded.isEmpty()) {
                // A stale/empty user config must not hide the rules bundled in the mod.
                loaded = readBundledRules();
                if (loaded.isEmpty()) {
                    throw new IllegalStateException("Встроенный rules.json пуст или не содержит правил");
                }
                try (Writer writer = Files.newBufferedWriter(file)) {
                    GSON.toJson(loaded, writer);
                }
            }

            loaded.removeIf(rule -> rule == null || rule.id() == null || rule.title() == null);
            if (loaded.isEmpty()) {
                throw new IllegalStateException("В базе нет корректных правил");
            }
            rules = loaded;
            loadError = "";
            System.out.println("[Moderator Assistant] Загружено правил: " + rules.size());
        } catch (Exception exception) {
            loadError = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
            System.err.println("[Moderator Assistant] Не удалось загрузить rules.json: " + loadError);
            rules = new ArrayList<>();
        }
    }

    private static List<RuleEntry> readRules(Path file) throws Exception {
        if (Files.notExists(file)) return new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(file)) {
            List<RuleEntry> loaded = GSON.fromJson(reader, new TypeToken<List<RuleEntry>>() {}.getType());
            return loaded == null ? new ArrayList<>() : loaded;
        }
    }

    private static List<RuleEntry> readBundledRules() throws Exception {
        try (InputStream in = RulesRepository.class.getResourceAsStream("/rules.json")) {
            if (in == null) throw new IllegalStateException("Встроенный rules.json не найден");
            try (Reader reader = new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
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
