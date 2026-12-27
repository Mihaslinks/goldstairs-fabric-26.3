package dev.mihaslinks.goldstairs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

final class StairBuilder {
    private static final Map<MinecraftServer, List<Task>> TASKS = new HashMap<>();

    private StairBuilder() {}

    static void start(ServerLevel level, BlockPos origin, Direction facing) {
        Direction right = facing.getClockWise();
        Set<BlockPos> clearance = new HashSet<>();

        // Three clear approach rows, followed by the three stair rows.
        for (int distance = 1; distance <= 6; distance++) {
            int rise = Math.max(0, distance - 4);
            for (int side = -1; side <= 1; side++) {
                BlockPos foot = offset(origin, facing, right, distance, side, rise);
                clearance.add(foot);
                clearance.add(foot.above());
                clearance.add(foot.above(2));
            }
        }

        // Validate every required position before changing any blocks.
        for (BlockPos pos : clearance) {
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
                return;
            }
        }

        // Load affected chunks on demand. They are not force-loaded or kept loaded.
        for (BlockPos pos : clearance) {
            level.getChunkAt(pos);
        }

        // Remove block entities first so inventories and their contents cannot spill.
        for (BlockPos pos : clearance) {
            level.removeBlockEntity(pos);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }

        // Remove the placed trigger block itself.
        level.removeBlockEntity(origin);
        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 3);

        TASKS.computeIfAbsent(level.getServer(), ignored -> new ArrayList<>())
                .add(new Task(level, origin, facing, right));
    }

    private static BlockPos offset(BlockPos origin, Direction forward, Direction right,
                                   int distance, int side, int rise) {
        return origin.relative(forward, distance).relative(right, side).above(rise);
    }

    static void tick(MinecraftServer server) {
        List<Task> tasks = TASKS.get(server);
        if (tasks == null || tasks.isEmpty()) return;

        Iterator<Task> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            Task task = iterator.next();
            if (task.step >= 9) {
                iterator.remove();
                continue;
            }

            int row = task.step / 3;
            int column = task.step % 3;
            BlockPos pos = offset(task.origin, task.facing, task.right,
                    4 + row, column - 1, row);

            BlockState stair = Blocks.BIRCH_STAIRS.defaultBlockState()
                    .setValue(StairsBlock.FACING, task.facing)
                    .setValue(StairsBlock.HALF, Half.BOTTOM);

            task.level.setBlock(pos, stair, 3);
            task.level.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5,
                    8, 0.22, 0.22, 0.22, 0.015);

            task.step++;
            if (task.step >= 9) iterator.remove();
        }

        if (tasks.isEmpty()) TASKS.remove(server);
    }

    private static final class Task {
        final ServerLevel level;
        final BlockPos origin;
        final Direction facing;
        final Direction right;
        int step;

        Task(ServerLevel level, BlockPos origin, Direction facing, Direction right) {
            this.level = level;
            this.origin = origin;
            this.facing = facing;
            this.right = right;
        }
    }
}
