package com.magia.feitico;

import com.magia.varinha.Atributos;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.StringIdentifiable;

import java.util.EnumSet;
import java.util.Set;

/**
 * O terceiro ponto do círculo do altar: muda como o feitiço funciona.
 * Cada feitiço escrito pode ter no máximo um modificador.
 */
public enum Modificador implements StringIdentifiable {
	NENHUM("nenhum", 1f, 0xFFFFFF, EnumSet.allOf(Manifestacao.class)),
	/** +50% de dano. */
	AMPLIFICAR("amplificar", 1.5f, 0xE03030, EnumSet.allOf(Manifestacao.class)),
	/** Efeitos e invocações duram o dobro. */
	PROLONGAR("prolongar", 1.3f, 0xA070E0,
			EnumSet.of(Manifestacao.PROJETIL, Manifestacao.AREA, Manifestacao.MARCA, Manifestacao.INVOCACAO, Manifestacao.PESSOAL)),
	/** Três projéteis, três áreas, três alvos ou duas invocações. */
	DIVIDIR("dividir", 1.8f, 0xF0F0F0,
			EnumSet.of(Manifestacao.PROJETIL, Manifestacao.AREA, Manifestacao.MARCA, Manifestacao.INVOCACAO)),
	/** O projétil quica em até 2 alvos; o raio salta para mais 1. */
	RICOCHETEAR("ricochetear", 1.3f, 0x60D040, EnumSet.of(Manifestacao.PROJETIL, Manifestacao.RAIO)),
	/** Recarga pela metade e projéteis mais rápidos. */
	ACELERAR("acelerar", 1.2f, 0x40C0F0, EnumSet.allOf(Manifestacao.class));

	public static final Codec<Modificador> CODEC = StringIdentifiable.createCodec(Modificador::values);
	public static final PacketCodec<ByteBuf, Modificador> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Modificador::ordinal);

	public final String id;
	/** Multiplica a mana gasta. */
	public final float custo;
	/** Cor da marquinha no ícone do feitiço. */
	public final int cor;
	private final Set<Manifestacao> serveEm;

	Modificador(String id, float custo, int cor, Set<Manifestacao> serveEm) {
		this.id = id;
		this.custo = custo;
		this.cor = cor;
		this.serveEm = serveEm;
	}

	public boolean serveEm(Manifestacao m) {
		return serveEm.contains(m);
	}

	/** Nome do modificador, ex.: "Amplificar". */
	public MutableText nome() {
		return Text.translatable("modificador.magia." + id).formatted(Formatting.GOLD);
	}

	/** Como ele aparece depois do nome do feitiço, ex.: "Amplificado(a)" → usamos substantivos: "Potência". */
	public MutableText sufixo() {
		return Text.translatable("modificador.magia." + id + ".sufixo");
	}

	/** Mexe nos atributos da varinha só para esta conjuração. */
	public void aplicar(Atributos a) {
		switch (this) {
			case AMPLIFICAR -> a.dano = (1 + a.dano) * 1.5f - 1;
			case PROLONGAR -> a.duracao = (1 + a.duracao) * 2f - 1;
			case ACELERAR -> {
				a.recarga = (1 + a.recarga) * 0.5f - 1;
				a.velocidade = (1 + a.velocidade) * 1.5f - 1;
			}
			default -> { }
		}
	}

	@Override
	public String asString() {
		return id;
	}
}
