package io.github.heidi.strangerthings.block;

import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;

public class ModBlocks {

    public static class RiftEmberBlock extends Block {
        public RiftEmberBlock(Settings settings) { super(settings); }
        @Override
        public void randomDisplayTick(net.minecraft.block.BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.util.math.random.Random random) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.8;
            double y = pos.getY() + 1.05;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.8;
            world.addParticle(net.minecraft.particle.ParticleTypes.FLAME, x, y, z, 0.0, 0.04, 0.0);
            world.addParticle(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, x, y + 0.2, z, 0.0, 0.06, 0.0);
            if (random.nextBoolean()) {
                world.addParticle(net.minecraft.particle.ParticleTypes.CRIMSON_SPORE, x, y + 0.4, z, 0.0, 0.03, 0.0);
            }
        }
    }

    public static final Block RIFT_EMBER_BLOCK = registerBlock("rift_ember_block",
        new RiftEmberBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.BRIGHT_RED)
            .strength(3.0f, 9.0f)
            .luminance(state -> 15)
            .sounds(BlockSoundGroup.NETHER_ORE)));

    public static final Block RIFT_CRUST_BLOCK = registerBlock("rift_crust_block",
        new RiftEmberBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.DARK_RED)
            .strength(4.0f, 12.0f)
            .luminance(state -> 15)
            .sounds(BlockSoundGroup.BASALT)));

    public static final Block BIOLUMINESCENT_SPORE_POD = registerBlock("bioluminescent_spore_pod",
        new RiftEmberBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.PALE_PURPLE)
            .strength(0.6f)
            .luminance(state -> 15)
            .sounds(BlockSoundGroup.SHROOMLIGHT)));

    public static final Block LAB_ALARM_LIGHT = registerBlock("lab_alarm_light",
        new RiftEmberBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.RED)
            .strength(1.5f)
            .luminance(state -> 15)
            .sounds(BlockSoundGroup.GLASS)));

    public static final Block CREEL_WARM_WINDOW = registerBlock("creel_warm_window",
        new RiftEmberBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .strength(0.8f)
            .luminance(state -> 15)
            .sounds(BlockSoundGroup.GLASS)));

    public static final ItemGroup UPSIDE_DOWN_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        StrangerThingsTheUpsideDown.id("upside_down_group"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(RIFT_EMBER_BLOCK))
            .displayName(Text.translatable("itemGroup.stranger-things-the-upside-down.upside_down_group"))
            .entries((context, entries) -> {
                entries.add(RIFT_EMBER_BLOCK);
                entries.add(RIFT_CRUST_BLOCK);
                entries.add(BIOLUMINESCENT_SPORE_POD);
                entries.add(LAB_ALARM_LIGHT);
                entries.add(CREEL_WARM_WINDOW);
            })
            .build()
    );

    private static Block registerBlock(String name, Block block) {
        Registry.register(Registries.ITEM, StrangerThingsTheUpsideDown.id(name),
            new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, StrangerThingsTheUpsideDown.id(name), block);
    }

    
    public static void addHellParticles(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.util.math.random.Random rand) {
        double x = pos.getX() + rand.nextDouble();
        double y = pos.getY() + 1.05;
        double z = pos.getZ() + rand.nextDouble();
        world.addParticle(net.minecraft.particle.ParticleTypes.FLAME, x, y, z, 0.0, 0.04, 0.0);
        world.addParticle(net.minecraft.particle.ParticleTypes.LAVA, x, y, z, 0.0, 0.06, 0.0);
        world.addParticle(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, x, y + 0.2, z, 0.0, 0.05, 0.0);
    }

    public static void register() {
        StrangerThingsTheUpsideDown.LOGGER.info("Registered Upside Down emissive blocks.");
    }
}
