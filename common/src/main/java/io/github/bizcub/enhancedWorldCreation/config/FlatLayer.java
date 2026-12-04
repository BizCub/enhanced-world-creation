package io.github.bizcub.enhancedWorldCreation.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.ItemSelector;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FlatLayer {
    @ItemSelector(blocksOnly = true)
    public String block = "minecraft:dirt";

    public int height = 1;

    static final class LegacyReader implements JsonDeserializer<List<FlatLayer>> {
        @Override
        public List<FlatLayer> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
            if (!json.isJsonArray()) {
                throw new JsonParseException("flatLayers must be an array");
            }

            List<FlatLayer> layers = new ArrayList<>();
            for (JsonElement entry : json.getAsJsonArray()) {
                try {
                    FlatLayer layer = entry.isJsonObject()
                            ? context.deserialize(entry, FlatLayer.class)
                            : readLegacy(entry);
                    Identifier block = layer.block == null || layer.block.isEmpty() || layer.block.endsWith(":")
                            ? null : Identifier.tryParse(layer.block);
                    if (block == null || layer.height < 0) {
                        throw new IllegalArgumentException("Invalid block ID or layer height");
                    }
                    layer.block = block.toString();
                    layers.add(layer);
                } catch (IllegalArgumentException | JsonParseException e) {
                    throw new JsonParseException("Invalid flatLayers entry " + (layers.size() + 1)
                            + ": " + entry, e);
                }
            }
            return layers;
        }

        private static FlatLayer readLegacy(JsonElement entry) {
            if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                throw new JsonParseException("Expected a block ID or height*block ID");
            }

            String value = entry.getAsString();
            int delimiter = value.indexOf('*');
            FlatLayer layer = new FlatLayer();
            if (delimiter >= 0) {
                layer.height = Integer.parseInt(value.substring(0, delimiter));
            }
            layer.block = value.substring(delimiter + 1);
            return layer;
        }
    }
}
