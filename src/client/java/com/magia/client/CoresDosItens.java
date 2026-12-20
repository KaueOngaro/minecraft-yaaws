package com.magia.client;

import com.magia.item.BastaoItem;
import com.magia.item.EssenciaItem;
import com.magia.item.ModItems;
import com.magia.item.VarinhaItem;
import com.magia.varinha.VarinhaData;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

/**
 * Pinta as camadas das texturas com a cor da madeira e da gema.
 * Camadas da varinha: 0 = cabo, 1 = ponta, 2 = anel dourado (sem cor), 3 = gema.
 */
public class CoresDosItens {
	public static void registrar() {
		ColorProviderRegistry.ITEM.register((stack, camada) -> {
			VarinhaData d = VarinhaItem.dados(stack);
			return switch (camada) {
				case 0 -> opaco(d.cabo().cor);
				case 1 -> opaco(d.ponta().cor);
				case 3 -> opaco(d.gema().cor);
				default -> -1;  // -1 = não pintar
			};
		}, ModItems.VARINHA);

		ColorProviderRegistry.ITEM.register((stack, camada) ->
				camada == 0 ? opaco(BastaoItem.madeira(stack).cor) : -1, ModItems.BASTAO);

		// Essência: o líquido (camada 0) tem a cor do mob
		ColorProviderRegistry.ITEM.register((stack, camada) ->
				camada == 0 ? EssenciaItem.essencia(stack).map(e -> opaco(e.cor())).orElse(-1) : -1,
				ModItems.ESSENCIA);
	}

	private static int opaco(int rgb) {
		return 0xFF000000 | rgb;
	}
}
