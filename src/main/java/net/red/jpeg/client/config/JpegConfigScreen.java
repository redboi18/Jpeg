package net.red.jpeg.client.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.red.jpeg.client.DctCompress;

public class JpegConfigScreen {
    public static Screen build(Screen parentScreen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parentScreen)
                .setTitle(Text.translatable("title.jpeg.config"))
                .setSavingRunnable(JpegConfig::save);;

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(
                Text.literal("General")
        );

        general.addEntry(entryBuilder.startBooleanToggle(Text.translatable("key.jpeg.enabled"), DctCompress.enabled).setSaveConsumer(value -> DctCompress.enabled = value).build());

        general.addEntry(entryBuilder.startIntSlider(Text.translatable("key.jpeg.quality"), DctCompress.quality, 1, 100).setDefaultValue(80).setSaveConsumer(value -> DctCompress.quality = value).build());

        general.addEntry(entryBuilder.startIntSlider(Text.translatable("key.jpeg.blocksize"), Integer.numberOfTrailingZeros(DctCompress.blockSize), 1, 6).setDefaultValue(3).setTextGetter(value -> Text.literal(String.valueOf(1 << value))).setSaveConsumer(value -> DctCompress.blockSize = 1 << value).build());

        return builder.build();
    }
}
