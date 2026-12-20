package com.magia.item;

import com.magia.feitico.Feitico;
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
		return stack.getOrDefault(ModComponents.GRIMORIO, GrimorioData.VAZIO);
	}

	/** Procura o grimório que o jogador carrega (mão secundária primeiro, depois o inventário). */
	public static ItemStack encontrar(PlayerEntity jogador) {
		if (jogador.getOffHandStack().getItem() instanceof GrimorioItem) return jogador.getOffHandStack();
		PlayerInventory inventario = jogador.getInventory();
		for (int i = 0; i < inventario.size(); i++) {
			ItemStack stack = inventario.getStack(i);
			if (stack.getItem() instanceof GrimorioItem) return stack;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		GrimorioData d = dados(stack);
		linhas.add(Text.translatable("tooltip.magia.grimorio.paginas", d.feiticos().size(), GrimorioData.CAPACIDADE)
				.formatted(Formatting.GRAY));
		for (int i = 0; i < d.feiticos().size(); i++) {
			Feitico f = d.feiticos().get(i);
			boolean ativo = i == d.indiceAtual();
			MutableText linha = Text.literal(ativo ? "▶ " : "   ").formatted(Formatting.GOLD).append(f.nome());
			if (!f.desvendado()) {
				linha.append(Text.translatable("tooltip.magia.nao_desvendado").formatted(Formatting.DARK_GRAY));
			}
			linhas.add(linha);
		}
		linhas.add(Text.translatable("tooltip.magia.grimorio.dica").formatted(Formatting.DARK_GRAY));
	}
}
