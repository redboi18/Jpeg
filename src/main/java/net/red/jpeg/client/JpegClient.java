package net.red.jpeg.client;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.util.Identifier;
import net.red.jpeg.client.config.JpegConfig;

public class JpegClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		DctCompress.init();
		JpegConfig.load();
	}

	public static Identifier id(String path) {
		return Identifier.of("jpeg", path);
	}
}
