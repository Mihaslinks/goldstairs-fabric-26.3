package dev.mihaslinks.goldstairs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

public class GoldStairsBlock extends Block {
    public GoldStairsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel serverLevel) {
            Direction facing = placer.getDirection();
            if (!facing.getAxis().isHorizontal()) {
                facing = Direction.NORTH;
            }
            StairBuilder.start(serverLevel, pos.immutable(), facing);
        }
    }
}
