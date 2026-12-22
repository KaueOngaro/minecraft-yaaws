package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.feitico.Feitico;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * O visual de "livro de couro com pergaminho" usado no grimório, na bancada e no altar.
 */
public class EstiloLivro {
	public static final int TINTA = 0xFF2A1A0A, TINTA_CLARA = 0xFF6E5A40, DOURADO = 0xFF9A6A10, OURO = 0xFFF2C14E;
	private static final int COURO = 0xFF4A2412, COURO_ESCURO = 0xFF2A1208, COURO_CLARO = 0xFF6A3A1C;
	private static final Identifier PERGAMINHO = Magia.id("textures/gui/pergaminho.png");

	/** Cor de cada elemento nos marcadores e no fundo dos ícones. */
	public static final Map<Elemento, Integer> CORES = new EnumMap<>(Elemento.class);
	static {
		CORES.put(Elemento.FOGO, 0xB8401C);
		CORES.put(Elemento.AGUA, 0x2A5FA8);
		CORES.put(Elemento.AR, 0x8A9AA4);
		CORES.put(Elemento.TERRA, 0x7A5A30);
		CORES.put(Elemento.TROVAO, 0xC8A818);
		CORES.put(Elemento.GELO, 0x5AB4D0);
		CORES.put(Elemento.NATUREZA, 0x3A8A30);
		CORES.put(Elemento.LUZ, 0xD8C880);
		CORES.put(Elemento.NECROMANCIA, 0x5A2A6A);
		CORES.put(Elemento.VAZIO, 0x2A1040);
	}

	// ---------- Livro aberto ----------

	/**
	 * Livro aberto com duas páginas: a esquerda em (x, y, larguraEsq, altura) e a direita logo depois
	 * de uma lombada de "lombada" pixels. A capa de couro sobra 6 pixels em volta.
	 */
	public static void livro(DrawContext ctx, int x, int y, int larguraEsq, int lombada, int larguraDir, int altura) {
		int x1 = x + larguraEsq + lombada + larguraDir;
		// Capa
		ctx.fill(x - 7, y - 7, x1 + 7, y + altura + 7, 0xFF1A0A04);
		ctx.fill(x - 6, y - 6, x1 + 6, y + altura + 6, COURO);
		ctx.fill(x - 6, y - 6, x1 + 6, y - 5, COURO_CLARO);
		ctx.fill(x - 6, y - 6, x - 5, y + altura + 6, COURO_CLARO);
		ctx.fill(x - 6, y + altura + 5, x1 + 6, y + altura + 6, COURO_ESCURO);
		ctx.fill(x1 + 5, y - 6, x1 + 6, y + altura + 6, COURO_ESCURO);
		cantoneiras(ctx, x - 7, y - 7, x1 + 7, y + altura + 7);
		// Folhas por baixo (borda das páginas)
		ctx.fill(x + 1, y + altura, x1 - 1, y + altura + 2, 0xFFC0A870);
		// Páginas
		pagina(ctx, x, y, larguraEsq, altura, true);
		pagina(ctx, x + larguraEsq + lombada, y, larguraDir, altura, false);
		// Lombada
		ctx.fill(x + larguraEsq, y - 2, x + larguraEsq + lombada, y + altura + 2, COURO_ESCURO);
	}

	/** Uma página solta de pergaminho (com sombra do lado da lombada). */
	public static void pagina(DrawContext ctx, int x, int y, int largura, int altura, boolean lombadaADireita) {
		for (int ty = 0; ty < altura; ty += 64) {
			for (int tx = 0; tx < largura; tx += 64) {
				int w = Math.min(64, largura - tx), h = Math.min(64, altura - ty);
				ctx.drawTexture(PERGAMINHO, x + tx, y + ty, 0, 0, w, h, 64, 64);
			}
		}
		// Sombra perto da lombada
		for (int i = 0; i < 10; i++) {
			int a = (int) (0x50 * (1 - i / 10f));
			int sx = lombadaADireita ? x + largura - 1 - i : x + i;
			ctx.fill(sx, y, sx + 1, y + altura, (a << 24) | 0x5A3A10);
		}
		// Beiradas levemente escuras e filete
		ctx.fill(x, y, x + largura, y + 1, 0x40000000);
		ctx.fill(x, y + altura - 1, x + largura, y + altura, 0x40000000);
		ctx.fill(x + 3, y + 3, x + largura - 3, y + 4, 0x608A6A38);
		ctx.fill(x + 3, y + altura - 4, x + largura - 3, y + altura - 3, 0x608A6A38);
		ctx.fill(x + 3, y + 3, x + 4, y + altura - 3, 0x608A6A38);
		ctx.fill(x + largura - 4, y + 3, x + largura - 3, y + altura - 3, 0x608A6A38);
	}

