package com.magia.item;

import com.magia.feitico.GrimorioData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * O grimório: o livro onde o mago escreve os feitiços que aprendeu no altar.
 * Basta carregar no inventário: ele aparece pendurado na cintura e a varinha lança o feitiço selecionado.
 */
public class GrimorioItem extends Item {
	public GrimorioItem(Settings settings) {
		super(settings);
	}

	public static GrimorioData dados(ItemStack stack) {
		GrimorioData salvo = stack.getOrDefault(ModComponents.GRIMORIO, GrimorioData.VAZIO).comBasicos();
		return stack.getItem() instanceof GrimorioDoMestreItem ? GrimorioDoMestreItem.completar(salvo) : salvo;
	}

	/**
	 * O grimório que vale agora (para abrir o livro, conjurar e desenhar na cintura):
	 * 1. o que está na mão (principal, depois secundária);
	 * 2. senão, o do inventário com mais feitiços (o do Mestre dos Magos ganha de todos).
	 */
	public static ItemStack encontrar(PlayerEntity jogador) {
		if (jogador.getMainHandStack().getItem() instanceof GrimorioItem) return jogador.getMainHandStack();
		if (jogador.getOffHandStack().getItem() instanceof GrimorioItem) return jogador.getOffHandStack();
		ItemStack melhor = ItemStack.EMPTY;
		int mais = -1;
		PlayerInventory inventario = jogador.getInventory();
		for (int i = 0; i < inventario.size(); i++) {
			ItemStack stack = inventario.getStack(i);
			if (!(stack.getItem() instanceof GrimorioItem)) continue;
			int quantos = dados(stack).feiticos().size();
			if (quantos > mais) {
				melhor = stack;
				mais = quantos;
			}
		}
		return melhor;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		GrimorioData d = dados(stack);
		linhas.add(Text.translatable("tooltip.magia.grimorio.paginas", d.feiticos().size()).formatted(Formatting.GRAY));
		d.atual().ifPresent(f -> {
			MutableText linha = Text.translatable("tooltip.magia.grimorio.preparado", f.nome()).formatted(Formatting.GOLD);
			if (!f.desvendado()) linha.append(Text.translatable("tooltip.magia.nao_desvendado").formatted(Formatting.DARK_GRAY));
			linhas.add(linha);
		});
		linhas.add(Text.translatable("tooltip.magia.grimorio.dica").formatted(Formatting.DARK_GRAY));
	}
}
