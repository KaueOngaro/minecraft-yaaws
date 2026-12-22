package com.magia.acessorio;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.item.ModComponents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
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
 * Túnica, Calça e Botas de Mago: tingidas na cor de um elemento. Cada peça vestida reduz em 10%
 * a mana dos feitiços daquele elemento. Protegem pouco, como couro.
 */
public class VesteDeMagoItem extends ArmorItem {
	public static final float DESCONTO_POR_PECA = 0.10f;

	/** Pano tingido (camada "mg_layer_N") + bordados dourados sem tinta (camada "mg_layer_N_o"). */
	public static final RegistryEntry<ArmorMaterial> MATERIAL = Registry.registerReference(Registries.ARMOR_MATERIAL,
			Magia.id("mg"), new ArmorMaterial(defesa(), 25, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
					() -> Ingredient.ofItems(Items.WHITE_WOOL),
					List.of(new ArmorMaterial.Layer(Magia.id("mg"), "", true), new ArmorMaterial.Layer(Magia.id("mg"), "_o", false)),
					0f, 0f));

	private static Map<ArmorItem.Type, Integer> defesa() {
		Map<ArmorItem.Type, Integer> m = new EnumMap<>(ArmorItem.Type.class);
		m.put(Type.HELMET, 1);
		m.put(Type.CHESTPLATE, 3);
		m.put(Type.LEGGINGS, 2);
		m.put(Type.BOOTS, 1);
		m.put(Type.BODY, 3);
		return m;
	}

	public VesteDeMagoItem(Type tipo, Settings settings) {
		super(MATERIAL, tipo, settings.maxDamage(tipo.getMaxDamage(7))
				.component(ModComponents.ELEMENTO, Elemento.FOGO)
				.component(DataComponentTypes.DYED_COLOR, new DyedColorComponent(cor(Elemento.FOGO), false)));
	}

	/** Cor do pano de cada elemento. */
	public static int cor(Elemento e) {
		return switch (e) {
			case FOGO -> 0xC8341E;
			case AGUA -> 0x2E5FD0;
			case AR -> 0xC4CED8;
			case TERRA -> 0x8A5A2B;
			case TROVAO -> 0xE2B81E;
			case GELO -> 0x7AD8EE;
			case NATUREZA -> 0x3E9A2E;
			case LUZ -> 0xF2ECC4;
			case NECROMANCIA -> 0x3A3740;
			case VAZIO -> 0x26123C;
			case ARCANO -> 0x2A6A7A;
		};
	}

	/** Uma peça deste item, do elemento dado (já tingida). */
	public static ItemStack criar(Item item, Elemento e) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.ELEMENTO, e);
		stack.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(cor(e), false));
		return stack;
	}

	public static Elemento elementoDe(ItemStack stack) {
		return stack.getOrDefault(ModComponents.ELEMENTO, Elemento.FOGO);
	}

	/** Quanto da mana o jogador paga num feitiço deste elemento (1 = tudo; 0,7 = conjunto completo). */
	public static float fatorDeMana(PlayerEntity jogador, Elemento e) {
		int pecas = 0;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack s = jogador.getEquippedStack(slot);
			if (s.getItem() instanceof VesteDeMagoItem && elementoDe(s) == e) pecas++;
			else if (s.getItem() instanceof ItemDeCabecaItem c && c.elemento == e) pecas++;
		}
		float fator = 1f - DESCONTO_POR_PECA * pecas;
		// Chapéu do Necromante: Necromancia custa 25% a menos (além do desconto de peça)
		if (e == com.magia.Elemento.NECROMANCIA && ItemDeCabecaItem.usando(jogador, e)) fator *= 0.75f;
		// Afinidade da torre de mago
		if (com.magia.mana.Torre.afim(jogador, e)) fator *= 1f - com.magia.mana.Torre.DESCONTO_DE_AFINIDADE;
		return fator;
	}

	@Override
	public Text getName(ItemStack stack) {
		return Text.translatable(getTranslationKey(), elementoDe(stack).nome());
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.veste.desconto", Math.round(DESCONTO_POR_PECA * 100), elementoDe(stack).nome())
				.formatted(Formatting.GRAY));
		linhas.add(Text.translatable("tooltip.magia.veste.conjunto").formatted(Formatting.DARK_GRAY));
	}
}
