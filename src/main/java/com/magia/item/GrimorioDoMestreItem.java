package com.magia.item;

import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.Manifestacao;
import com.magia.feitico.Modificador;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Item de debug, só no criativo: um grimório que sempre tem todos os feitiços da matriz,
 * em todas as variações de modificadores.
 */
public class GrimorioDoMestreItem extends GrimorioItem {
	public static final List<Feitico> TODOS;
	static {
		List<Feitico> lista = new ArrayList<>();
		// Cada um dos 60 feitiços em todas as combinações de modificadores que servem para ele
		for (Elemento e : Elemento.values()) {
			for (Manifestacao m : Manifestacao.values()) {
				List<Modificador> validos = new ArrayList<>();
				for (Modificador mod : Modificador.values()) {
					if (mod != Modificador.NENHUM && mod.serveEm(m)) validos.add(mod);
				}
				List<List<Modificador>> combinacoes = new ArrayList<>();
				for (int mascara = 0; mascara < (1 << validos.size()); mascara++) {
					List<Modificador> c = new ArrayList<>();
					for (int b = 0; b < validos.size(); b++) if ((mascara & (1 << b)) != 0) c.add(validos.get(b));
					combinacoes.add(c);
				}
				combinacoes.sort(java.util.Comparator.comparingInt(List::size));   // sem modificador primeiro
				for (List<Modificador> c : combinacoes) lista.add(new Feitico(e, m, c));
			}
		}
		TODOS = List.copyOf(lista);
	}

	public GrimorioDoMestreItem(Settings settings) {
		super(settings);
	}

	/** Os feitiços são sempre todos; do componente só vale qual está selecionado. */
	public static GrimorioData completar(GrimorioData salvo) {
		return new GrimorioData(TODOS, salvo.selecionado());
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.grimorio_do_mestre.debug").formatted(Formatting.RED));
		super.appendTooltip(stack, contexto, linhas, tipo);
		linhas.add(Text.translatable("tooltip.magia.grimorio_do_mestre.piada").formatted(Formatting.DARK_PURPLE, Formatting.ITALIC));
	}
}
