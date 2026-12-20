package com.magia.client;

import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.SelecionarFeiticoPayload;
import com.magia.item.GrimorioItem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.List;

/**
 * Roda de feitiços do grimório: os feitiços ficam em círculo, o mouse aponta e escolhe.
 * Abre segurando a tecla (solte para escolher) ou clicando com o grimório (clique para escolher).
 */
public class RodaDeFeiticos extends Screen {
	private static final int RAIO = 70;
	private static final int CAIXA = 22;

	private final KeyBinding tecla;   // tecla que abriu a roda (null se abriu pelo clique)
	private int apontado = -1;

	public RodaDeFeiticos(KeyBinding tecla) {
		super(Text.translatable("tela.magia.grimorio"));
		this.tecla = tecla;
	}

	private GrimorioData dados() {
		ItemStack grimorio = client.player == null ? ItemStack.EMPTY : GrimorioItem.encontrar(client.player);
		return grimorio.isEmpty() ? null : GrimorioItem.dados(grimorio);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		ctx.fillGradient(0, 0, width, height, 0x70100020, 0x90100020);   // escurece de leve, sem borrar
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		GrimorioData d = dados();
		if (d == null || d.feiticos().isEmpty()) {
			close();
			return;
		}
		List<Feitico> feiticos = d.feiticos();
		int cx = width / 2, cy = height / 2;
		apontado = calcularApontado(mouseX - cx, mouseY - cy, feiticos.size());

		// Círculo central
		ctx.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFFB98CFF);

		for (int i = 0; i < feiticos.size(); i++) {
			Feitico f = feiticos.get(i);
			double angulo = angulo(i, feiticos.size());
			int x = cx + (int) Math.round(Math.cos(angulo) * RAIO);
			int y = cy + (int) Math.round(Math.sin(angulo) * RAIO);
			boolean ativo = i == d.indiceAtual();
			boolean mira = i == apontado;
			int corElemento = 0xFF000000 | (f.elemento().cor.getColorValue() == null ? 0xFFFFFF : f.elemento().cor.getColorValue());
			int tamanho = mira ? CAIXA + 6 : CAIXA;
			int x0 = x - tamanho / 2, y0 = y - tamanho / 2;

			// Linha do centro até o feitiço apontado
			if (mira) linha(ctx, cx, cy, x, y, 0x80B98CFF);

			ctx.fill(x0 - 1, y0 - 1, x0 + tamanho + 1, y0 + tamanho + 1, ativo ? 0xFFF2C14E : 0xFF1A1030);
			ctx.fill(x0, y0, x0 + tamanho, y0 + tamanho, mira ? 0xF03B1A4E : 0xE0201030);
			int m = tamanho / 2 - 5;   // "gema" na cor do elemento
			ctx.fill(x - m, y - m, x + m, y + m, corElemento);
			ctx.fill(x - m, y - m, x + m, y - m + 2, 0x60FFFFFF);
			ctx.drawCenteredTextWithShadow(textRenderer, f.manifestacao().nome().getString().substring(0, 1), x, y - 4, 0xFFFFFFFF);

			Text nome = f.nome();
			int ty = y + tamanho / 2 + 3;
			if (Math.sin(angulo) < -0.5) ty = y - tamanho / 2 - 12;   // os de cima escrevem o nome acima
			ctx.drawCenteredTextWithShadow(textRenderer, nome, x, ty, 0xFFFFFFFF);
		}

		// No meio: detalhes do apontado
		int mostrar = apontado >= 0 ? apontado : d.indiceAtual();
		Feitico f = feiticos.get(mostrar);
		ctx.drawCenteredTextWithShadow(textRenderer, f.combinacao(), cx, cy + 10, 0xFFFFFFFF);
		if (!f.desvendado()) {
			ctx.drawCenteredTextWithShadow(textRenderer,
					Text.translatable("tela.magia.grimorio.nao_desvendado").formatted(Formatting.DARK_GRAY), cx, cy + 21, 0xFFFFFFFF);
		}
		Text dica = Text.translatable(tecla != null ? "tela.magia.grimorio.dica_tecla" : "tela.magia.grimorio.dica_clique");
		ctx.drawCenteredTextWithShadow(textRenderer, dica, cx, cy + RAIO + 40, 0xFFAAAAAA);
	}

	/** Ângulo do feitiço i: o primeiro em cima, os outros no sentido do relógio. */
	private static double angulo(int i, int total) {
		return -Math.PI / 2 + i * 2 * Math.PI / total;
	}

	/** Qual feitiço o mouse está apontando (-1 se está no centro). */
	private static int calcularApontado(double dx, double dy, int total) {
		if (dx * dx + dy * dy < 18 * 18) return -1;
		double a = Math.atan2(dy, dx) + Math.PI / 2;   // 0 = em cima
		double fatia = 2 * Math.PI / total;
		return Math.floorMod((int) Math.floor(a / fatia + 0.5), total);
	}

	private static void linha(DrawContext ctx, int x0, int y0, int x1, int y1, int cor) {
		int passos = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
		for (int p = 0; p <= passos; p += 2) {
			int x = (int) MathHelper.lerp((float) p / passos, x0, x1);
			int y = (int) MathHelper.lerp((float) p / passos, y0, y1);
			ctx.fill(x, y, x + 1, y + 1, cor);
		}
	}

	private void escolher() {
		GrimorioData d = dados();
		if (d != null && apontado >= 0 && apontado != d.indiceAtual()) {
			ClientPlayNetworking.send(new SelecionarFeiticoPayload(apontado));
		}
		close();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int botao) {
		if (apontado >= 0) {
			escolher();
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, botao);
	}

	@Override
	public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
		if (tecla != null && tecla.matchesKey(keyCode, scanCode)) {
			escolher();
			return true;
		}
		return super.keyReleased(keyCode, scanCode, modifiers);
	}
}
