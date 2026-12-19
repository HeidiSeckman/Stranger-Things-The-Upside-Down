package io.github.heidi.strangerthings.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class RiftEmberBlock extends Block {
    public RiftEmberBlock(Settings settings) {
        super(settings);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(2) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.02;
            double z = pos.getZ() + random.nextDouble();
            world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.04, 0.0);
            world.addParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.02, 0.0);
            world.addParticle(ParticleTypes.LARGE_SMOKE, x, y + 0.2, z, 0.0, 0.05, 0.0);
        }
    }
}