	private static void cantoneiras(DrawContext ctx, int x0, int y0, int x1, int y1) {
		for (int i = 0; i < 9; i++) {
			int t = 9 - i;
			ctx.fill(x0, y0 + i, x0 + t, y0 + i + 1, i % 3 == 2 ? 0xFF8A6018 : 0xFFD8A840);
			ctx.fill(x1 - t, y0 + i, x1, y0 + i + 1, i % 3 == 2 ? 0xFF8A6018 : 0xFFD8A840);
			ctx.fill(x0, y1 - i - 1, x0 + t, y1 - i, i % 3 == 2 ? 0xFF8A6018 : 0xFFD8A840);
			ctx.fill(x1 - t, y1 - i - 1, x1, y1 - i, i % 3 == 2 ? 0xFF8A6018 : 0xFFD8A840);
		}
	}

	// ---------- Peças ----------

	/** Espaço de item afundado no pergaminho. "tamanho" inclui a borda (18 normal, 26 resultado). */
	public static void slot(DrawContext ctx, int x, int y, int tamanho, boolean destaque) {
		if (destaque) ctx.fill(x - 1, y - 1, x + tamanho + 1, y + tamanho + 1, 0xFFB08A30);
		ctx.fill(x, y, x + tamanho, y + tamanho, 0xFF7A5A30);
		ctx.fill(x + 1, y + 1, x + tamanho, y + tamanho, 0xFFF4E8C8);
		ctx.fill(x + 1, y + 1, x + tamanho - 1, y + tamanho - 1, 0xFFB89C68);
		ctx.fill(x + 1, y + 1, x + tamanho - 1, y + 2, 0x30000000);
	}

	/** Véu de pergaminho por cima de um ícone fantasma (o que vai num espaço vazio). */
	public static void veu(DrawContext ctx, int x, int y) {
		ctx.getMatrices().push();
		ctx.getMatrices().translate(0, 0, 250);
		ctx.fill(x, y, x + 16, y + 16, 0xA8B89C68);
		ctx.getMatrices().pop();
	}

	public static void ornamento(DrawContext ctx, int x, int y, int largura) {
		ctx.fill(x, y, x + largura, y + 1, 0x808A6A38);
		int meio = x + largura / 2;
		ctx.fill(meio - 2, y - 1, meio + 2, y + 2, 0xFF8A6A38);
	}

	public static void setaDireita(DrawContext ctx, int x, int y, int comprimento) {
		ctx.fill(x, y - 1, x + comprimento, y + 1, TINTA_CLARA);
		for (int i = 0; i < 4; i++) ctx.fill(x + comprimento + i, y - 3 + i, x + comprimento + i + 1, y + 3 - i, TINTA_CLARA);
	}

	public static void setaBaixo(DrawContext ctx, int x, int y, int comprimento) {
		ctx.fill(x - 1, y, x + 1, y + comprimento, TINTA_CLARA);
		for (int i = 0; i < 4; i++) ctx.fill(x - 3 + i, y + comprimento + i, x + 3 - i, y + comprimento + i + 1, TINTA_CLARA);
	}

	/** Linha tracejada vertical (divisória). */
	public static void divisoria(DrawContext ctx, int x, int y0, int y1) {
		for (int y = y0; y < y1; y += 3) ctx.fill(x, y, x + 1, y + 2, 0x808A6A38);
	}

