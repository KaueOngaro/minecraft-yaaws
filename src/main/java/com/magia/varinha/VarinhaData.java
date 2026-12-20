package com.magia.varinha;

import com.magia.essencia.Essencias;
import com.magia.essencia.Essencias.Essencia;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

import java.util.Optional;

/**
 * Do que uma varinha é feita: madeira do cabo, madeira da ponta, gema e (opcional) núcleo.
 * Fica guardado dentro do item (cada varinha tem o seu).
 */
public record VarinhaData(Madeira cabo, Madeira ponta, Gema gema, Optional<Identifier> nucleo) {
	/** A varinha mais simples: Carvalho com Pederneira. */
	public static final VarinhaData PADRAO = new VarinhaData(Madeira.CARVALHO, Madeira.CARVALHO, Gema.PEDERNEIRA);

	public static final Codec<VarinhaData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Madeira.CODEC.fieldOf("cabo").forGetter(VarinhaData::cabo),
			Madeira.CODEC.fieldOf("ponta").forGetter(VarinhaData::ponta),
			Gema.CODEC.fieldOf("gema").forGetter(VarinhaData::gema),
			Identifier.CODEC.optionalFieldOf("nucleo").forGetter(VarinhaData::nucleo)
	).apply(i, VarinhaData::new));

	public static final PacketCodec<ByteBuf, VarinhaData> PACKET_CODEC = PacketCodec.tuple(
			Madeira.PACKET_CODEC, VarinhaData::cabo,
			Madeira.PACKET_CODEC, VarinhaData::ponta,
			Gema.PACKET_CODEC, VarinhaData::gema,
			PacketCodecs.optional(Identifier.PACKET_CODEC), VarinhaData::nucleo,
			VarinhaData::new);

	/** Varinha sem núcleo. */
	public VarinhaData(Madeira cabo, Madeira ponta, Gema gema) {
		this(cabo, ponta, gema, Optional.empty());
	}

	/** Pura = mesma madeira no cabo e na ponta. */
	public boolean pura() {
		return cabo == ponta;
	}

	/** A essência encaixada como núcleo, se tiver. */
	public Optional<Essencia> essencia() {
		return nucleo.flatMap(Essencias::de);
	}

	/** Soma tudo e devolve os números finais da varinha. */
	public Atributos atributos() {
		Atributos a = new Atributos();
		a.poder = gema.poder;

		cabo.bonus.accept(a, pura() ? 1.25f : 1.0f);  // pureza: +25% no cabo
		ponta.bonus.accept(a, 0.5f);

		a.somarAfinidade(cabo.afinidade, 2);
		a.somarAfinidade(ponta.afinidade, pura() ? 2 : 1);

		gema.extra.accept(a);
		return a;
	}
}
