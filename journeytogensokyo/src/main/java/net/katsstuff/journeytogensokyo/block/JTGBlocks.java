/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.block;

import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The ores need an iron pickaxe, and the ender dragon can't break them (tag {@code minecraft:dragon_immune}). The
 * Makai and Celestial ores glow a little. The table breaks at once, as it did in 1.12.2.
 */
public final class JTGBlocks {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LibMod.MOD_ID);

    public static final RegistryObject<Block> DANMAKU_CRAFTING_TABLE = BLOCKS.register("danmaku_crafting_table",
            () -> new BlockDanmakuCrafting(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
    public static final RegistryObject<Block> GENSOKYO_ORE = BLOCKS.register("ore_gensokyo",
            () -> new Block(ore(MapColor.STONE)));
    public static final RegistryObject<Block> MAKAI_ORE = BLOCKS.register("ore_makai",
            () -> new Block(ore(MapColor.NETHER).lightLevel(state -> 5)));
    public static final RegistryObject<Block> CELESTIAL_ORE = BLOCKS.register("ore_celestial",
            () -> new Block(ore(MapColor.SAND).lightLevel(state -> 5)));

    private JTGBlocks() {
    }

    private static BlockBehaviour.Properties ore(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(2.5F);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
