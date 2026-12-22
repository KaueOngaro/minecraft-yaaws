package com.magia.feitico;

import com.magia.Elemento;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;


import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Um feitiço = um Elemento × uma Manifestação (uma casa da matriz), mais os Modificadores
 * que foram sendo adicionados no altar (cada um no máximo uma vez, sempre em ordem).
 */
public record Feitico(Elemento elemento, Manifestacao manifestacao, List<Modificador> modificadores) {
	public Feitico {
		// sem repetidos, sem NENHUM, em ordem fixa (assim dois feitiços iguais são sempre "equals")
		EnumSet<Modificador> conjunto = EnumSet.noneOf(Modificador.class);
		for (Modificador m : modificadores) if (m != Modificador.NENHUM) conjunto.add(m);
		modificadores = List.copyOf(conjunto);
	}

	public Feitico(Elemento elemento, Manifestacao manifestacao) {
		this(elemento, manifestacao, List.of());
	}

	/** Lê também o formato antigo, que tinha um único "modificador". */
	private static Feitico ler(Elemento e, Manifestacao m, Modificador antigo, List<Modificador> lista) {
		List<Modificador> todos = new ArrayList<>(lista);
		todos.add(antigo);
		return new Feitico(e, m, todos);
	}

	public static final Feitico BOLA_DE_FOGO = new Feitico(Elemento.FOGO, Manifestacao.PROJETIL);

	public static final Codec<Feitico> CODEC = RecordCodecBuilder.create(i -> i.group(
			Elemento.CODEC.fieldOf("elemento").forGetter(Feitico::elemento),
			Manifestacao.CODEC.fieldOf("manifestacao").forGetter(Feitico::manifestacao),
			// formato antigo (um modificador só); nunca é mais escrito
			Modificador.CODEC.optionalFieldOf("modificador", Modificador.NENHUM).forGetter(f -> Modificador.NENHUM),
			Modificador.CODEC.listOf().optionalFieldOf("modificadores", List.of()).forGetter(Feitico::modificadores)
	).apply(i, Feitico::ler));

	public static final PacketCodec<ByteBuf, Feitico> PACKET_CODEC = PacketCodec.tuple(
			Elemento.PACKET_CODEC, Feitico::elemento,
			Manifestacao.PACKET_CODEC, Feitico::manifestacao,
			Modificador.PACKET_CODEC.collect(PacketCodecs.toList()), Feitico::modificadores,
			Feitico::new);

	/** Nome do feitiço, ex.: "Bola de Fogo", na cor do elemento. Os modificadores aparecem como ícones. */
	public MutableText nome() {
		return Text.translatable("feitico.magia." + elemento.id + "." + manifestacao.id).formatted(elemento.cor);
	}

	/** O mesmo feitiço sem modificadores. */
	public Feitico base() {
		return modificadores.isEmpty() ? this : new Feitico(elemento, manifestacao);
	}

	/** Mesmo Elemento × Manifestação (ignora modificadores). */
	public boolean mesmaBase(Feitico outro) {
		return elemento == outro.elemento && manifestacao == outro.manifestacao;
	}

	public boolean tem(Modificador m) {
		return modificadores.contains(m);
	}

	/** Este feitiço com mais um modificador. */
	public Feitico com(Modificador m) {
		List<Modificador> nova = new ArrayList<>(modificadores);
		nova.add(m);
		return new Feitico(elemento, manifestacao, nova);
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
		float custo = manifestacao.custo * (controle() ? 0.7f : 1f);
		for (Modificador m : modificadores) custo *= m.custo;
		return custo;
	}

	/** Duração permanente (até morrer), para os Servos. */
	public static final int ATE_MORRER = -1;

	/**
	 * Quanto o efeito dura, em segundos, numa varinha comum (os atributos de duração da varinha mudam isso).
	 * 0 = instantâneo; ATE_MORRER = fica até ser destruído.
	 */
	public int duracaoBase() {
		int d = duracaoSemModificador();
		return tem(Modificador.PROLONGAR) && d > 0 ? d * 2 : d;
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
