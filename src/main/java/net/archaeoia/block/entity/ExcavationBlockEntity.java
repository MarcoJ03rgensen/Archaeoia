package net.archaeoia.block.entity;

import net.archaeoia.registry.ModBlockEntities;
import net.archaeoia.site.SiteType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Random;

public class ExcavationBlockEntity extends BlockEntity {

    private static final Random RANDOM = new Random();

    // 8x8 sub-column heightmap (each column has height 0 to 16)
    private final byte[] heightmap = new byte[64];

    private int layerDepth = 0;
    private SiteType siteType = SiteType.BURIED_RUINS;
    private String featureId = "";
    private String embeddedFindId = "";
    private boolean fragile = false;
    private boolean fragmented = false;
    private int findDepth = 8; // Random sub-voxel depth (2 to 12) where find is buried
    private int brushProgress = 0; // 0 to 3 progressive brushing steps to fully reveal find

    public ExcavationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXCAVATION_BLOCK_ENTITY, pos, state);
        Arrays.fill(heightmap, (byte) 16);
    }

    public byte[] getHeightmap() {
        return heightmap;
    }

    public byte getHeight(int subX, int subZ) {
        if (subX < 0 || subX >= 8 || subZ < 0 || subZ >= 8) return 16;
        return heightmap[subZ * 8 + subX];
    }

    public boolean scrapeSubVoxel(double relativeX, double relativeY, double relativeZ, Direction side, int amount) {
        double rx = Math.max(0.0, Math.min(0.999, relativeX));
        double ry = Math.max(0.0, Math.min(0.999, relativeY));
        double rz = Math.max(0.0, Math.min(0.999, relativeZ));

        int centerSubX = (int) (rx * 8.0);
        int centerSubZ = (int) (rz * 8.0);

        boolean anyScraped = false;
        // Scrape a 2x2 sub-column area around targeted hit point for visible trowel carving
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                int sx = centerSubX + dx;
                int sz = centerSubZ + dz;
                if (sx >= 0 && sx < 8 && sz >= 0 && sz < 8) {
                    int idx = sz * 8 + sx;
                    if (heightmap[idx] > 0) {
                        heightmap[idx] = (byte) Math.max(0, heightmap[idx] - Math.max(1, amount));
                        anyScraped = true;
                    }
                }
            }
        }

        if (anyScraped) {
            setChanged();
            if (level != null && !level.isClientSide()) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

        for (byte h : heightmap) {
            if (h > 0) return false;
        }
        return true;
    }

    public int getLayerDepth() {
        return layerDepth;
    }

    public void setLayerDepth(int depth) {
        this.layerDepth = depth;
    }

    public SiteType getSiteType() {
        return siteType;
    }

    public void setSiteType(SiteType siteType) {
        this.siteType = siteType;
    }

    public String getFeatureId() {
        return featureId;
    }

    public void setFeatureId(String featureId) {
        this.featureId = featureId;
    }

    public String getEmbeddedFindId() {
        return embeddedFindId;
    }

    public boolean hasEmbeddedFind() {
        return embeddedFindId != null && !embeddedFindId.isEmpty();
    }

    public void setEmbeddedFind(String findId, boolean fragile) {
        this.embeddedFindId = findId;
        this.fragile = fragile;
        this.findDepth = 2 + RANDOM.nextInt(10); // Random depth between 2 and 12 inside block
        this.brushProgress = 0;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public int getFindDepth() {
        return findDepth;
    }

    public int getBrushProgress() {
        return brushProgress;
    }

    public void incrementBrushProgress() {
        this.brushProgress++;
        // Brushing lowers surrounding heightmap around find to expose it visually
        int targetH = Math.max(0, findDepth - brushProgress);
        for (int i = 0; i < 64; i++) {
            if ((heightmap[i] & 0xFF) > targetH) {
                heightmap[i] = (byte) targetH;
            }
        }
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isFragile() {
        return fragile;
    }

    public boolean isFragmented() {
        return fragmented;
    }

    public void setFragmented(boolean fragmented) {
        this.fragmented = fragmented;
    }

    public int getMinHeight() {
        int minH = 16;
        for (byte h : heightmap) {
            if ((h & 0xFF) < minH) minH = (h & 0xFF);
        }
        return minH;
    }

    public boolean isFindExposed() {
        return hasEmbeddedFind() && getMinHeight() <= findDepth;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.layerDepth = input.getIntOr("LayerDepth", 0);
        String siteTypeStr = input.getStringOr("SiteType", "BURIED_RUINS");
        try {
            this.siteType = SiteType.valueOf(siteTypeStr);
        } catch (Exception ignored) {}
        this.featureId = input.getStringOr("FeatureId", "");
        this.embeddedFindId = input.getStringOr("EmbeddedFindId", "");
        this.fragile = input.getBooleanOr("Fragile", false);
        this.fragmented = input.getBooleanOr("Fragmented", false);
        this.findDepth = input.getIntOr("FindDepth", 8);
        this.brushProgress = input.getIntOr("BrushProgress", 0);

        int[] heightsInt = input.getIntArray("Heightmap").orElse(null);
        if (heightsInt != null && heightsInt.length == 64) {
            for (int i = 0; i < 64; i++) {
                this.heightmap[i] = (byte) heightsInt[i];
            }
        } else {
            Arrays.fill(heightmap, (byte) 16);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("LayerDepth", layerDepth);
        output.putString("SiteType", siteType.name());
        output.putString("FeatureId", featureId);
        output.putString("EmbeddedFindId", embeddedFindId);
        output.putBoolean("Fragile", fragile);
        output.putBoolean("Fragmented", fragmented);
        output.putInt("FindDepth", findDepth);
        output.putInt("BrushProgress", brushProgress);

        int[] heightsInt = new int[64];
        for (int i = 0; i < 64; i++) {
            heightsInt[i] = heightmap[i];
        }
        output.putIntArray("Heightmap", heightsInt);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
