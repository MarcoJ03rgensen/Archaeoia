package net.archaeoia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * Renders ExcavationBlock as a solid 3D sub-voxel terrain block with 3D visual embedded artifacts.
 *
 * Artifacts only render visually when scraped down to their randomized findDepth (2 to 12).
 */
public class ExcavationBlockEntityRenderer implements BlockEntityRenderer<ExcavationBlockEntity, ExcavationBlockEntityRenderer.ExcavationRenderState> {

    private static final SpriteId DIRT_SPRITE_ID = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.parse("minecraft:block/dirt"));
    private static final SpriteId BONE_SPRITE_ID = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.parse("minecraft:block/bone_block_top"));
    private static final SpriteId TERRACOTTA_SPRITE_ID = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.parse("minecraft:block/terracotta"));
    private static final SpriteId COPPER_SPRITE_ID = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.parse("minecraft:block/raw_copper_block"));
    private static final SpriteId FLINT_SPRITE_ID = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.parse("minecraft:block/deepslate"));

    private static final int GRID = 8;
    private static final float CELL = 1.0f / GRID; // 0.125f

    private final BlockEntityRendererProvider.Context context;

    public ExcavationBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.context = ctx;
    }

    public static class ExcavationRenderState extends BlockEntityRenderState {
        public final byte[] heightmap = new byte[64];
        public String embeddedFindId = "";
        public boolean hasEmbeddedFind = false;
        public int findDepth = 8;

        public ExcavationRenderState() {
            Arrays.fill(heightmap, (byte) 16);
        }
    }

    @Override
    public ExcavationRenderState createRenderState() {
        return new ExcavationRenderState();
    }

    @Override
    public void extractRenderState(ExcavationBlockEntity entity, ExcavationRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, cameraPos, crumblingOverlay);
        System.arraycopy(entity.getHeightmap(), 0, state.heightmap, 0, 64);
        state.embeddedFindId = entity.getEmbeddedFindId();
        state.hasEmbeddedFind = entity.hasEmbeddedFind();
        state.findDepth = entity.getFindDepth();
    }

    @Override
    public void submit(ExcavationRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        TextureAtlasSprite dirtSprite = context.sprites().get(DIRT_SPRITE_ID);
        var renderType = RenderTypes.solidMovingBlock();

        poseStack.pushPose();

        collector.submitCustomGeometry(poseStack, renderType, (pose, vc) -> {
            renderSubVoxelMesh(state.heightmap, pose, vc, dirtSprite, state.lightCoords);
        });

        // Render 3D embedded find only when scraped down to its randomized findDepth
        if (state.hasEmbeddedFind) {
            int minHCalc = 16;
            for (byte h : state.heightmap) {
                if ((h & 0xFF) < minHCalc) minHCalc = (h & 0xFF);
            }
            final int minH = minHCalc;
            if (minH <= state.findDepth) {
                collector.submitCustomGeometry(poseStack, renderType, (pose, vc) -> {
                    renderEmbeddedFind(state.embeddedFindId, pose, vc, minH, state.lightCoords);
                });
            }
        }

        poseStack.popPose();
    }

    private void renderSubVoxelMesh(byte[] hm, PoseStack.Pose pose, VertexConsumer vc, TextureAtlasSprite sprite, int light) {
        for (int gz = 0; gz < GRID; gz++) {
            for (int gx = 0; gx < GRID; gx++) {
                int idx = gz * GRID + gx;
                int h = hm[idx] & 0xFF;
                if (h <= 0) continue;

                float x0 = gx * CELL;
                float x1 = x0 + CELL;
                float z0 = gz * CELL;
                float z1 = z0 + CELL;
                float yTop = h / 16.0f;

                // Normalized sub-cell UV coordinates in range [0.0, 1.0]
                float u0 = (float) gx / GRID;
                float u1 = (float) (gx + 1) / GRID;
                float v0 = (float) gz / GRID;
                float v1 = (float) (gz + 1) / GRID;

                // 1. TOP FACE (Y = yTop, normal 0,1,0, 100% bright)
                doubleQuad(vc, pose,
                    x0, yTop, z0,  x1, yTop, z0,  x1, yTop, z1,  x0, yTop, z1,
                    0, 1, 0,
                    sprite.getU(u0), sprite.getV(v0),
                    sprite.getU(u1), sprite.getV(v0),
                    sprite.getU(u1), sprite.getV(v1),
                    sprite.getU(u0), sprite.getV(v1),
                    255, 255, 255, light);

                // 2. BOTTOM FACE (Y = 0, normal 0,-1,0, 50% bright)
                doubleQuad(vc, pose,
                    x0, 0, z1,  x1, 0, z1,  x1, 0, z0,  x0, 0, z0,
                    0, -1, 0,
                    sprite.getU(u0), sprite.getV(v1),
                    sprite.getU(u1), sprite.getV(v1),
                    sprite.getU(u1), sprite.getV(v0),
                    sprite.getU(u0), sprite.getV(v0),
                    127, 127, 127, light);

                // 3. NORTH WALL (Z = z0, facing -Z, 80% bright)
                int hn = (gz > 0) ? (hm[(gz - 1) * GRID + gx] & 0xFF) : 0;
                if (hn < h) {
                    float yBot = hn / 16.0f;
                    float vWallTop = 1.0f - (h / 16.0f);
                    float vWallBot = 1.0f - (hn / 16.0f);
                    doubleQuad(vc, pose,
                        x0, yTop, z0,  x0, yBot, z0,  x1, yBot, z0,  x1, yTop, z0,
                        0, 0, -1,
                        sprite.getU(u0), sprite.getV(vWallTop),
                        sprite.getU(u0), sprite.getV(vWallBot),
                        sprite.getU(u1), sprite.getV(vWallBot),
                        sprite.getU(u1), sprite.getV(vWallTop),
                        204, 204, 204, light);
                }

                // 4. SOUTH WALL (Z = z1, facing +Z, 80% bright)
                int hs = (gz < GRID - 1) ? (hm[(gz + 1) * GRID + gx] & 0xFF) : 0;
                if (hs < h) {
                    float yBot = hs / 16.0f;
                    float vWallTop = 1.0f - (h / 16.0f);
                    float vWallBot = 1.0f - (hs / 16.0f);
                    doubleQuad(vc, pose,
                        x1, yTop, z1,  x1, yBot, z1,  x0, yBot, z1,  x0, yTop, z1,
                        0, 0, 1,
                        sprite.getU(u1), sprite.getV(vWallTop),
                        sprite.getU(u1), sprite.getV(vWallBot),
                        sprite.getU(u0), sprite.getV(vWallBot),
                        sprite.getU(u0), sprite.getV(vWallTop),
                        204, 204, 204, light);
                }

                // 5. WEST WALL (X = x0, facing -X, 60% bright)
                int hw = (gx > 0) ? (hm[gz * GRID + (gx - 1)] & 0xFF) : 0;
                if (hw < h) {
                    float yBot = hw / 16.0f;
                    float vWallTop = 1.0f - (h / 16.0f);
                    float vWallBot = 1.0f - (hw / 16.0f);
                    doubleQuad(vc, pose,
                        x0, yTop, z1,  x0, yBot, z1,  x0, yBot, z0,  x0, yTop, z0,
                        -1, 0, 0,
                        sprite.getU(v1), sprite.getV(vWallTop),
                        sprite.getU(v1), sprite.getV(vWallBot),
                        sprite.getU(v0), sprite.getV(vWallBot),
                        sprite.getU(v0), sprite.getV(vWallTop),
                        153, 153, 153, light);
                }

                // 6. EAST WALL (X = x1, facing +X, 60% bright)
                int he = (gx < GRID - 1) ? (hm[gz * GRID + (gx + 1)] & 0xFF) : 0;
                if (he < h) {
                    float yBot = he / 16.0f;
                    float vWallTop = 1.0f - (h / 16.0f);
                    float vWallBot = 1.0f - (he / 16.0f);
                    doubleQuad(vc, pose,
                        x1, yTop, z0,  x1, yBot, z0,  x1, yBot, z1,  x1, yTop, z1,
                        1, 0, 0,
                        sprite.getU(v0), sprite.getV(vWallTop),
                        sprite.getU(v0), sprite.getV(vWallBot),
                        sprite.getU(v1), sprite.getV(vWallBot),
                        sprite.getU(v1), sprite.getV(vWallTop),
                        153, 153, 153, light);
                }
            }
        }
    }

    private void renderEmbeddedFind(String findId, PoseStack.Pose pose, VertexConsumer vc, int minH, int light) {
        float y = (minH / 16.0f) + 0.01f;

        if (findId.contains("bone") || findId.contains("skeleton")) {
            TextureAtlasSprite boneSprite = context.sprites().get(BONE_SPRITE_ID);
            renderSkeleton(pose, vc, boneSprite, y, light);
        } else if (findId.contains("pottery")) {
            TextureAtlasSprite terracottaSprite = context.sprites().get(TERRACOTTA_SPRITE_ID);
            renderPottery(pose, vc, terracottaSprite, y, light);
        } else if (findId.contains("bronze")) {
            TextureAtlasSprite copperSprite = context.sprites().get(COPPER_SPRITE_ID);
            renderBronze(pose, vc, copperSprite, y, light);
        } else {
            TextureAtlasSprite flintSprite = context.sprites().get(FLINT_SPRITE_ID);
            renderFlint(pose, vc, flintSprite, y, light);
        }
    }

    private void renderSkeleton(PoseStack.Pose pose, VertexConsumer vc, TextureAtlasSprite sprite, float y, int light) {
        int r = 255, g = 255, b = 250; // Authentic bone white
        // Spine 3D cuboid
        cuboid(vc, pose, 0.4375f, y, 0.125f, 0.5625f, y + 0.04f, 0.875f, r, g, b, sprite, light);
        // Skull 3D box
        cuboid(vc, pose, 0.3125f, y, 0.0625f, 0.6875f, y + 0.08f, 0.25f, r, g, b, sprite, light);
        // Ribs
        for (int i = 0; i < 4; i++) {
            float rz = 0.3125f + i * 0.125f;
            cuboid(vc, pose, 0.1875f, y, rz, 0.4375f, y + 0.03f, rz + 0.0625f, r, g, b, sprite, light);
            cuboid(vc, pose, 0.5625f, y, rz, 0.8125f, y + 0.03f, rz + 0.0625f, r, g, b, sprite, light);
        }
        // Pelvis
        cuboid(vc, pose, 0.25f, y, 0.75f, 0.75f, y + 0.05f, 0.875f, r, g, b, sprite, light);
    }

    private void renderPottery(PoseStack.Pose pose, VertexConsumer vc, TextureAtlasSprite sprite, float y, int light) {
        int r = 255, g = 255, b = 255; // Terracotta sprite texture
        // 3D pot sherd fragments
        cuboid(vc, pose, 0.2f, y, 0.15f, 0.45f, y + 0.05f, 0.4f, r, g, b, sprite, light);
        cuboid(vc, pose, 0.55f, y, 0.3f, 0.85f, y + 0.06f, 0.55f, r, g, b, sprite, light);
        cuboid(vc, pose, 0.3f, y, 0.6f, 0.65f, y + 0.05f, 0.85f, r, g, b, sprite, light);
    }

    private void renderBronze(PoseStack.Pose pose, VertexConsumer vc, TextureAtlasSprite sprite, float y, int light) {
        int r = 255, g = 230, b = 150; // Metallic copper/gold sprite texture
        // Pin shaft 3D
        cuboid(vc, pose, 0.4375f, y, 0.125f, 0.5625f, y + 0.04f, 0.8125f, r, g, b, sprite, light);
        // Pin head 3D
        cuboid(vc, pose, 0.375f, y, 0.0625f, 0.625f, y + 0.06f, 0.1875f, r, g, b, sprite, light);
    }

    private void renderFlint(PoseStack.Pose pose, VertexConsumer vc, TextureAtlasSprite sprite, float y, int light) {
        int r = 255, g = 255, b = 255; // Deepslate stone sprite texture
        cuboid(vc, pose, 0.25f, y, 0.25f, 0.75f, y + 0.05f, 0.75f, r, g, b, sprite, light);
    }

    // ================================================================
    // 3D Cuboid Helper with Normalized Sprite UVs
    // ================================================================

    private static void cuboid(VertexConsumer vc, PoseStack.Pose pose,
                               float x0, float y0, float z0,
                               float x1, float y1, float z1,
                               int r, int g, int b, TextureAtlasSprite sprite, int light) {
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        // Top face
        doubleQuad(vc, pose, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, 0, 1, 0,
            u0, v0, u1, v0, u1, v1, u0, v1, r, g, b, light);
        // North wall
        doubleQuad(vc, pose, x0, y1, z0, x0, y0, z0, x1, y0, z0, x1, y1, z0, 0, 0, -1,
            u0, v0, u0, v1, u1, v1, u1, v0, clamp(r - 20), clamp(g - 20), clamp(b - 20), light);
        // South wall
        doubleQuad(vc, pose, x1, y1, z1, x1, y0, z1, x0, y0, z1, x0, y1, z1, 0, 0, 1,
            u1, v0, u1, v1, u0, v1, u0, v0, clamp(r - 20), clamp(g - 20), clamp(b - 20), light);
        // West wall
        doubleQuad(vc, pose, x0, y1, z1, x0, y0, z1, x0, y0, z0, x0, y1, z0, -1, 0, 0,
            u1, v0, u1, v1, u0, v1, u0, v0, clamp(r - 30), clamp(g - 30), clamp(b - 30), light);
        // East wall
        doubleQuad(vc, pose, x1, y1, z0, x1, y0, z0, x1, y0, z1, x1, y1, z1, 1, 0, 0,
            u0, v0, u0, v1, u1, v1, u1, v0, clamp(r - 30), clamp(g - 30), clamp(b - 30), light);
    }

    // ================================================================
    // Double-sided Quad Helper (emits front face AND back face)
    // ================================================================

    private static void doubleQuad(VertexConsumer vc, PoseStack.Pose pose,
                                   float x0, float y0, float z0,
                                   float x1, float y1, float z1,
                                   float x2, float y2, float z2,
                                   float x3, float y3, float z3,
                                   float nx, float ny, float nz,
                                   float u0, float v0, float u1, float v1,
                                   float u2, float v2, float u3, float v3,
                                   int r, int g, int b, int light) {
        // Front face (v0 -> v1 -> v2 -> v3)
        vertex(vc, pose, x0, y0, z0, nx, ny, nz, u0, v0, r, g, b, light);
        vertex(vc, pose, x1, y1, z1, nx, ny, nz, u1, v1, r, g, b, light);
        vertex(vc, pose, x2, y2, z2, nx, ny, nz, u2, v2, r, g, b, light);
        vertex(vc, pose, x3, y3, z3, nx, ny, nz, u3, v3, r, g, b, light);

        // Back face (v3 -> v2 -> v1 -> v0)
        vertex(vc, pose, x3, y3, z3, -nx, -ny, -nz, u3, v3, r, g, b, light);
        vertex(vc, pose, x2, y2, z2, -nx, -ny, -nz, u2, v2, r, g, b, light);
        vertex(vc, pose, x1, y1, z1, -nx, -ny, -nz, u1, v1, r, g, b, light);
        vertex(vc, pose, x0, y0, z0, -nx, -ny, -nz, u0, v0, r, g, b, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose,
                               float x, float y, float z,
                               float nx, float ny, float nz,
                               float u, float v,
                               int r, int g, int b, int light) {
        vc.addVertex(pose, x, y, z)
          .setColor(r, g, b, 255)
          .setUv(u, v)
          .setOverlay(655360)  // NO_OVERLAY
          .setLight(light)
          .setNormal(pose, nx, ny, nz);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
