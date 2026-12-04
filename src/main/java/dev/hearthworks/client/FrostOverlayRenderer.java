package dev.hearthworks.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.hearthworks.HearthConfig;
import dev.hearthworks.Hearthworks;
import dev.hearthworks.frost.FrostHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Client only. Draws a translucent icy shell around every Create machine that carries frost. The shell follows the
 * block's own collision shape, grows a little thicker as the frost rises and becomes more opaque.
 * <p>
 * It is drawn from the world render event instead of from a block entity renderer on purpose: Create registers its own
 * renderers (and Flywheel skips them entirely when it instances a machine), and a second renderer for the same block
 * entity type is not possible. Drawing from the event works the same whatever Create or Flywheel do.
 * <p>
 * The frost value itself is the one the server already syncs to the client for the Engineer's Goggles.
 */
@EventBusSubscriber(modid = Hearthworks.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class FrostOverlayRenderer {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Hearthworks.MOD_ID, "block/frost_overlay");

    /** Below this the machine looks clean (no ice layer is drawn). */
    private static final float MIN_FROST = 0.08F;
    /** Machines with at least this much frost are tracked, so the Frost Ward can show it melting them. */
    private static final float TRACK_FROST = 0.02F;
    private static final int RESCAN_TICKS = 10;

    /** Machines with frost near the player, refreshed a few times per second instead of every frame. */
    private static final List<BlockEntity> NEARBY = new ArrayList<>();
    private static int tickCounter;

    private FrostOverlayRenderer() {
    }

    /** Frosted machines near the player, as of the last rescan. Read-only; used by {@link FrostWardEffects}. */
    public static List<BlockEntity> frostedMachines() {
        return NEARBY;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null || !HearthConfig.FREEZE_OVERLAY.get()) {
            NEARBY.clear();
            return;
        }
        tickCounter++;
        if (tickCounter % RESCAN_TICKS != 0) {
            return;
        }

        NEARBY.clear();
        int range = HearthConfig.FREEZE_OVERLAY_RANGE.get();
        double rangeSq = (double) range * range;
        int chunkRange = (range >> 4) + 1;
        int playerChunkX = player.blockPosition().getX() >> 4;
        int playerChunkZ = player.blockPosition().getZ() >> 4;

        for (int dx = -chunkRange; dx <= chunkRange; dx++) {
            for (int dz = -chunkRange; dz <= chunkRange; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(playerChunkX + dx, playerChunkZ + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof FrostHolder holder
                            && holder.hearthworks$getFrost() > TRACK_FROST
                            && player.distanceToSqr(Vec3.atCenterOf(be.getBlockPos())) <= rangeSq) {
                        NEARBY.add(be);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || NEARBY.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }

        TextureAtlasSprite sprite = minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(TEXTURE);
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        RenderType renderType = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer consumer = buffers.getBuffer(renderType);

        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);

        for (BlockEntity be : NEARBY) {
            if (be.isRemoved() || !(be instanceof FrostHolder holder)) {
                continue;
            }
            float frost = holder.hearthworks$getFrost();
            if (frost <= MIN_FROST) {
                continue;
            }
            BlockPos pos = be.getBlockPos();
            BlockState state = be.getBlockState();
            VoxelShape shape = state.getShape(level, pos);
            if (shape.isEmpty()) {
                continue;
            }

            float grow = 0.004F + 0.022F * frost;
            int alpha = (int) (255.0F * Mth.clamp(0.10F + 0.75F * frost, 0.0F, 0.85F));
            int light = brightestLight(level, pos);
            PoseStack.Pose pose = poseStack.last();
            shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> box(consumer, pose, sprite, light, alpha,
                    (float) (pos.getX() + x1) - grow, (float) (pos.getY() + y1) - grow, (float) (pos.getZ() + z1) - grow,
                    (float) (pos.getX() + x2) + grow, (float) (pos.getY() + y2) + grow, (float) (pos.getZ() + z2) + grow));
        }

        poseStack.popPose();
        buffers.endBatch(renderType);
    }

    /** Opaque machine blocks have no light of their own inside, so take the brightest of the block and its neighbours. */
    private static int brightestLight(ClientLevel level, BlockPos pos) {
        int block = 0;
        int sky = 0;
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 7; i++) {
            probe.set(pos);
            switch (i) {
                case 1 -> probe.move(0, 1, 0);
                case 2 -> probe.move(0, -1, 0);
                case 3 -> probe.move(1, 0, 0);
                case 4 -> probe.move(-1, 0, 0);
                case 5 -> probe.move(0, 0, 1);
                case 6 -> probe.move(0, 0, -1);
                default -> {
                }
            }
            int packed = LevelRenderer.getLightColor(level, probe);
            block = Math.max(block, LightTexture.block(packed));
            sky = Math.max(sky, LightTexture.sky(packed));
        }
        return LightTexture.pack(block, sky);
    }

    /** Six double-sided faces. The entity render type has no culling, so the winding order does not matter. */
    private static void box(VertexConsumer vc, PoseStack.Pose pose, TextureAtlasSprite sprite, int light, int alpha,
            float x1, float y1, float z1, float x2, float y2, float z2) {
        float dx = Math.min(1.0F, x2 - x1);
        float dy = Math.min(1.0F, y2 - y1);
        float dz = Math.min(1.0F, z2 - z1);

        // down / up
        face(vc, pose, sprite, light, alpha, 0, -1, 0, dx, dz, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        face(vc, pose, sprite, light, alpha, 0, 1, 0, dx, dz, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        // north / south
        face(vc, pose, sprite, light, alpha, 0, 0, -1, dx, dy, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        face(vc, pose, sprite, light, alpha, 0, 0, 1, dx, dy, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        // west / east
        face(vc, pose, sprite, light, alpha, -1, 0, 0, dz, dy, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        face(vc, pose, sprite, light, alpha, 1, 0, 0, dz, dy, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    /**
     * One quad. The corners are given in order; {@code fw} and {@code fh} (0..1) pick how much of the texture the
     * face covers, so thin parts like shafts are not squashed into a whole tile.
     */
    private static void face(VertexConsumer vc, PoseStack.Pose pose, TextureAtlasSprite sprite, int light, int alpha,
            float nx, float ny, float nz, float fw, float fh,
            float ax, float ay, float az, float bx, float by, float bz,
            float cx, float cy, float cz, float dx, float dy, float dz) {
        float u0 = sprite.getU0();
        float v0 = sprite.getV0();
        float u1 = u0 + (sprite.getU1() - u0) * fw;
        float v1 = v0 + (sprite.getV1() - v0) * fh;
        vertex(vc, pose, light, alpha, nx, ny, nz, ax, ay, az, u0, v0);
        vertex(vc, pose, light, alpha, nx, ny, nz, bx, by, bz, u1, v0);
        vertex(vc, pose, light, alpha, nx, ny, nz, cx, cy, cz, u1, v1);
        vertex(vc, pose, light, alpha, nx, ny, nz, dx, dy, dz, u0, v1);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, int light, int alpha,
            float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        vc.addVertex(pose, x, y, z)
                .setColor(235, 245, 255, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
