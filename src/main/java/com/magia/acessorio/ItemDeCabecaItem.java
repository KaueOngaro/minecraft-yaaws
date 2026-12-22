package com.magia.acessorio;

import com.magia.Elemento;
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
 * Item de cabeça especializado de um elemento (capuz, coroa, elmo...). Cada um tem um poder
 * (veja PoderesDeCabeca), conta como uma peça de mago para a redução de mana do seu elemento
 * e tem modelo 3D próprio no cliente.
 */
public class ItemDeCabecaItem extends ArmorItem {
	public static final RegistryEntry<ArmorMaterial> MATERIAL = material("cabeca", 0f);
	/** O Elmo de Pedra segura empurrões. */
	public static final RegistryEntry<ArmorMaterial> MATERIAL_PEDRA = material("cabeca_pedra", 0.6f);

	private static RegistryEntry<ArmorMaterial> material(String id, float antiEmpurrao) {
		Map<ArmorItem.Type, Integer> defesa = new EnumMap<>(ArmorItem.Type.class);
		for (ArmorItem.Type t : ArmorItem.Type.values()) defesa.put(t, 2);
		return Registry.registerReference(Registries.ARMOR_MATERIAL, Magia.id(id),
				new ArmorMaterial(defesa, 20, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, () -> Ingredient.ofItems(Items.LEATHER),
						List.of(new ArmorMaterial.Layer(Magia.id("mg"))), 0f, antiEmpurrao));
	}

	public final Elemento elemento;

	public ItemDeCabecaItem(Elemento elemento, Settings settings) {
		super(elemento == Elemento.TERRA ? MATERIAL_PEDRA : MATERIAL, Type.HELMET, settings.maxCount(1).maxDamage(Type.HELMET.getMaxDamage(15)));
		this.elemento = elemento;
	}

	/** O jogador está com o item de cabeça deste elemento? */
	public static boolean usando(PlayerEntity jogador, Elemento e) {
		return jogador.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ItemDeCabecaItem c && c.elemento == e;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.cabeca.poder").formatted(Formatting.DARK_PURPLE));
		for (int i = 1; i <= 3; i++) {
			String chave = "tooltip.magia.cabeca." + elemento.id + "." + i;
			if (net.minecraft.util.Language.getInstance().hasTranslation(chave)) linhas.add(Text.translatable(chave).formatted(Formatting.GRAY));
		}
		linhas.add(Text.translatable("tooltip.magia.veste.desconto", Math.round(VesteDeMagoItem.DESCONTO_POR_PECA * 100), elemento.nome())
				.formatted(Formatting.DARK_GRAY));
	}
}
