package com.dontbreathe.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class BlockbenchModelLoader {
    public record LoadedModel(LayerDefinition layer, Set<String> bones) {
    }

    private BlockbenchModelLoader() {
    }

    public static LoadedModel load(String modelName) {
        String path = "/assets/dontbreathe/models/entity/" + modelName + ".json";
        try (InputStream stream = BlockbenchModelLoader.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing Blockbench model: " + path);
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            int textureWidth = root.has("texturewidth") ? root.get("texturewidth").getAsInt() : 64;
            int textureHeight = root.has("textureheight") ? root.get("textureheight").getAsInt() : 64;

            MeshDefinition mesh = new MeshDefinition();
            PartDefinition rootPart = mesh.getRoot();
            Set<String> bones = new HashSet<>();

            JsonObject geometry = root.getAsJsonObject("geometry");
            JsonArray boneArray = findBones(geometry);
            for (JsonElement element : boneArray) {
                addBone(rootPart, element.getAsJsonObject(), bones);
            }

            return new LoadedModel(LayerDefinition.create(mesh, textureWidth, textureHeight), bones);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load Blockbench model: " + modelName, e);
        }
    }

    private static JsonArray findBones(JsonObject geometry) {
        if (geometry.has("bones")) {
            return geometry.getAsJsonArray("bones");
        }
        for (Map.Entry<String, JsonElement> entry : geometry.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                JsonObject candidate = entry.getValue().getAsJsonObject();
                if (candidate.has("bones")) {
                    return candidate.getAsJsonArray("bones");
                }
            }
        }
        throw new IllegalArgumentException("Blockbench geometry has no bones");
    }

    private static void addBone(PartDefinition root, JsonObject bone, Set<String> bones) {
        String name = bone.get("name").getAsString();
        float[] pivot = array3(bone, "pivot", new float[]{0, 0, 0});
        float[] rotation = array3(bone, "rotation", new float[]{0, 0, 0});

        CubeListBuilder builder = CubeListBuilder.create();
        if (bone.has("cubes")) {
            for (JsonElement element : bone.getAsJsonArray("cubes")) {
                JsonObject cube = element.getAsJsonObject();
                float[] origin = array3(cube, "origin", new float[]{0, 0, 0});
                float[] size = array3(cube, "size", new float[]{1, 1, 1});
                float[] uv = array2(cube, "uv", new float[]{0, 0});
                boolean mirror = cube.has("mirror") && cube.get("mirror").getAsBoolean();

                builder.texOffs((int) uv[0], (int) uv[1]);
                builder.mirror(mirror);
                builder.addBox(
                        origin[0] - pivot[0],
                        origin[1] - pivot[1],
                        origin[2] - pivot[2],
                        size[0], size[1], size[2]);
            }
        }

        float degToRad = (float) (Math.PI / 180.0);
        root.addOrReplaceChild(name, builder, PartPose.offsetAndRotation(
                pivot[0], pivot[1], pivot[2],
                rotation[0] * degToRad, rotation[1] * degToRad, rotation[2] * degToRad));
        bones.add(name);

        if (bone.has("children")) {
            for (JsonElement child : bone.getAsJsonArray("children")) {
                addBone(root, child.getAsJsonObject(), bones);
            }
        }
    }

    private static float[] array3(JsonObject object, String key, float[] fallback) {
        if (!object.has(key) || !object.get(key).isJsonArray()) {
            return fallback;
        }
        JsonArray array = object.getAsJsonArray(key);
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
    }

    private static float[] array2(JsonObject object, String key, float[] fallback) {
        if (!object.has(key) || !object.get(key).isJsonArray()) {
            return fallback;
        }
        JsonArray array = object.getAsJsonArray(key);
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat()};
    }
}
