package com.darkneon.ui.client.module;

import com.darkneon.ui.client.module.modules.ArmorModule;
import com.darkneon.ui.client.module.modules.ClockModule;
import com.darkneon.ui.client.module.modules.CoordinatesModule;
import com.darkneon.ui.client.module.modules.CpsModule;
import com.darkneon.ui.client.module.modules.FpsModule;
import com.darkneon.ui.client.module.modules.FullbrightModule;
import com.darkneon.ui.client.module.modules.KeystrokesModule;
import com.darkneon.ui.client.module.modules.LowHpModule;
import com.darkneon.ui.client.module.modules.PingModule;
import com.darkneon.ui.client.module.modules.PotionStatusModule;
import com.darkneon.ui.client.module.modules.TargetHudModule;
import com.darkneon.ui.client.module.modules.WatermarkModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModuleManager instance;

    private final List<Module> modules = new ArrayList<>();
    private final Path configFile = FabricLoader.getInstance()
            .getConfigDir().resolve("darkneonui.json");

    private ModuleManager() {
        register(new WatermarkModule());
        register(new FpsModule());
        register(new CpsModule());
        register(new PingModule());
        register(new CoordinatesModule());
        register(new ClockModule());
        register(new KeystrokesModule());
        register(new ArmorModule());
        register(new PotionStatusModule());
        register(new TargetHudModule());
        register(new LowHpModule());
        register(new FullbrightModule());
    }

    public static ModuleManager get() {
        if (instance == null) {
            instance = new ModuleManager();
        }
        return instance;
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> modules() {
        return modules;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        for (Module module : modules) {
            if (type.isInstance(module)) {
                return (T) module;
            }
        }
        throw new IllegalStateException("Unknown module: " + type.getName());
    }

    public void load() {
        if (!Files.exists(configFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(configFile)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data == null || data.modules == null) {
                return;
            }
            for (Module module : modules) {
                Boolean saved = data.modules.get(module.id());
                if (saved != null) {
                    module.setEnabled(saved);
                }
            }
        } catch (Exception e) {
            com.darkneon.ui.DarkNeonUiClient.LOGGER.warn("Cannot read visuals config", e);
        }
    }

    public void save() {
        Data data = new Data();
        data.modules = new HashMap<>();
        for (Module module : modules) {
            data.modules.put(module.id(), module.isEnabled());
        }
        try {
            Files.createDirectories(configFile.getParent());
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            com.darkneon.ui.DarkNeonUiClient.LOGGER.warn("Cannot save visuals config", e);
        }
    }

    private static final class Data {
        Map<String, Boolean> modules = new HashMap<>();
    }
}
