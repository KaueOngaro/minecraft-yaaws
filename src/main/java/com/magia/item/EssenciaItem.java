package com.magia.item;

import com.magia.essencia.Essencias;
import com.magia.essencia.Essencias.Essencia;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * Vidrinho de essência. Um item só para todos os mobs: o mob fica guardado no item
 * e o líquido é pintado com a cor dele.
 */
public class EssenciaItem extends Item {
	public EssenciaItem(Settings settings) {
		super(settings);
	}

	public static ItemStack criar(Essencia essencia, int quantidade) {
		ItemStack stack = new ItemStack(ModItems.ESSENCIA, quantidade);
		stack.set(ModComponents.ESSENCIA, essencia.id());
		return stack;
	}

	public static Optional<Essencia> essencia(ItemStack stack) {
		Identifier id = stack.get(ModComponents.ESSENCIA);
		return id == null ? Optional.empty() : Essencias.de(id);
	}

	@Override
	public Text getName(ItemStack stack) {
		return essencia(stack)
				.map(e -> (Text) Text.translatable("item.magia.essencia.de", e.tipo().getName()).formatted(e.raridade().cor))
				.orElse(Text.translatable("item.magia.essencia"));
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return super.hasGlint(stack)
				|| essencia(stack).map(e -> e.raridade() == Essencias.Raridade.CHEFE).orElse(false);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		essencia(stack).ifPresent(e -> {
			linhas.add(Text.translatable(e.raridade().chave()).formatted(e.raridade().cor));
			linhas.addAll(descricaoDoEfeito(e));
			linhas.add(Text.translatable("tooltip.magia.essencia.uso").formatted(Formatting.DARK_GRAY));
		});
	}

	/** "Efeito: ..." em verde, ou cinza com o aviso de adormecido. */
	public static List<Text> descricaoDoEfeito(Essencia e) {
		if (e.efeito().desperto) {
			return List.of(Text.translatable(e.efeito().chave()).formatted(Formatting.GREEN));
		}
		return List.of(
				Text.translatable(e.efeito().chave()).formatted(Formatting.DARK_GRAY),
				Text.translatable("tooltip.magia.adormecido").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
	}
}
