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
package arekkuusu.grimoireofalice.common.item;

import arekkuusu.grimoireofalice.client.render.model.AliceArmorModels;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Armor with its own texture in {@code textures/model/armor}. The custom models are set on the client.
 */
public class ItemBaseArmor extends ArmorItem {

	private final String texture;

	public ItemBaseArmor(ArmorMaterial material, ArmorItem.Type type, String texture, Item.Properties properties) {
		super(material, type, properties);
		this.texture = texture;
	}

	@Nullable
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		return armorTexture(texture);
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new IClientItemExtensions() {
			@Override
			public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot,
														   HumanoidModel<?> original) {
				HumanoidModel<?> model = AliceArmorModels.get(wearer, stack);
				return model != null ? model : original;
			}
		});
	}

	public static String armorTexture(String name) {
		return LibMod.MOD_ID + ":textures/model/armor/" + name + ".png";
	}
}
