package com.magia.receita;

import com.magia.Magia;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Receitas especiais (que leem o tipo de madeira e a gema).
 */
public class ModReceitas {
	public static final RecipeSerializer<VarinhaReceita> VARINHA = Registry.register(
			Registries.RECIPE_SERIALIZER, Magia.id("montar_varinha"),
			new SpecialRecipeSerializer<>(VarinhaReceita::new));

	public static void registrar() {
		// Só carregar esta classe já registra as receitas acima
	}
}
