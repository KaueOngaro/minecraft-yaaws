package com.magia.altar;

import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.Manifestacao;
import com.magia.feitico.Modificador;
import com.magia.item.GrimorioItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Quanto custa escrever cada feitiço no altar.
 * Feitiço = 1 reagente do Elemento + 1 reagente da Manifestação + tinta (lápis-lazúli).
 * (Os reagentes de Modificador ficam aqui também, mas são usados na Mesa de Runas.)
 * Todos os reagentes são materiais primários, nunca itens fabricados.
 */
public class ReceitasDoAltar {
	public record Ingrediente(Item item, int quantidade) {}

	public static final Item TINTA = Items.LAPIS_LAZULI;
	public static final int TINTA_POR_FEITICO = 3;

	public static final Map<Elemento, Ingrediente> ELEMENTOS = new EnumMap<>(Elemento.class);
	public static final Map<Manifestacao, Ingrediente> MANIFESTACOES = new EnumMap<>(Manifestacao.class);
	public static final Map<Modificador, Ingrediente> MODIFICADORES = new EnumMap<>(Modificador.class);

	static {
		// Os 10 elementos e as 6 manifestações (um tipo de reagente cada)
		ELEMENTOS.put(Elemento.FOGO, new Ingrediente(Items.BLAZE_ROD, 2));
		ELEMENTOS.put(Elemento.AGUA, new Ingrediente(Items.PRISMARINE_CRYSTALS, 4));
		ELEMENTOS.put(Elemento.AR, new Ingrediente(Items.BREEZE_ROD, 2));
		ELEMENTOS.put(Elemento.NECROMANCIA, new Ingrediente(Items.BONE, 8));
		ELEMENTOS.put(Elemento.TERRA, new Ingrediente(Items.IRON_INGOT, 4));
		ELEMENTOS.put(Elemento.TROVAO, new Ingrediente(Items.GOLD_INGOT, 4));
		ELEMENTOS.put(Elemento.GELO, new Ingrediente(Items.SNOWBALL, 12));
		ELEMENTOS.put(Elemento.NATUREZA, new Ingrediente(Items.WHEAT_SEEDS, 12));
		ELEMENTOS.put(Elemento.LUZ, new Ingrediente(Items.GLOWSTONE_DUST, 6));
		ELEMENTOS.put(Elemento.VAZIO, new Ingrediente(Items.ENDER_PEARL, 4));

		MANIFESTACOES.put(Manifestacao.PROJETIL, new Ingrediente(Items.FLINT, 6));
		MANIFESTACOES.put(Manifestacao.RAIO, new Ingrediente(Items.COPPER_INGOT, 4));
		MANIFESTACOES.put(Manifestacao.AREA, new Ingrediente(Items.GUNPOWDER, 6));
		MANIFESTACOES.put(Manifestacao.MARCA, new Ingrediente(Items.SPIDER_EYE, 3));
		MANIFESTACOES.put(Manifestacao.INVOCACAO, new Ingrediente(Items.EGG, 4));
		MANIFESTACOES.put(Manifestacao.PESSOAL, new Ingrediente(Items.LEATHER, 4));

		MODIFICADORES.put(Modificador.AMPLIFICAR, new Ingrediente(Items.REDSTONE, 4));
		MODIFICADORES.put(Modificador.PROLONGAR, new Ingrediente(Items.AMETHYST_SHARD, 4));
		MODIFICADORES.put(Modificador.DIVIDIR, new Ingrediente(Items.QUARTZ, 2));
		MODIFICADORES.put(Modificador.RICOCHETEAR, new Ingrediente(Items.SLIME_BALL, 4));
		MODIFICADORES.put(Modificador.ACELERAR, new Ingrediente(Items.PHANTOM_MEMBRANE, 1));
	}

	/** De qual elemento é este reagente (null se não é reagente de elemento). */
	public static Elemento elementoDe(ItemStack stack) {
		for (Map.Entry<Elemento, Ingrediente> e : ELEMENTOS.entrySet()) {
			if (stack.isOf(e.getValue().item())) return e.getKey();
		}
		return null;
	}

	/** De qual manifestação é este reagente (null se não é reagente de manifestação). */
	public static Manifestacao manifestacaoDe(ItemStack stack) {
		for (Map.Entry<Manifestacao, Ingrediente> e : MANIFESTACOES.entrySet()) {
			if (stack.isOf(e.getValue().item())) return e.getKey();
		}
		return null;
	}

	/** De qual modificador é este reagente (null se não é reagente de modificador). */
	public static Modificador modificadorDe(ItemStack stack) {
		for (Map.Entry<Modificador, Ingrediente> e : MODIFICADORES.entrySet()) {
			if (stack.isOf(e.getValue().item())) return e.getKey();
		}
		return null;
	}

	/** O que o altar acha do que foi colocado nele. */
	public enum Situacao {
		VAZIO, PRONTO, FALTA_MANIFESTACAO, FALTA_ELEMENTO,
		FALTAM_INGREDIENTES, SEM_GRIMORIO, JA_CONHECE, SEM_TINTA;

		public String chave() {
			return "altar.magia.situacao." + name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * Resultado da avaliação. "feitico" é o feitiço que vai ser escrito (null se ainda não dá para saber).
	 * Modificadores não são mais escritos aqui: isso é na Mesa de Runas.
	 */
	public record Resultado(Situacao situacao, Elemento elemento, Manifestacao manifestacao) {
		public Feitico feitico() {
			return elemento != null && manifestacao != null ? new Feitico(elemento, manifestacao) : null;
		}

		public Ingrediente reagenteDoElemento() {
			return elemento == null ? null : ELEMENTOS.get(elemento);
		}

		public Ingrediente reagenteDaManifestacao() {
			return manifestacao == null ? null : MANIFESTACOES.get(manifestacao);
		}

		/** O que será gasto (fora a tinta). */
		public java.util.List<Ingrediente> custo() {
			return java.util.List.of(reagenteDoElemento(), reagenteDaManifestacao());
		}
	}

	public static Resultado avaliar(ItemStack grimorio, ItemStack reagenteElemento, ItemStack reagenteManifestacao, ItemStack tinta) {
		Elemento e = elementoDe(reagenteElemento);
		Manifestacao m = manifestacaoDe(reagenteManifestacao);
		if (e == null && m == null) return new Resultado(Situacao.VAZIO, null, null);
		if (m == null) return new Resultado(Situacao.FALTA_MANIFESTACAO, e, null);
		if (e == null) return new Resultado(Situacao.FALTA_ELEMENTO, null, m);

		boolean temGrimorio = grimorio.getItem() instanceof GrimorioItem;
		Situacao s;
		if (temGrimorio && GrimorioItem.dados(grimorio).conhece(new Feitico(e, m))) {
			s = Situacao.JA_CONHECE;
		} else if (reagenteElemento.getCount() < ELEMENTOS.get(e).quantidade()
				|| reagenteManifestacao.getCount() < MANIFESTACOES.get(m).quantidade()) {
			s = Situacao.FALTAM_INGREDIENTES;
		} else if (!temGrimorio) {
			s = Situacao.SEM_GRIMORIO;
		} else if (!tinta.isOf(TINTA) || tinta.getCount() < TINTA_POR_FEITICO) {
			s = Situacao.SEM_TINTA;
		} else {
			s = Situacao.PRONTO;
		}
		return new Resultado(s, e, m);
	}
}
