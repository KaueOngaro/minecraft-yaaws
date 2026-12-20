package com.magia.item;

import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.Manifestacao;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Item de debug, só no criativo: um grimório que sempre tem todos os feitiços da matriz.
 */
public class GrimorioDoMestreItem extends GrimorioItem {
	public static final List<Feitico> TODOS;
	static {
		List<Feitico> lista = new ArrayList<>();
		for (Elemento e : Elemento.values()) {
			for (Manifestacao m : Manifestacao.values()) lista.add(new Feitico(e, m));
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
