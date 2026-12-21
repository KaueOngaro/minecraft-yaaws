package com.magia.feitico;

import com.magia.Elemento;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;


/**
 * Um feitiço = um Elemento × uma Manifestação (uma casa da matriz), com um Modificador opcional.
 */
public record Feitico(Elemento elemento, Manifestacao manifestacao, Modificador modificador) {
	public Feitico(Elemento elemento, Manifestacao manifestacao) {
		this(elemento, manifestacao, Modificador.NENHUM);
	}

	public static final Feitico BOLA_DE_FOGO = new Feitico(Elemento.FOGO, Manifestacao.PROJETIL);

	public static final Codec<Feitico> CODEC = RecordCodecBuilder.create(i -> i.group(
			Elemento.CODEC.fieldOf("elemento").forGetter(Feitico::elemento),
			Manifestacao.CODEC.fieldOf("manifestacao").forGetter(Feitico::manifestacao),
			// opcional: grimórios antigos não têm modificador
			Modificador.CODEC.optionalFieldOf("modificador", Modificador.NENHUM).forGetter(Feitico::modificador)
	).apply(i, Feitico::new));

	public static final PacketCodec<ByteBuf, Feitico> PACKET_CODEC = PacketCodec.tuple(
			Elemento.PACKET_CODEC, Feitico::elemento,
			Manifestacao.PACKET_CODEC, Feitico::manifestacao,
			Modificador.PACKET_CODEC, Feitico::modificador,
			Feitico::new);

	/** Nome do feitiço, ex.: "Bola de Fogo" ou "Bola de Fogo (Divisão)", na cor do elemento. */
	public MutableText nome() {
		MutableText base = Text.translatable("feitico.magia." + elemento.id + "." + manifestacao.id);
		if (modificador != Modificador.NENHUM) {
			base = Text.translatable("feitico.magia.com_modificador", base, modificador.sufixo());
		}
		return base.formatted(elemento.cor);
	}

	/** O mesmo feitiço sem modificador (para descrição, duração base etc.). */
	public Feitico base() {
		return modificador == Modificador.NENHUM ? this : new Feitico(elemento, manifestacao);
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
		return manifestacao.custo * (controle() ? 0.7f : 1f) * modificador.custo;
	}

	/** Duração permanente (até morrer), para os Servos. */
	public static final int ATE_MORRER = -1;

	/**
	 * Quanto o efeito dura, em segundos, numa varinha comum (os atributos de duração da varinha mudam isso).
	 * 0 = instantâneo; ATE_MORRER = fica até ser destruído.
	 */
	public int duracaoBase() {
		int d = duracaoSemModificador();
		return modificador == Modificador.PROLONGAR && d > 0 ? d * 2 : d;
	}

	private int duracaoSemModificador() {
		return switch (manifestacao) {
			case RAIO -> 0;   // dura enquanto segurar
			case PROJETIL -> switch (elemento) {
				case FOGO, NECROMANCIA, NATUREZA -> 5;
				case GELO -> 4;
				default -> 0;
			};
			case AREA -> switch (elemento) {
				case FOGO, GELO, NATUREZA, LUZ -> 4;
				case AGUA -> 2;
				case TERRA -> 3;
				case NECROMANCIA -> 6;
				default -> 0;
			};
			case MARCA -> switch (elemento) {
				case FOGO, NATUREZA -> 6;
				case AGUA -> 8;
				case AR, TROVAO, GELO -> 3;
				case NECROMANCIA, LUZ -> 10;
				case TERRA -> 4;
				default -> 0;
			};
			case INVOCACAO -> switch (elemento) {
				case NECROMANCIA -> ATE_MORRER;
				case VAZIO, FOGO -> 8;
				default -> 20;
			};
			case PESSOAL -> switch (elemento) {
				case FOGO, GELO -> 30;
				case AGUA -> 60;
				case NECROMANCIA, TERRA, TROVAO -> 20;
				case NATUREZA -> 10;
				default -> 0;
			};
		};
	}

	/** Item gasto do inventário a cada conjuração (null = nenhum). */
	public com.magia.altar.ReceitasDoAltar.Ingrediente requisito() {
		if (elemento == Elemento.NECROMANCIA && manifestacao == Manifestacao.INVOCACAO) {
			return new com.magia.altar.ReceitasDoAltar.Ingrediente(net.minecraft.item.Items.BONE, 2);
		}
		return null;
	}

	/** Se o feitiço já foi programado. Hoje todos os 60 estão prontos. */
	public boolean desvendado() {
		return true;
	}
}
