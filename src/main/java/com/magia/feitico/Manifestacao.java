package com.magia.feitico;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

/**
 * As 6 manifestações da matriz: COMO o feitiço chega ao mundo.
 */
public enum Manifestacao implements StringIdentifiable {
	PROJETIL("projetil"),
	RAIO("raio"),
	AREA("area"),
	MARCA("marca"),
	INVOCACAO("invocacao"),
	PESSOAL("pessoal");

	public static final Codec<Manifestacao> CODEC = StringIdentifiable.createCodec(Manifestacao::values);
	public static final PacketCodec<ByteBuf, Manifestacao> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Manifestacao::ordinal);

	public final String id;

	Manifestacao(String id) {
		this.id = id;
	}

	public MutableText nome() {
		return Text.translatable("manifestacao.magia." + id);
	}

	@Override
	public String asString() {
		return id;
	}
}
