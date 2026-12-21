package com.magia.client;

import net.minecraft.client.gui.DrawContext;

/**
 * Uma área de página com texto que rola: roda do mouse ou arrastando a barrinha de couro à direita.
 */
public class PaginaRolavel {
	/** Desenha o conteúdo a partir de (x, y) e devolve a altura total usada. */
	public interface Conteudo {
		int desenhar(DrawContext ctx, int x, int y, int largura);
	}

	private static final int LARGURA_BARRA = 4;
	private double rolagem = 0;
	private int x, y, largura, altura, alturaConteudo;
	private boolean arrastando = false;

	/** Largura que sobra para o texto (descontando a barra). */
	public static int larguraUtil(int largura) {
		return largura - LARGURA_BARRA - 3;
	}

	public void desenhar(DrawContext ctx, int x, int y, int largura, int altura, Conteudo conteudo) {
		this.x = x;
		this.y = y;
		this.largura = largura;
		this.altura = altura;
		ctx.enableScissor(x, y, x + largura, y + altura);
		alturaConteudo = conteudo.desenhar(ctx, x, y - (int) Math.round(rolagem), larguraUtil(largura));
		ctx.disableScissor();
		limitar();
		if (!temBarra()) return;

		int bx = x + largura - LARGURA_BARRA;
		ctx.fill(bx + 1, y, bx + LARGURA_BARRA - 1, y + altura, 0x408A6A38);          // trilho
		int alturaPegador = alturaPegador();
		int py = y + (int) Math.round((altura - alturaPegador) * rolagem / maximo());
		ctx.fill(bx, py, bx + LARGURA_BARRA, py + alturaPegador, 0xFF2A1208);           // pegador de couro
		ctx.fill(bx + 1, py + 1, bx + LARGURA_BARRA - 1, py + alturaPegador - 1, arrastando ? 0xFF7A4420 : 0xFF5A2E14);
		ctx.fill(bx + 1, py + 1, bx + LARGURA_BARRA - 1, py + 2, 0x40FFFFFF);
	}

	private boolean temBarra() {
		return alturaConteudo > altura;
	}

	private int maximo() {
		return Math.max(1, alturaConteudo - altura);
	}

	private int alturaPegador() {
		return Math.max(12, altura * altura / Math.max(1, alturaConteudo));
	}

	private void limitar() {
		rolagem = temBarra() ? Math.max(0, Math.min(maximo(), rolagem)) : 0;
	}

	private boolean dentro(double mx, double my) {
		return mx >= x && mx < x + largura && my >= y && my < y + altura;
	}

	public boolean rolar(double mx, double my, double quanto) {
		if (!dentro(mx, my) || !temBarra()) return false;
		rolagem -= quanto * 12;
		limitar();
		return true;
	}

	public boolean clicar(double mx, double my) {
		if (!temBarra() || mx < x + largura - LARGURA_BARRA - 2 || !dentro(mx, my)) return false;
		arrastando = true;
		arrastarPara(my);
		return true;
	}

	public boolean arrastar(double my) {
		if (!arrastando) return false;
		arrastarPara(my);
		return true;
	}

	public void soltar() {
		arrastando = false;
	}

	private void arrastarPara(double my) {
		double t = (my - y - alturaPegador() / 2.0) / Math.max(1, altura - alturaPegador());
		rolagem = t * maximo();
		limitar();
	}
}
