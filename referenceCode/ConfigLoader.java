package com.emcraft.factions;

import java.io.InputStream;
import java.util.Map;

import org.yaml.snakeyaml.Yaml;

public class ConfigLoader {
    
    private static Yaml yaml = new Yaml();
    private static Map<String, Object> config;

    public static void loadConfig() {

        InputStream file = ConfigLoader.class.getResourceAsStream("/config.yml");
        config = yaml.load(file);

        Factions.LOGGER.info("Loaded config: {}", config);

    }

    public static Object getConfigEntry(String entryKey) {
        return config.get(entryKey);
    }
    
}