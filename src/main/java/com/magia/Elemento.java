package com.magia;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Os 10 elementos da matriz.
 */
public enum Elemento {
	FOGO("fogo", Formatting.RED),
	AGUA("agua", Formatting.BLUE),
	AR("ar", Formatting.GRAY),
	TERRA("terra", Formatting.GOLD),
	TROVAO("trovao", Formatting.YELLOW),
	GELO("gelo", Formatting.AQUA),
	NATUREZA("natureza", Formatting.GREEN),
	LUZ("luz", Formatting.WHITE),
	NECROMANCIA("necromancia", Formatting.DARK_PURPLE),
	VAZIO("vazio", Formatting.LIGHT_PURPLE);

	public final String id;
	public final Formatting cor;

	Elemento(String id, Formatting cor) {
		this.id = id;
		this.cor = cor;
	}

	public MutableText nome() {
		return Text.translatable("elemento.magia." + id).formatted(cor);
	}
}
