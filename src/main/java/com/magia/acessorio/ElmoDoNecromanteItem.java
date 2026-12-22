package com.magia.acessorio;

import com.magia.Magia;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Elmo do Necromante: vestido na cabeça. Deixa comandar os servos (tecla G)
 * e os deixa mais fortes enquanto estiver vestido.
 */
public class ElmoDoNecromanteItem extends ArmorItem {
	/** "Material" do elmo: quase não protege; a textura vestida é textures/models/armor/necro_layer_1.png. */
	public static final RegistryEntry<ArmorMaterial> MATERIAL = Registry.registerReference(Registries.ARMOR_MATERIAL,
			Magia.id("necro"), new ArmorMaterial(defesa(), 12, SoundEvents.ITEM_ARMOR_EQUIP_IRON,
					() -> Ingredient.ofItems(Items.IRON_INGOT), List.of(new ArmorMaterial.Layer(Magia.id("necro"))), 0f, 0f));

	private static Map<ArmorItem.Type, Integer> defesa() {
		Map<ArmorItem.Type, Integer> m = new EnumMap<>(ArmorItem.Type.class);
		for (ArmorItem.Type t : ArmorItem.Type.values()) m.put(t, 1);
		return m;
	}

	public ElmoDoNecromanteItem(Settings settings) {
		super(MATERIAL, Type.HELMET, settings.maxDamage(Type.HELMET.getMaxDamage(15)));
	}

	/** O jogador está com o elmo na cabeça? */
	public static boolean vestido(PlayerEntity jogador) {
		return jogador.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ElmoDoNecromanteItem;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.elmo.vestir").formatted(Formatting.DARK_PURPLE));
		linhas.add(Text.translatable("tooltip.magia.elmo.atacar").formatted(Formatting.GRAY));
		linhas.add(Text.translatable("tooltip.magia.elmo.ficar").formatted(Formatting.GRAY));
		linhas.add(Text.translatable("tooltip.magia.elmo.chamar").formatted(Formatting.GRAY));
		linhas.add(Text.translatable("tooltip.magia.elmo.forca").formatted(Formatting.GRAY));
	}
}
