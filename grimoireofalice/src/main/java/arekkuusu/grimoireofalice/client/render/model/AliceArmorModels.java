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
package arekkuusu.grimoireofalice.client.render.model;

import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.item.masks.ItemKokorosMasks;
import arekkuusu.grimoireofalice.common.item.masks.ItemModMask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Which model each armor piece uses. The models are baked on first use.
 */
public final class AliceArmorModels {

	private record Entry(ModelLayerLocation layer, Function<ModelPart, AliceArmorModel> factory) {
	}

	private static final Map<ModelLayerLocation, AliceArmorModel> BAKED = new HashMap<>();
	private static final Entry MASK = new Entry(AliceModelLayers.MASK, FloatingArmorModels.Mask::new);
	private static final Entry KOKORO_MASKS = new Entry(AliceModelLayers.KOKOROS_MASKS, FloatingArmorModels.KokoroMasks::new);

	private AliceArmorModels() {
	}

	@Nullable
	private static Entry entry(Item item) {
		if(item == ModItems.KOKORO_MASKS.get()) {
			return KOKORO_MASKS;
		} else if(item instanceof ItemModMask) {
			return MASK;
		} else if(item == ModItems.TOYOSATOMIMI_HAT.get()) {
			return new Entry(AliceModelLayers.TOYOSATOMIMI_HAT, AliceArmorModel::new);
		} else if(item == ModItems.KANAKO_SHIMENAWA.get()) {
			return new Entry(AliceModelLayers.KANAKO_SHIMENAWA, AliceArmorModel::new);
		} else if(item == ModItems.ICHIRIN_UNZAN.get()) {
			return new Entry(AliceModelLayers.ICHIRIN_UNZAN, FloatingArmorModels.Unzan::new);
		} else if(item == ModItems.SUWAKO_HAT.get()) {
			return new Entry(AliceModelLayers.SUWAKO_HAT, AliceArmorModel::new);
		} else if(item == ModItems.FIRE_ROBE.get()) {
			return new Entry(AliceModelLayers.FIRE_ROBE, AliceArmorModel::new);
		} else if(item == ModItems.UTSUHO_WINGS.get()) {
			return new Entry(AliceModelLayers.UTSUHO_WINGS, AliceArmorModel.Wings::new);
		} else if(item == ModItems.KAPPA_HAT.get()) {
			return new Entry(AliceModelLayers.KAPPA_HAT, AliceArmorModel::new);
		} else if(item == ModItems.MARISA_HAT.get()) {
			return new Entry(AliceModelLayers.MARISA_HAT, AliceArmorModel::new);
		} else if(item == ModItems.MIKO_CLOAK.get()) {
			return new Entry(AliceModelLayers.TOYOSATOMIMI_CLOACK, AliceArmorModel::new);
		} else if(item == ModItems.SHINMYOUMARU_HAT.get()) {
			return new Entry(AliceModelLayers.SHINMYOUMARU_HAT, AliceArmorModel.Tilted::new);
		} else if(item == ModItems.NUCLEAR_BOOTS.get()) {
			return new Entry(AliceModelLayers.NUCLEAR_BOOTS, AliceArmorModel::new);
		} else if(item == ModItems.THIRD_EYE.get()) {
			return new Entry(AliceModelLayers.SATORI_EYE, FloatingArmorModels.ThirdEye::new);
		} else if(item == ModItems.TENSHI_HAT.get()) {
			return new Entry(AliceModelLayers.TENSHI_HAT, AliceArmorModel::new);
		}
		return null;
	}

	/**
	 * The model for the armor, ready to render on the wearer, or null for the vanilla model.
	 */
	@Nullable
	public static AliceArmorModel get(LivingEntity wearer, ItemStack stack) {
		Entry entry = entry(stack.getItem());
		if(entry == KOKORO_MASKS && !ItemKokorosMasks.isOwner(stack, wearer)) {
			entry = MASK;
		}
		if(entry == null) {
			return null;
		}
		Entry found = entry;
		AliceArmorModel model = BAKED.computeIfAbsent(found.layer(),
				layer -> found.factory().apply(Minecraft.getInstance().getEntityModels().bakeLayer(layer)));
		model.prepare(wearer, stack);
		return model;
	}
}
