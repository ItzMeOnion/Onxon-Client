package com.onxon.antiblockrotation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anti_block_rotation.json");

    public static Config INSTANCE = new Config();

    public boolean enabled = true;
    public String name = "";
    public String balance = "";
    public String shards = "";
    public String kills = "";
    public String deaths = "";
    public String playtime = "";

    /** Sidebar value lines, top to bottom, under the title. */
    public String[] lines() {
        return new String[] {balance, shards, kills, deaths, playtime};
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Config loaded = GSON.fromJson(reader, Config.class);
                    if (loaded != null) {
                        INSTANCE = loaded;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Anti block rotation] Failed to load config: " + e);
        }
    }

    public static void save() {
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (Exception e) {
            System.err.println("[Anti block rotation] Failed to save config: " + e);
        }
    }
}
