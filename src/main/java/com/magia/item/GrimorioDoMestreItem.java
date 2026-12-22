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
 * com todos os modificadores já escritos (é só ligar na página do feitiço).
 */
public class GrimorioDoMestreItem extends GrimorioItem {
	public static final List<Feitico> TODOS;
	static {
		List<Feitico> lista = new ArrayList<>();
		// Os 60 feitiços da matriz, cada um com todos os modificadores que servem para ele já escritos (e desligados)
		for (Elemento e : Elemento.MATRIZ) {
			for (Manifestacao m : Manifestacao.values()) {
				List<Modificador> validos = new ArrayList<>();
				for (Modificador mod : Modificador.values()) {
					if (mod != Modificador.NENHUM && mod.serveEm(m)) validos.add(mod);
				}
				lista.add(new Feitico(e, m, validos, List.of()));
			}
		}
		// e os três básicos (no fim, para não mudar a seleção de quem já usava o livro)
		lista.addAll(com.magia.feitico.GrimorioData.BASICOS);
		TODOS = List.copyOf(lista);
	}

	public GrimorioDoMestreItem(Settings settings) {
		super(settings);
	}

	/** Os feitiços são sempre todos; do componente valem qual está selecionado e quais modificadores estão ligados. */
	public static GrimorioData completar(GrimorioData salvo) {
		List<Feitico> lista = new ArrayList<>();
		for (Feitico f : TODOS) {
			List<Modificador> ligados = salvo.versaoDe(f).map(Feitico::ativos).orElse(List.of());
			lista.add(new Feitico(f.elemento(), f.manifestacao(), f.modificadores(), ligados));
		}
		return new GrimorioData(lista, salvo.selecionado());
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
