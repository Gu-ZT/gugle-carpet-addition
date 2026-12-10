package dev.dubhe.gugle.carpet.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import dev.dubhe.gugle.carpet.GcaExtension;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
//#if MC >= 260400
//$$ import net.minecraft.commands.suggestions.SuggestionProviders;
//#endif
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class GcaConfig<T extends IConfigNode> {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final Map<String, GcaConfig<?>> CONFIGS = new LinkedHashMap<>();

    private final Map<String, T> contents = new LinkedHashMap<>();
    @Nullable
    private MinecraftServer server;
    private final String name;
    private final String filename;
    private final Codec<Map<String, T>> codec;

    private GcaConfig(String name, Codec<T> codec) {
        this.name = name;
        this.filename = name + ".json";
        this.codec = Codec.unboundedMap(Codec.STRING, codec);
    }

    public static <T extends IConfigNode> GcaConfig<T> create(String name, Codec<T> codec) {
        return create(name, codec, true);
    }

    @SuppressWarnings("unchecked")
    public static <T extends IConfigNode> GcaConfig<T> create(String name, Codec<T> codec, boolean global) {
        Supplier<GcaConfig<T>> factory = () -> new GcaConfig<>(name, codec);
        return global ? (GcaConfig<T>) CONFIGS.computeIfAbsent(name, key -> factory.get()) : factory.get();
    }

    public void update(T value) {
        this.update(value, true);
    }

    public void update(T value, boolean dirty) {
        this.contents.put(value.name(), value);
        if (dirty) this.setDirty();
    }

    public void set(Collection<T> values) {
        this.contents.clear();
        for (T value : values) {
            this.contents.put(value.name(), value);
        }
        this.setDirty();
    }

    @Nullable
    public T remove(String name) {
        if (!this.contents.containsKey(name)) return null;
        T removed = this.contents.remove(name);
        this.setDirty();
        return removed;
    }

    public boolean contains(String name) {
        return this.contents.containsKey(name);
    }

    @Nullable
    public T get(String name) {
        return this.contents.get(name);
    }

    public Collection<T> values() {
        return this.contents.values();
    }

    public void clear() {
        this.contents.clear();
        this.setDirty();
    }

    @Nullable
    public MinecraftServer getServer() {
        return this.server;
    }

    public String name() {
        return this.name;
    }

    public void tryInit(CommandContext<CommandSourceStack> context) {
        MinecraftServer server = context.getSource().getServer();
        this.tryInit(server);
    }

    public void tryInit(MinecraftServer server) {
        if (server == this.server) return;
        GcaExtension.LOGGER.info("Initializing config: {}", this.filename);
        this.server = server;
        this.contents.clear();

        Path path = this.getFilePath();

        try {
            String json = this.getOrCreateFile(path);
            this.codec.parse(JsonOps.INSTANCE, JsonParser.parseString(json))
                .result()
                .ifPresent(this.contents::putAll);
        } catch (IOException e) {
            GcaExtension.LOGGER.error("Failed to create config file: {}", this.filename, e);
        }
    }

    public SuggestionProvider<CommandSourceStack> suggestKeys() {
        //#if MC >= 260400
        //$$ return SuggestionProviders.serverOnly((server, context, builder) -> {
        //#else
        return (context, builder) -> {
            MinecraftServer server = context.getSource().getServer();
        //#endif
            this.tryInit(server);
            return SharedSuggestionProvider.suggest(this.contents.keySet(), builder);
        //#if MC >= 260400
        //$$ });
        //#else
        };
        //#endif
    }

    private Path getFilePath() {
        return this.server.getWorldPath(LevelResource.ROOT)
            .resolve("serverconfig")
            .resolve(GcaExtension.MOD_NAME.toLowerCase())
            .resolve(this.filename);
    }

    public void close() {
        this.server = null;
        this.contents.clear();
    }

    public String getOrCreateFile(Path path) throws IOException {
        File file = path.toFile();
        if (!file.exists() || !file.isFile()) {
            file.getParentFile().mkdirs();
            Files.writeString(path, "{}", StandardCharsets.UTF_8);
            return "{}";
        }
        return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    public void setDirty() {
        if (this.server == null) return;

        Path path = this.getFilePath();

        try {
            path.toFile().getParentFile().mkdirs();
            DataResult<JsonElement> result = this.codec.encodeStart(JsonOps.INSTANCE, this.contents);
            if (result.error().isPresent()) {
                GcaExtension.LOGGER.error("Failed to encode config: {}", result.error().get().message());
                return;
            }

            JsonElement json = result.result().orElseThrow();
            Files.writeString(path, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException e) {
            GcaExtension.LOGGER.error("Failed to save config file: {}", this.filename, e);
        }
    }
}
