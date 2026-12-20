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
	// id, custo de mana (no Raio: por segundo), recarga em ticks (20 = 1 segundo)
	PROJETIL("projetil", 15, 15),
	RAIO("raio", 12, 10),
	AREA("area", 35, 50),
	MARCA("marca", 20, 30),
	INVOCACAO("invocacao", 30, 60),
	PESSOAL("pessoal", 25, 60);

	public static final Codec<Manifestacao> CODEC = StringIdentifiable.createCodec(Manifestacao::values);
	public static final PacketCodec<ByteBuf, Manifestacao> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Manifestacao::ordinal);

	public final String id;
	public final float custo;
	public final int recarga;

	Manifestacao(String id, float custo, int recarga) {
		this.id = id;
		this.custo = custo;
		this.recarga = recarga;
	}

	/** O Raio é contínuo: gasta mana enquanto o jogador segura o clique. */
	public boolean continuo() {
		return this == RAIO;
	}

	public MutableText nome() {
		return Text.translatable("manifestacao.magia." + id);
	}

	@Override
	public String asString() {
		return id;
	}
}
