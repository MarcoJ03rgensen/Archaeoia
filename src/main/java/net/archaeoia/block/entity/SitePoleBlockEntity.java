package net.archaeoia.block.entity;

import net.archaeoia.registry.ModBlockEntities;
import net.archaeoia.registry.ModBlocks;
import net.archaeoia.site.SiteGenerator;
import net.archaeoia.site.SiteType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class SitePoleBlockEntity extends BlockEntity {

    private boolean activeSite = false;

    public SitePoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SITE_POLE_BLOCK_ENTITY, pos, state);
    }

    public boolean isActiveSite() {
        return activeSite;
    }

    public void setActiveSite(boolean activeSite) {
        this.activeSite = activeSite;
        setChanged();
    }

    public void registerPolePlacement(Level world, BlockPos currentPos) {
        if (world.isClientSide()) return;

        List<BlockPos> found = new ArrayList<>();
        int searchRadius = 16;

        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
                BlockPos checkPos = currentPos.offset(x, 0, z);
                if (world.getBlockState(checkPos).is(ModBlocks.SITE_POLE)) {
                    found.add(checkPos);
                }
            }
        }

        if (found.size() >= 4) {
            triggerBoundedScan(world, found);
        }
    }

    private void triggerBoundedScan(Level world, List<BlockPos> poles) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        int startY = poles.get(0).getY();

        for (BlockPos pole : poles) {
            minX = Math.min(minX, pole.getX());
            maxX = Math.max(maxX, pole.getX());
            minZ = Math.min(minZ, pole.getZ());
            maxZ = Math.max(maxZ, pole.getZ());
        }

        SiteType assignedSiteType = SiteGenerator.getRandomSiteType();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int depth = 0;
                for (int y = startY; y >= world.getMinY(); y--) {
                    BlockPos targetPos = new BlockPos(x, y, z);
                    BlockState targetState = world.getBlockState(targetPos);

                    if (targetState.is(Blocks.STONE) || targetState.is(Blocks.DEEPSLATE) || targetState.is(Blocks.BEDROCK)) {
                        break;
                    }

                    if (!targetState.isAir() && !targetState.is(ModBlocks.SITE_POLE)) {
                        world.setBlock(targetPos, ModBlocks.EXCAVATION_BLOCK.defaultBlockState(), 3);
                        BlockEntity be = world.getBlockEntity(targetPos);
                        if (be instanceof ExcavationBlockEntity excavationBE) {
                            SiteGenerator.populateExcavationBlock(world, targetPos, excavationBE, assignedSiteType, depth);
                        }
                        depth++;
                    }
                }
            }
        }

        this.activeSite = true;
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.activeSite = input.getBooleanOr("ActiveSite", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("ActiveSite", activeSite);
    }
}
