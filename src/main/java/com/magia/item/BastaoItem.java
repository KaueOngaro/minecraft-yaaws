package com.magia.item;

import com.magia.varinha.Madeira;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Bastão de madeira: a peça usada como cabo ou ponta da varinha.
 * Um item só para todas as madeiras; a madeira fica guardada no item.
 */
public class BastaoItem extends Item {
	public BastaoItem(Settings settings) {
		super(settings);
	}

	public static Madeira madeira(ItemStack stack) {
		return stack.getOrDefault(ModComponents.MADEIRA, Madeira.CARVALHO);
	}

	public static ItemStack criar(Madeira madeira, int quantidade) {
		ItemStack stack = new ItemStack(ModItems.BASTAO, quantidade);
		stack.set(ModComponents.MADEIRA, madeira);
		return stack;
	}

	@Override
	public Text getName(ItemStack stack) {
		return Text.translatable("item.magia.bastao.de", madeira(stack).nome());
	}
}
