/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.client;

import arekkuusu.grimoireofalice.client.effect.GlowParticle;
import arekkuusu.grimoireofalice.client.render.tile.TileItemStackRenderer;
import arekkuusu.grimoireofalice.common.ModParticles;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.event.GeneralEvents;
import arekkuusu.grimoireofalice.common.item.ItemNazrinStick;
import arekkuusu.grimoireofalice.common.item.ItemRodOfRemorse;
import arekkuusu.grimoireofalice.common.block.tile.ModTiles;
import arekkuusu.grimoireofalice.common.item.ItemGhostAnchor;
import arekkuusu.grimoireofalice.common.item.ItemThirdEye;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Client setup: item model properties and renderers.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientProxy {

	private ClientProxy() {
	}

	private static <T extends Entity> void registerNoop(EntityRenderersEvent.RegisterRenderers event, EntityType<T> type) {
		event.registerEntityRenderer(type, NoopRenderer::new);
	}

	private static ResourceLocation property(String name) {
		return ResourceLocation.tryBuild(LibMod.MOD_ID, name);
	}

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemProperties.register(ModItems.THIRD_EYE.get(), property("status"),
					(stack, level, entity, seed) -> ItemThirdEye.isClosed(stack) ? 1F : 0F);
			ItemProperties.register(ModItems.GHOST_ANCHOR.get(), property("active"),
					(stack, level, entity, seed) -> entity != null && ItemGhostAnchor.isActive(entity) ? 1F : 0F);
			ItemProperties.register(ModItems.MAPLE_LEAF_SHIELD.get(), property("blocking"), ClientProxy::isUsing);
			ItemProperties.register(ModItems.MOCHI_HAMMER.get(), property("deaths"),
					(stack, level, entity, seed) -> stack.getTag() == null ? 0F
							: Mth.clamp(stack.getTag().getInt(GeneralEvents.LUNATIC), 0F, 90F));
			ItemProperties.register(ModItems.GHOST_DIPPER.get(), property("using"), ClientProxy::isUsing);
			ItemProperties.register(ModItems.NIMBLE_FABRIC.get(), property("blocking"), ClientProxy::isUsing);
			ItemProperties.register(ModItems.ROD_REMORSE.get(), property("used"),
					(stack, level, entity, seed) -> ItemRodOfRemorse.isUsed(stack) ? 1F : 0F);
			ItemProperties.register(ModItems.FAKE_MIRACLE_MALLET.get(), property("swinging"),
					(stack, level, entity, seed) -> entity != null && entity.swinging ? 1F : 0F);
			ItemProperties.register(ModItems.NAZRIN_STICK.get(), property("stick"),
					(stack, level, entity, seed) -> ItemNazrinStick.getType(stack));
		});
	}

	private static float isUsing(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
		return entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1F : 0F;
	}

	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(ModParticles.NEEDLE_SWING.get(), sprites -> new GlowParticle.Provider(sprites, GlowParticle.Kind.NEEDLE_SWING));
		event.registerSpriteSet(ModParticles.NETHER_FIRE.get(), sprites -> new GlowParticle.Provider(sprites, GlowParticle.Kind.NETHER_FIRE));
		event.registerSpriteSet(ModParticles.RED_GAS.get(), sprites -> new GlowParticle.Provider(sprites, GlowParticle.Kind.GAS));
		event.registerSpriteSet(ModParticles.RED_MIST.get(), sprites -> new GlowParticle.Provider(sprites, GlowParticle.Kind.GAS));
		event.registerSpriteSet(ModParticles.SHINMYOUMARU_SPARKLE.get(),
				sprites -> new GlowParticle.Provider(sprites, GlowParticle.Kind.SPARKLE));
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		// The entity models are ported in the next step, until then the entities are invisible
		for(RegistryObject<? extends EntityType<?>> type : List.of(ModEntities.NAZRIN_PENDULUM, ModEntities.MAGIC_CIRCLE,
				ModEntities.DRAGON_JEWEL, ModEntities.UNZAN_FIST, ModEntities.ELLY_SCYTHE, ModEntities.CURSED_DECOY_DOLL,
				ModEntities.HAKUREI_ORB, ModEntities.BARRIER, ModEntities.MIRACLE_LANTERN, ModEntities.NETHER_SOUL,
				ModEntities.FIERY_SWORD, ModEntities.ICE_BLOCK, ModEntities.MIRACLE_CIRCLE, ModEntities.SPIRITUAL_STRIKE_TALISMAN,
				ModEntities.GAP, ModEntities.KINKAKU_JI_CEILING, ModEntities.CAMERA_SQUARE, ModEntities.STOP_WATCH,
				ModEntities.YOUKAI_BOOK)) {
			registerNoop(event, type.get());
		}
		event.registerBlockEntityRenderer(ModTiles.STONE_SPHERE.get(), context -> new TileItemStackRenderer<>(context, 0.38F));
		event.registerBlockEntityRenderer(ModTiles.MINI_SHRINE.get(), context -> new TileItemStackRenderer<>(context, 1.38F));
	}
}
