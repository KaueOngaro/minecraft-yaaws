package com.magia.client;

import com.magia.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/**
 * Desenha a barra de mana: uma barra azul vertical ao lado direito da barra de itens.
 * (Acima da barra de itens já ficam corações, fome e experiência, então ali não sobra espaço.)
 */
public class ManaHud {
	private static final int LARGURA = 6;
	private static final int ALTURA = 22;   // mesma altura da barra de itens

	private static final int COR_BORDA = 0xFF1A1030;
	private static final int COR_FUNDO = 0xFF2A2350;
	private static final int COR_MANA = 0xFF3A7BFF;
	private static final int COR_MANA_CLARA = 0xFF8FC0FF;

	private static float manaSuave = 100f;  // para a barra deslizar em vez de pular

	public static void registrar() {
		HudRenderCallback.EVENT.register(ManaHud::desenhar);
	}

	private static void desenhar(DrawContext ctx, RenderTickCounter contador) {
		MinecraftClient cliente = MinecraftClient.getInstance();
		if (cliente.player == null || cliente.options.hudHidden || cliente.player.isSpectator()) {
			return;
		}

		int largTela = ctx.getScaledWindowWidth();
		int altTela = ctx.getScaledWindowHeight();
		// A barra de itens tem 182 de largura, centralizada, no fundo da tela
		int x = largTela / 2 + 91 + 4;
		int y = altTela - ALTURA;

		manaSuave += (ManaCliente.mana - manaSuave) * 0.25f;
		float fracao = Math.max(0f, Math.min(1f, manaSuave / ManaCliente.maximo));
		int alturaCheia = Math.round((ALTURA - 2) * fracao);

		// Borda e fundo
		ctx.fill(x, y, x + LARGURA, y + ALTURA, COR_BORDA);
		ctx.fill(x + 1, y + 1, x + LARGURA - 1, y + ALTURA - 1, COR_FUNDO);

		// Mana (enche de baixo para cima)
		int cor = COR_MANA;
		if (fracao >= 0.999f) {
			// Cheia: pulsa com um brilho
			double onda = (Math.sin(System.currentTimeMillis() / 250.0) + 1) / 2;
			cor = misturar(COR_MANA, COR_MANA_CLARA, (float) onda * 0.6f);
		}
		int topo = y + ALTURA - 1 - alturaCheia;
		ctx.fill(x + 1, topo, x + LARGURA - 1, y + ALTURA - 1, cor);
		if (alturaCheia > 0) {
			ctx.fill(x + 1, topo, x + LARGURA - 1, topo + 1, COR_MANA_CLARA); // reflexo no topo
		}

		// Com a varinha na mão, mostra o número
		if (cliente.player.isHolding(ModItems.VARINHA)) {
			String texto = String.valueOf((int) ManaCliente.mana);
			ctx.drawTextWithShadow(cliente.textRenderer, texto, x + LARGURA + 2, y + ALTURA - 9, COR_MANA_CLARA);
		}
	}

	private static int misturar(int a, int b, float t) {
		int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
		int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
		int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}
}
