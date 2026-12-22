package com.magia.servo;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/**
 * Modificador mágico opcional do Tupilak, colocado no encaixe extra da Mesa de Costura.
 * O item é gasto quando o corpo fica pronto. Um por Tupilak.
 */
public enum Encanto {
	FOGO("fogo", Items.MAGMA_CREAM),
	VENENO("veneno", Items.SLIME_BALL),
	VIDA("vida", Items.GOLD_INGOT),
	REGENERACAO("regeneracao", Items.GHAST_TEAR),
	VELOCIDADE("velocidade", Items.FEATHER),
	FORCA("forca", Items.QUARTZ),
	AGUA("agua", Items.PRISMARINE_SHARD),
	ARMADURA("armadura", Items.DIAMOND);

	public final String id;
	public final Item item;

	Encanto(String id, Item item) {
		this.id = id;
		this.item = item;
	}

	public Text nome() {
		return Text.translatable("encanto.magia." + id);
	}

	public Text efeito() {
		return Text.translatable("encanto.magia." + id + ".desc");
	}

	public static Encanto de(ItemStack stack) {
		for (Encanto e : values()) if (stack.isOf(e.item)) return e;
		return null;
	}
}
