package com.magia.altar;

import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.Manifestacao;
import com.magia.item.GrimorioItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Quanto custa escrever cada feitiço no altar.
 * Feitiço = reagentes do Elemento + reagentes da Manifestação + tinta (lápis-lazúli).
 * Todos os reagentes são materiais primários, nunca itens fabricados.
 */
public class ReceitasDoAltar {
	public record Ingrediente(Item item, int quantidade) {}

	public static final Item TINTA = Items.LAPIS_LAZULI;
	public static final int TINTA_POR_FEITICO = 3;

	public static final Map<Elemento, List<Ingrediente>> ELEMENTOS = new EnumMap<>(Elemento.class);
	public static final Map<Manifestacao, List<Ingrediente>> MANIFESTACOES = new EnumMap<>(Manifestacao.class);

	static {
		// Regra: só materiais primários (drops de mob, minérios, barras derretidas, blocos coletados).
		// Nada que precise ser fabricado antes: são "reagentes", não receitas.

		// Primeira leva: 4 elementos × 4 manifestações
		ELEMENTOS.put(Elemento.FOGO, List.of(new Ingrediente(Items.BLAZE_ROD, 2)));
		ELEMENTOS.put(Elemento.AGUA, List.of(new Ingrediente(Items.PRISMARINE_CRYSTALS, 4)));
		ELEMENTOS.put(Elemento.AR, List.of(new Ingrediente(Items.FEATHER, 8), new Ingrediente(Items.BREEZE_ROD, 1)));
		ELEMENTOS.put(Elemento.NECROMANCIA, List.of(new Ingrediente(Items.BONE, 8), new Ingrediente(Items.SOUL_SAND, 4)));

		MANIFESTACOES.put(Manifestacao.PROJETIL, List.of(new Ingrediente(Items.FLINT, 6)));
		MANIFESTACOES.put(Manifestacao.RAIO, List.of(new Ingrediente(Items.COPPER_INGOT, 4)));
		MANIFESTACOES.put(Manifestacao.AREA, List.of(new Ingrediente(Items.GUNPOWDER, 6)));
		MANIFESTACOES.put(Manifestacao.MARCA, List.of(new Ingrediente(Items.SPIDER_EYE, 3)));
	}

	/** O que o altar acha do que foi colocado nele. */
	public enum Situacao {
		VAZIO, PRONTO, FALTA_MANIFESTACAO, FALTA_ELEMENTO, DESCONHECIDA,
		FALTAM_INGREDIENTES, SEM_GRIMORIO, JA_CONHECE, GRIMORIO_CHEIO, SEM_TINTA;

		public String chave() {
			return "altar.magia.situacao." + name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	/** Resultado da avaliação. elemento/manifestacao podem ser null se não reconhecidos. */
	public record Resultado(Situacao situacao, Elemento elemento, Manifestacao manifestacao, Map<Item, Integer> necessario) {
		public Feitico feitico() {
			return elemento != null && manifestacao != null ? new Feitico(elemento, manifestacao) : null;
		}
	}

	public static Resultado avaliar(ItemStack grimorio, List<ItemStack> ingredientes, ItemStack tinta) {
		Map<Item, Integer> tem = somar(ingredientes);
		if (tem.isEmpty()) return new Resultado(Situacao.VAZIO, null, null, Map.of());

		for (Elemento e : ELEMENTOS.keySet()) {
			for (Manifestacao m : MANIFESTACOES.keySet()) {
				Map<Item, Integer> precisa = juntar(ELEMENTOS.get(e), MANIFESTACOES.get(m));
				if (!precisa.keySet().equals(tem.keySet())) continue;

				Feitico feitico = new Feitico(e, m);
				Situacao s;
				if (precisa.entrySet().stream().anyMatch(x -> tem.get(x.getKey()) < x.getValue())) {
					s = Situacao.FALTAM_INGREDIENTES;
				} else if (!(grimorio.getItem() instanceof GrimorioItem)) {
					s = Situacao.SEM_GRIMORIO;
				} else if (GrimorioItem.dados(grimorio).conhece(feitico)) {
					s = Situacao.JA_CONHECE;
				} else if (GrimorioItem.dados(grimorio).cheio()) {
					s = Situacao.GRIMORIO_CHEIO;
				} else if (!tinta.isOf(TINTA) || tinta.getCount() < TINTA_POR_FEITICO) {
					s = Situacao.SEM_TINTA;
				} else {
					s = Situacao.PRONTO;
				}
				return new Resultado(s, e, m, precisa);
			}
		}

		// Reconheceu só uma metade?
		for (Elemento e : ELEMENTOS.keySet()) {
			if (juntar(ELEMENTOS.get(e), List.of()).keySet().equals(tem.keySet())) {
				return new Resultado(Situacao.FALTA_MANIFESTACAO, e, null, Map.of());
			}
		}
		for (Manifestacao m : MANIFESTACOES.keySet()) {
			if (juntar(List.of(), MANIFESTACOES.get(m)).keySet().equals(tem.keySet())) {
				return new Resultado(Situacao.FALTA_ELEMENTO, null, m, Map.of());
			}
		}
		return new Resultado(Situacao.DESCONHECIDA, null, null, Map.of());
	}

	private static Map<Item, Integer> somar(List<ItemStack> stacks) {
		Map<Item, Integer> total = new LinkedHashMap<>();
		for (ItemStack stack : stacks) {
			if (!stack.isEmpty()) total.merge(stack.getItem(), stack.getCount(), Integer::sum);
		}
		return total;
	}

	private static Map<Item, Integer> juntar(List<Ingrediente> a, List<Ingrediente> b) {
		Map<Item, Integer> total = new LinkedHashMap<>();
		for (Ingrediente i : a) total.merge(i.item(), i.quantidade(), Integer::sum);
		for (Ingrediente i : b) total.merge(i.item(), i.quantidade(), Integer::sum);
		return total;
	}
}
