package net.archaeoia.block;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ExcavationBlock extends Block implements EntityBlock {

    public ExcavationBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExcavationBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // INVISIBLE: the default block model is NOT rendered.
        // All rendering is done by ExcavationBlockEntityRenderer which draws
        // the 8x8 sub-voxel heightmap as real 3D geometry via submitCustomGeometry.
        return RenderShape.INVISIBLE;
    }
}
