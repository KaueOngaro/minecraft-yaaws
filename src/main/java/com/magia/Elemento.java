package com.magia;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.StringIdentifiable;

/**
 * Os 10 elementos da matriz.
 */
public enum Elemento implements StringIdentifiable {
	FOGO("fogo", Formatting.RED),
	AGUA("agua", Formatting.BLUE),
	AR("ar", Formatting.GRAY),
	TERRA("terra", Formatting.GOLD),
	TROVAO("trovao", Formatting.YELLOW),
	GELO("gelo", Formatting.AQUA),
	NATUREZA("natureza", Formatting.GREEN),
	LUZ("luz", Formatting.WHITE),
	NECROMANCIA("necromancia", Formatting.DARK_GRAY),
	VAZIO("vazio", Formatting.LIGHT_PURPLE),
	/** Seção dos feitiços básicos (Light, Mana Blast, Refreshness): fora da matriz, todo grimório já vem com eles. */
	ARCANO("arcano", Formatting.DARK_AQUA);

	/** Os 10 elementos da matriz (sem a seção dos básicos). */
	public static final Elemento[] MATRIZ = java.util.Arrays.copyOf(values(), 10);

	public boolean basico() {
		return this == ARCANO;
	}

	public static final Codec<Elemento> CODEC = StringIdentifiable.createCodec(Elemento::values);
	public static final PacketCodec<ByteBuf, Elemento> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Elemento::ordinal);

	public final String id;
	public final Formatting cor;

	Elemento(String id, Formatting cor) {
		this.id = id;
		this.cor = cor;
	}

	public MutableText nome() {
		return Text.translatable("elemento.magia." + id).formatted(cor);
	}

	@Override
	public String asString() {
		return id;
	}
}
