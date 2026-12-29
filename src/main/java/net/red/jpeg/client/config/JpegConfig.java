package net.red.jpeg.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.red.jpeg.client.DctCompress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JpegConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("jpeg");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("jpeg.json");

    private static final class Data {
        boolean enabled = true;
        int quality = 80;
        int blockSize = 8;
    }

    private JpegConfig() {}

    public static void load() {
        if (Files.notExists(PATH)) {
            save();
            return;
        }

        try {
            Data data = GSON.fromJson(Files.readString(PATH), Data.class);
            if (data == null) {
                return;
            }

            DctCompress.enabled = data.enabled;
            DctCompress.quality = Math.clamp(data.quality, 1, 100);
            DctCompress.blockSize = Integer.highestOneBit(Math.clamp(data.blockSize, 2, 64));
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Failed to read {}, using defaults", PATH, e);
        }
    }

    public static void save() {
        Data data = new Data();

        data.enabled = DctCompress.enabled;
        data.quality = DctCompress.quality;
        data.blockSize = DctCompress.blockSize;

        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(data));
        } catch (IOException e) {
            LOGGER.error("Failed to write {}", PATH, e);
        }
    }
}