	/** Botão de couro. */
	public static void botao(DrawContext ctx, int x0, int y0, int x1, int y1, Text texto, boolean sob, boolean ativo) {
		ctx.fill(x0, y0, x1, y1, 0xFF2A1208);
		int fundo = !ativo ? 0xFF7A6450 : sob ? 0xFF7A4420 : 0xFF5A2E14;
		ctx.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, fundo);
		ctx.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, 0x30FFFFFF);
		var fonte = MinecraftClient.getInstance().textRenderer;
		int tx = x0 + (x1 - x0 - fonte.getWidth(texto)) / 2, ty = y0 + (y1 - y0 - 8) / 2;
		ctx.drawText(fonte, texto, tx, ty, ativo ? 0xFFECDCB0 : 0xFFB8A890, false);
	}

	/** Botão do Minecraft com cara de couro (mantém clique, foco e narração). */
	public static class BotaoDeCouro extends ButtonWidget {
		public BotaoDeCouro(int x, int y, int largura, int altura, Text texto, PressAction acao) {
			super(x, y, largura, altura, texto, acao, DEFAULT_NARRATION_SUPPLIER);
		}

		@Override
		protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
			botao(ctx, getX(), getY(), getX() + getWidth(), getY() + getHeight(), getMessage(), isHovered(), active);
		}
	}

	// ---------- Texto ----------

	/**
	 * Escurece as cores de um texto para ficar legível no pergaminho
	 * (texto sem cor vira tinta; cores claras viram a versão "escrita à mão").
	 */
	public static Text tinta(Text texto) {
		MutableText saida = Text.empty();
		texto.visit((estilo, pedaco) -> {
			TextColor cor = estilo.getColor();
			int rgb = cor == null ? (TINTA & 0xFFFFFF) : escurecer(cor.getRgb());
			saida.append(Text.literal(pedaco).setStyle(estilo.withColor(rgb)));
			return Optional.empty();
		}, Style.EMPTY);
		return saida;
	}

	private static int escurecer(int rgb) {
		int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
		float lum = (0.3f * r + 0.59f * g + 0.11f * b) / 255f;
		float f = lum > 0.6f ? 0.45f : lum > 0.35f ? 0.6f : 0.85f;
		return ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
	}

	// ---------- Ícone de feitiço ----------

	/**
	 * Ícone de um feitiço, montado na hora: fundo texturizado do elemento + símbolo da manifestação
	 * com sombra, numa moldura com relevo. 16 imagens cobrem as 60 combinações.
	 */
	public static void iconeFeitico(DrawContext ctx, Feitico f, int x, int y, int tamanho) {
		int cor = CORES.get(f.elemento());
		// Moldura com relevo
		ctx.fill(x, y, x + tamanho, y + tamanho, 0xFF1A0A04);
		ctx.fill(x + 1, y + 1, x + tamanho - 1, y + tamanho - 1, 0xFF000000 | misturar(cor, 0xFFFFFF, 0.35f));
		ctx.fill(x + 2, y + 2, x + tamanho - 1, y + tamanho - 1, 0xFF000000 | misturar(cor, 0x000000, 0.55f));
		// Fundo texturizado do elemento
		int i0 = 2, lado = tamanho - 4;
		ctx.drawTexture(Magia.id("textures/gui/fundo/" + f.elemento().id + ".png"), x + i0, y + i0, lado, lado, 0, 0, 16, 16, 16, 16);
		// Vinheta nas bordas
		ctx.fill(x + i0, y + i0, x + i0 + lado, y + i0 + 1, 0x50000000);
		ctx.fill(x + i0, y + i0 + lado - 1, x + i0 + lado, y + i0 + lado, 0x60000000);
		ctx.fill(x + i0, y + i0, x + i0 + 1, y + i0 + lado, 0x50000000);
		ctx.fill(x + i0 + lado - 1, y + i0, x + i0 + lado, y + i0 + lado, 0x60000000);
		// Símbolo da manifestação: sombra e depois o traço claro
		Identifier glifo = Magia.id("textures/gui/manifestacao/" + f.manifestacao().id + ".png");
		int margem = Math.max(2, tamanho / 7), g = tamanho - 2 * margem;
		ctx.setShaderColor(0f, 0f, 0f, 0.6f);
		ctx.drawTexture(glifo, x + margem + 1, y + margem + 1, g, g, 0, 0, 16, 16, 16, 16);
		int clara = misturar(cor, 0xFFF8E8, 0.82f);
		ctx.setShaderColor(((clara >> 16) & 255) / 255f, ((clara >> 8) & 255) / 255f, (clara & 255) / 255f, 1f);
		ctx.drawTexture(glifo, x + margem, y + margem, g, g, 0, 0, 16, 16, 16, 16);
		ctx.setShaderColor(1f, 1f, 1f, 1f);
		// Modificadores ligados: um losango colorido para cada, na borda de cima, da direita para a esquerda
		int r = Math.max(1, tamanho / 9);
		int cx = x + tamanho - r - 2, cy = y + r + 2;
		for (com.magia.feitico.Modificador mod : f.ativos()) {
			losango(ctx, cx, cy, r, 0xFF000000 | mod.cor);
			cx -= 2 * r + 3;
		}
	}

	private static void losango(DrawContext ctx, int cx, int cy, int r, int cor) {
		for (int dy = -r - 1; dy <= r + 1; dy++) {   // contorno escuro
			int w = r + 1 - Math.abs(dy);
			ctx.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, 0xFF1A0A04);
		}
		for (int dy = -r; dy <= r; dy++) {
			int w = r - Math.abs(dy);
			ctx.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, cor);
		}
	}

	/** Ícone de um modificador: moldura na cor dele e o símbolo claro por cima. */
	public static void iconeModificador(DrawContext ctx, com.magia.feitico.Modificador mod, int x, int y, int tamanho) {
		int cor = mod.cor;
		ctx.fill(x, y, x + tamanho, y + tamanho, 0xFF1A0A04);
		ctx.fill(x + 1, y + 1, x + tamanho - 1, y + tamanho - 1, 0xFF000000 | misturar(cor, 0xFFFFFF, 0.3f));
		ctx.fill(x + 2, y + 2, x + tamanho - 1, y + tamanho - 1, 0xFF000000 | misturar(cor, 0x000000, 0.55f));
		Identifier glifo = Magia.id("textures/gui/modificador/" + mod.id + ".png");
		int m = Math.max(1, tamanho / 8), g = tamanho - 2 * m;
		ctx.setShaderColor(0f, 0f, 0f, 0.6f);
		ctx.drawTexture(glifo, x + m + 1, y + m + 1, g, g, 0, 0, 16, 16, 16, 16);
		int clara = misturar(cor, 0xFFF8E8, 0.75f);
		ctx.setShaderColor(((clara >> 16) & 255) / 255f, ((clara >> 8) & 255) / 255f, (clara & 255) / 255f, 1f);
		ctx.drawTexture(glifo, x + m, y + m, g, g, 0, 0, 16, 16, 16, 16);
		ctx.setShaderColor(1f, 1f, 1f, 1f);
	}

	public static int misturar(int a, int b, float t) {
		int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
		int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return (r << 16) | (g << 8) | bl;
	}
}
