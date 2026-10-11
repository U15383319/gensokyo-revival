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
package net.katsstuff.journeytogensokyo.gametest;

import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.touhou.DanmakuCoreData;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.crafting.DanmakuCraftingMenu;
import net.katsstuff.journeytogensokyo.crafting.JTGRecipes;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The danmaku crafting table and its recipes. */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JTGCraftingGameTests {

    private static final String FLOOR = "floor9x9";

    private JTGCraftingGameTests() {
    }

    @GameTest(template = FLOOR)
    public static void danmakuRecipesLoad(GameTestHelper helper) {
        int count = helper.getLevel().getRecipeManager().getAllRecipesFor(JTGRecipes.DANMAKU.get()).size();
        helper.assertTrue(count == 54, "Loaded " + count + " of 54 danmaku recipes");
        helper.succeed();
    }

    private static DanmakuCraftingMenu openTable(GameTestHelper helper, ServerPlayer player, int score) {
        BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
        helper.getLevel().setBlockAndUpdate(pos, JTGBlocks.DANMAKU_CRAFTING_TABLE.get().defaultBlockState());
        TouhouHelper.getDanmakuCoreData(player).orElseThrow().setScore(score);
        return new DanmakuCraftingMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), pos));
    }

    private static ItemStack danmaku() {
        return ItemDanmaku.createStack(KekkaiDanmakuVariants.DEFAULT.get());
    }

    @GameTest(template = FLOOR)
    public static void tableCraftsAndCharges(GameTestHelper helper) {
        ServerPlayer player = JTGEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 2.5));
        DanmakuCraftingMenu menu = openTable(helper, player, 5000);
        ItemStack before = danmaku();
        menu.getSlot(DanmakuCraftingMenu.DANMAKU).set(before.copy());
        menu.getSlot(DanmakuCraftingMenu.COPY).set(new ItemStack(JTGItems.BULLET_CORE.get(), 3));
        menu.getSlot(DanmakuCraftingMenu.AMOUNT).set(new ItemStack(JTGItems.BULLET_CORE.get(), 2));
        menu.getSlot(DanmakuCraftingMenu.MATERIAL).set(new ItemStack(Items.GOLD_INGOT));
        menu.getSlot(DanmakuCraftingMenu.GRID + 4).set(new ItemStack(JTGItems.BULLET_CORE.get()));

        Slot resultSlot = menu.getSlot(DanmakuCraftingMenu.RESULT);
        ItemStack result = resultSlot.getItem();
        helper.assertTrue(result.getCount() == 4, "Made " + result.getCount() + " danmaku, not 1 + 3");
        helper.assertTrue(ItemDanmaku.getAmount(result) == 3, "Amount " + ItemDanmaku.getAmount(result));
        helper.assertTrue(ItemDanmaku.getPattern(result) == ItemDanmaku.Pattern.LINE, "Not a line");
        ShotData shot = ShotData.fromItemStack(result);
        float wanted = ShotData.fromItemStack(before).damage() + 0.6F;
        helper.assertTrue(Math.abs(shot.damage() - Math.min(6F, wanted)) < 0.011F, "Damage " + shot.damage());
        helper.assertTrue(shot.mainColor() == LibColor.COLOR_SATURATED_ORANGE, "Not orange");
        helper.assertTrue(ItemDanmaku.isCustom(result), "Not custom");

        ItemStack taken = resultSlot.remove(64);
        resultSlot.onTake(player, taken);
        int score = TouhouHelper.getDanmakuCoreData(player).map(DanmakuCoreData::getScore).orElse(-1);
        helper.assertTrue(score == 5000 - 1000 - 10, "Score " + score + " after a 1010 recipe");
        for (int slot = DanmakuCraftingMenu.DANMAKU; slot < DanmakuCraftingMenu.GRID + 9; slot++) {
            helper.assertTrue(menu.getSlot(slot).getItem().isEmpty(), "Slot " + slot + " wasn't used up");
        }
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void tableNeedsTheScore(GameTestHelper helper) {
        ServerPlayer player = JTGEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 2.5));
        DanmakuCraftingMenu menu = openTable(helper, player, 2999);
        menu.getSlot(DanmakuCraftingMenu.DANMAKU).set(danmaku());
        menu.getSlot(DanmakuCraftingMenu.MATERIAL).set(new ItemStack(Items.DIAMOND));
        helper.assertTrue(menu.getSlot(DanmakuCraftingMenu.RESULT).getItem().isEmpty(),
                "A 3000 score diamond was crafted with 2999");
        TouhouHelper.getDanmakuCoreData(player).orElseThrow().setScore(3000);
        menu.slotsChanged(player.getInventory());
        helper.assertFalse(menu.getSlot(DanmakuCraftingMenu.RESULT).getItem().isEmpty(),
                "Nothing crafted with enough score");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void sphereNeedsFourDanmaku(GameTestHelper helper) {
        ServerPlayer player = JTGEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 2.5));
        DanmakuCraftingMenu menu = openTable(helper, player, 10000);
        menu.getSlot(DanmakuCraftingMenu.DANMAKU).set(danmaku());
        for (int i = 0; i < 9; i++) {
            menu.getSlot(DanmakuCraftingMenu.GRID + i).set(new ItemStack(JTGItems.BULLET_CORE.get()));
        }
        helper.assertTrue(menu.crafting().orElseThrow().pattern().isEmpty(), "A sphere of one danmaku");
        menu.getSlot(DanmakuCraftingMenu.AMOUNT).set(new ItemStack(JTGItems.BULLET_CORE.get(), 3));
        helper.assertTrue(menu.crafting().orElseThrow().pattern().orElse(null) == ItemDanmaku.Pattern.SPHERE,
                "No sphere of four danmaku");
        helper.assertTrue(menu.crafting().orElseThrow().requiredScore() == 2000, "A sphere doesn't cost 2000");
        helper.succeed();
    }
}
