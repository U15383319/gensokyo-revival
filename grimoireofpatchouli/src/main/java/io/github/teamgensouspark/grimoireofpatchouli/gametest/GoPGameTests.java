// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.gametest;

import com.mojang.authlib.GameProfile;
import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPBlocks;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPItems;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSpellcards;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSubEntities;
import io.github.teamgensouspark.grimoireofpatchouli.util.ModCompat;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.subentity.BuiltinSubEntities;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Run with {@code gradlew :grimoireofpatchouli:runGameTestServer}. The floor of the structure is at relative y = 1.
 */
@GameTestHolder(Patchouli.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GoPGameTests {
    private static final String FLOOR = "floor9x9";

    private GoPGameTests() {
    }

    private static ServerPlayer mockPlayer(GameTestHelper helper, Vec3 relativePos) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level,
                new GameProfile(UUID.randomUUID(), "gop-test-player"));
        player.connection = new ServerGamePacketListenerImpl(level.getServer(),
                new Connection(PacketFlow.SERVERBOUND), player);
        Vec3 pos = helper.absoluteVec(relativePos);
        player.moveTo(pos.x, pos.y, pos.z);
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static List<Danmaku> danmakuOf(GameTestHelper helper, Object user) {
        return DanmakuManager.get(helper.getLevel()).all().stream().filter(d -> d.user() == user).toList();
    }

    /** Every spellcard, declared by a zombie at a pig, fires danmaku and ends on time. */
    @GameTestGenerator
    public static Collection<TestFunction> spellcardsFire() {
        List<TestFunction> tests = new ArrayList<>();
        for (RegistryObject<Spellcard> entry : List.of(GoPSpellcards.ID_RELEASE, GoPSpellcards.DREAM_SEAL,
                GoPSpellcards.MILKY_WAY, GoPSpellcards.MASTER_SPARK, GoPSpellcards.WAVE_PARTICLE,
                GoPSpellcards.WONDER_GODWIND, GoPSpellcards.EARTH_LIGHT)) {
            String name = entry.getId().getPath();
            tests.add(new TestFunction("spellcard_" + name, "spellcardfires." + name.toLowerCase(Locale.ROOT),
                    Patchouli.MOD_ID + ":" + FLOOR, 500, 0, true, helper -> spellcardFires(helper, entry.get())));
        }
        return tests;
    }

    private static void spellcardFires(GameTestHelper helper, Spellcard spellcard) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setInvulnerable(true);
        target.setInvulnerable(true);
        EntitySpellcard card = TouhouHelper.declareSpellcard(user, target, spellcard, false, false)
                .orElseThrow(() -> new IllegalStateException("Spellcard was not declared"));

        List<Danmaku> seen = new ArrayList<>();
        helper.onEachTick(() -> seen.addAll(danmakuOf(helper, user)));
        helper.runAfterDelay(spellcard.endTime() + 5, () -> {
            helper.assertFalse(seen.isEmpty(), spellcard + " never fired");
            helper.assertTrue(card.isRemoved(), spellcard + " did not end");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR, batch = "dream_seal")
    public static void dreamSealChasesTheTarget(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setInvulnerable(true);
        target.setInvulnerable(true);
        TouhouHelper.declareSpellcard(user, target, GoPSpellcards.DREAM_SEAL.get(), false, false);

        helper.succeedWhen(() -> {
            List<Danmaku> orbs = danmakuOf(helper, user);
            helper.assertFalse(orbs.isEmpty(), "No orbs yet");
            for (Danmaku orb : orbs) {
                helper.assertTrue(orb.shot().subEntity() == GoPSubEntities.DREAM_SEAL.get(), "Wrong sub entity");
                helper.assertTrue(BuiltinSubEntities.Homing.findTarget(orb) == target, "Orb doesn't chase the pig");
            }
        });
    }

    @GameTest(template = FLOOR, batch = "master_spark")
    public static void masterSparkGrows(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        user.setInvulnerable(true);
        TouhouHelper.declareSpellcard(user, null, GoPSpellcards.MASTER_SPARK.get(), false, false);

        helper.runAfterDelay(20, () -> {
            List<Danmaku> lasers = danmakuOf(helper, user);
            helper.assertTrue(lasers.size() == 1, "Expected one laser, found " + lasers.size());
            Danmaku laser = lasers.get(0);
            helper.assertTrue(laser.shot().sizeZ() > 30, "Laser is only " + laser.shot().sizeZ() + " long");
            helper.assertTrue(laser.encompassingAABB().getXsize() > 30, "Bounding box did not grow");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR, batch = "stage")
    public static void spellcardStageDeclaresAtThePlayer(GameTestHelper helper) {
        BlockPos stagePos = new BlockPos(4, 2, 1);
        helper.setBlock(stagePos, GoPBlocks.SPELLCARD_STAGE.get());
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 6.5));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemSpellcard.createStack(GoPSpellcards.ID_RELEASE.get()));

        BlockPos absolute = helper.absolutePos(stagePos);
        helper.getLevel().getBlockState(absolute).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));

        helper.assertTrue(player.getMainHandItem().isEmpty(), "Spellcard was not used up");
        AABB area = new AABB(absolute).inflate(3);
        List<ArmorStand> casters = helper.getLevel().getEntitiesOfClass(ArmorStand.class, area);
        helper.assertTrue(casters.size() == 1, "Found " + casters.size() + " casters");
        List<EntitySpellcard> cards = helper.getLevel().getEntitiesOfClass(EntitySpellcard.class, area.inflate(3));
        helper.assertTrue(cards.size() == 1, "Found " + cards.size() + " spellcards");
        helper.assertTrue(cards.get(0).getUser() == casters.get(0), "Spellcard not cast by the stage");
        helper.assertTrue(cards.get(0).getSpellcardEntity().getTarget().orElse(null) == player,
                "Spellcard not aimed at the player");
        helper.succeed();
    }

    /**
     * "Pearl Cast into the Dark" only exists with GoA, and then throws three of its yin-yang orbs. GoA's classes are
     * not used here, the orbs are found by their id.
     */
    @GameTest(template = FLOOR, batch = "goa", timeoutTicks = 200)
    public static void pearlDarkCastThrowsOrbs(GameTestHelper helper) {
        ResourceLocation id = Patchouli.id("pearl_dark_cast");
        Spellcard spellcard = KekkaiRegistries.SPELLCARDS.get().getValue(id);
        if (!ModCompat.GOA.isLoaded()) {
            helper.assertTrue(spellcard == null, "Registered without GoA");
            helper.succeed();
            return;
        }
        helper.assertTrue(spellcard != null, "Not registered with GoA");
        EntityType<?> orbType = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.tryBuild("grimoireofalice", "orb"));
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setInvulnerable(true);
        target.setInvulnerable(true);
        TouhouHelper.declareSpellcard(user, target, spellcard, false, false);

        Set<UUID> orbs = new HashSet<>();
        helper.onEachTick(() -> helper.getLevel().getEntities(orbType, user.getBoundingBox().inflate(64), e -> true)
                .forEach(orb -> orbs.add(orb.getUUID())));
        helper.runAfterDelay(spellcard.endTime() + 5, () -> {
            helper.assertTrue(orbs.size() == 3, "Threw " + orbs.size() + " orbs");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void blackSakuraAnvilRecipe(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
        // With GoA, the recipe uses its two Youmu swords instead
        Item left = ModCompat.GOA.item("hakurouken").orElse(Items.DIAMOND_SWORD);
        Item right = ModCompat.GOA.item("roukanken").orElse(Items.NETHER_STAR);
        AnvilUpdateEvent event = new AnvilUpdateEvent(new ItemStack(left), new ItemStack(right), "", 0, player);
        MinecraftForge.EVENT_BUS.post(event);
        helper.assertTrue(event.getOutput().is(GoPItems.BLACK_SAKURA.get()), "Output is " + event.getOutput());
        helper.assertTrue(event.getCost() == 30, "Cost is " + event.getCost());
        helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SMITE, event.getOutput()) == 10,
                "Missing Smite X");

        AnvilUpdateEvent reversed = new AnvilUpdateEvent(new ItemStack(right), new ItemStack(left), "", 0, player);
        MinecraftForge.EVENT_BUS.post(reversed);
        helper.assertTrue(reversed.getOutput().isEmpty(), "Shaped recipe matched in the wrong order");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void cardBagGivesASpellcard(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(GoPItems.CARD_BAG.get(), 2));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);

        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Bag was not used up");
        boolean hasCard = player.getInventory().items.stream().anyMatch(s -> s.getItem() instanceof ItemSpellcard);
        helper.assertTrue(hasCard, "No spellcard was given");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void shionsBowlMakesVillagersPoor(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 2.5));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new Vec3(4.5, 2, 4.5));
        villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.FARMER));
        ItemStack bowl = new ItemStack(GoPItems.SHIONS_BOWL.get());
        bowl.interactLivingEntity(player, villager, InteractionHand.MAIN_HAND);

        helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfession.NITWIT,
                "Villager is still a " + villager.getVillagerData().getProfession());
        boolean emerald = helper.getLevel().getEntitiesOfClass(ItemEntity.class, villager.getBoundingBox().inflate(2))
                .stream().anyMatch(item -> item.getItem().is(Items.EMERALD));
        helper.assertTrue(emerald, "No emerald dropped");
        helper.succeed();
    }
}
