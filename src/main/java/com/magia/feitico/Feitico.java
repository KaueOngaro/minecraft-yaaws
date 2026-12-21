package com.magia.feitico;

import com.magia.Elemento;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.EnumSet;
import java.util.Set;

/**
 * Um feitiço = um Elemento × uma Manifestação (uma casa da matriz).
 */
public record Feitico(Elemento elemento, Manifestacao manifestacao) {
	public static final Feitico BOLA_DE_FOGO = new Feitico(Elemento.FOGO, Manifestacao.PROJETIL);

	public static final Codec<Feitico> CODEC = RecordCodecBuilder.create(i -> i.group(
			Elemento.CODEC.fieldOf("elemento").forGetter(Feitico::elemento),
			Manifestacao.CODEC.fieldOf("manifestacao").forGetter(Feitico::manifestacao)
	).apply(i, Feitico::new));

	public static final PacketCodec<ByteBuf, Feitico> PACKET_CODEC = PacketCodec.tuple(
			Elemento.PACKET_CODEC, Feitico::elemento,
			Manifestacao.PACKET_CODEC, Feitico::manifestacao,
			Feitico::new);

	/** Nome do feitiço, ex.: "Bola de Fogo", na cor do elemento. */
	public MutableText nome() {
		return Text.translatable("feitico.magia." + elemento.id + "." + manifestacao.id).formatted(elemento.cor);
	}

	/** "Fogo × Projétil" */
	public MutableText combinacao() {
		return Text.empty().append(elemento.nome()).append(Text.literal(" × ")).append(manifestacao.nome());
	}

	/** Feitiços de controle (empurrar, puxar, derrubar, levitar): não dão dano e custam menos mana. */
	public boolean controle() {
		return elemento == Elemento.AGUA || (elemento == Elemento.AR && manifestacao != Manifestacao.PROJETIL);
	}

	/** Mana que o feitiço gasta (no Raio: por segundo). */
	public float custoMana() {
		return manifestacao.custo * (controle() ? 0.7f : 1f);
	}

	private static final Set<Elemento> ELEMENTOS_PRONTOS =
			EnumSet.of(Elemento.FOGO, Elemento.AGUA, Elemento.AR, Elemento.NECROMANCIA);
	private static final Set<Manifestacao> MANIFESTACOES_PRONTAS =
			EnumSet.of(Manifestacao.PROJETIL, Manifestacao.RAIO, Manifestacao.AREA, Manifestacao.MARCA);

	/** Se o feitiço já foi programado (primeira leva: 4 elementos × 4 manifestações). */
	public boolean desvendado() {
		return ELEMENTOS_PRONTOS.contains(elemento) && MANIFESTACOES_PRONTAS.contains(manifestacao);
	}
}
