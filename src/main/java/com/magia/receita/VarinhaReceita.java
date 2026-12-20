package com.magia.receita;

import com.magia.item.BastaoItem;
import com.magia.item.VarinhaItem;
import com.magia.varinha.Gema;
import com.magia.varinha.VarinhaData;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

/**
 * Monta a varinha na diagonal:
 *         [Gema]
 *     [Ponta]
 * [Cabo]
 */
public class VarinhaReceita extends SpecialCraftingRecipe {
	public VarinhaReceita(CraftingRecipeCategory categoria) {
		super(categoria);
	}

	private static VarinhaData encontrar(CraftingRecipeInput entrada) {
		int largura = entrada.getWidth();
		int ocupados = 0;
		int gx = -1, gy = -1;
		Gema gema = null;
		for (int i = 0; i < entrada.getSize(); i++) {
			ItemStack stack = entrada.getStackInSlot(i);
			if (stack.isEmpty()) continue;
			ocupados++;
			Gema esta = Gema.doItem(stack);
			if (esta != null) {
				if (gema != null) return null;  // duas gemas
				gema = esta;
				gx = i % largura;
				gy = i / largura;
			}
		}
		if (ocupados != 3 || gema == null) return null;

		ItemStack ponta = pegar(entrada, gx - 1, gy + 1);
		ItemStack cabo = pegar(entrada, gx - 2, gy + 2);
		if (!(ponta.getItem() instanceof BastaoItem) || !(cabo.getItem() instanceof BastaoItem)) return null;

		return new VarinhaData(BastaoItem.madeira(cabo), BastaoItem.madeira(ponta), gema);
	}

	private static ItemStack pegar(CraftingRecipeInput entrada, int x, int y) {
		if (x < 0 || y < 0 || x >= entrada.getWidth() || y >= entrada.getHeight()) return ItemStack.EMPTY;
		return entrada.getStackInSlot(x + y * entrada.getWidth());
	}

	@Override
	public boolean matches(CraftingRecipeInput entrada, World world) {
		return encontrar(entrada) != null;
	}

	@Override
	public ItemStack craft(CraftingRecipeInput entrada, RegistryWrapper.WrapperLookup registros) {
		VarinhaData dados = encontrar(entrada);
		return dados == null ? ItemStack.EMPTY : VarinhaItem.criar(dados);
	}

	@Override
	public boolean fits(int largura, int altura) {
		return largura >= 3 && altura >= 3;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ModReceitas.VARINHA;
	}
}
