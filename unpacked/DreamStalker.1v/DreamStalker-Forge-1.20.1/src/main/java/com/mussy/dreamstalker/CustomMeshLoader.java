package com.mussy.dreamstalker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomMeshLoader {
    private static final List<float[]> VERTICES = new ArrayList<>();
    private static final List<float[]> UVS = new ArrayList<>();
    private static final List<float[]> NORMALS = new ArrayList<>();
    private static final List<int[][]> FACES = new ArrayList<>();
    private static boolean loaded = false;

    public static void loadMesh(ResourceLocation location) {
        if (loaded) return;
        loaded = true;

        Optional<Resource> resourceOpt = Minecraft.getInstance().getResourceManager().getResource(location);
        if (resourceOpt.isEmpty()) return;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resourceOpt.get().open(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("v ")) {
                    String[] p = line.split("\\s+");
                    VERTICES.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                } else if (line.startsWith("vt ")) {
                    String[] p = line.split("\\s+");
                    UVS.add(new float[]{Float.parseFloat(p[1]), 1.0F - Float.parseFloat(p[2])});
                } else if (line.startsWith("vn ")) {
                    String[] p = line.split("\\s+");
                    NORMALS.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                } else if (line.startsWith("f ")) {
                    String[] p = line.split("\\s+");
                    int[][] face = new int[p.length - 1][3];
                    for (int i = 1; i < p.length; i++) {
                        String[] idx = p[i].split("/");
                        face[i - 1][0] = Integer.parseInt(idx[0]) - 1;
                        face[i - 1][1] = (idx.length > 1 && !idx[1].isEmpty()) ? Integer.parseInt(idx[1]) - 1 : -1;
                        face[i - 1][2] = (idx.length > 2 && !idx[2].isEmpty()) ? Integer.parseInt(idx[2]) - 1 : -1;
                    }
                    // Triangulate quads/polygons automatically
                    for (int i = 1; i < face.length - 1; i++) {
                        FACES.add(new int[][]{face[0], face[i], face[i + 1]});
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load mesh: " + location, e);
        }
    }

    public static void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        if (!loaded) {
            loadMesh(new ResourceLocation("dreamstalker", "models/entity/dreamstalker.chmesh"));
        }

        Matrix4f poseMatrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        for (int[][] face : FACES) {
            for (int[] corner : face) {
                float[] v = VERTICES.get(corner[0]);
                float[] uv = (corner[1] >= 0 && corner[1] < UVS.size())
                        ? UVS.get(corner[1]) : new float[]{0f, 0f};
                float[] n = (corner[2] >= 0 && corner[2] < NORMALS.size())
                        ? NORMALS.get(corner[2]) : new float[]{0f, 1f, 0f};

                consumer.vertex(poseMatrix, v[0], v[1], v[2])
                        .color(255, 255, 255, 255)
                        .uv(uv[0], uv[1])
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(normalMatrix, n[0], n[1], n[2])
                        .endVertex();
            }
        }
    }
}

