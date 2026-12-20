package com.magia.client;

import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.SelecionarFeiticoPayload;
import com.magia.item.GrimorioItem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PageTurnWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * O grimório aberto: uma página de livro (igual à do Minecraft) com a lista de feitiços.
 * Clicar num feitiço deixa ele ativo.
 */
public class GrimorioScreen extends Screen {
	private static final Identifier LIVRO = Identifier.ofVanilla("textures/gui/book.png");
	private static final int LARGURA_LIVRO = 192;
	private static final int POR_PAGINA = 6;
	private static final int ALTURA_ITEM = 19;
	private static final int TINTA = 0xFF2A1A0A, TINTA_CLARA = 0xFF6E5A40, DOURADO = 0xFFA8781F;

	private final KeyBinding tecla;
	private int pagina = 0;
	private PageTurnWidget anterior, proxima;

	public GrimorioScreen(KeyBinding tecla) {
		super(Text.translatable("tela.magia.grimorio"));
		this.tecla = tecla;
	}

	private GrimorioData dados() {
		ItemStack grimorio = client.player == null ? ItemStack.EMPTY : GrimorioItem.encontrar(client.player);
		return grimorio.isEmpty() ? null : GrimorioItem.dados(grimorio);
	}

	private int paginas(GrimorioData d) {
		return Math.max(1, (d.feiticos().size() + POR_PAGINA - 1) / POR_PAGINA);
	}

	@Override
	protected void init() {
		GrimorioData d = dados();
		if (d != null) pagina = d.indiceAtual() / POR_PAGINA;   // abre na página do feitiço ativo
		int esquerda = (width - LARGURA_LIVRO) / 2;
		addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> close())
				.dimensions(width / 2 - 100, 196, 200, 20).build());
		proxima = addDrawableChild(new PageTurnWidget(esquerda + 116, 159, true, b -> virar(1), true));
		anterior = addDrawableChild(new PageTurnWidget(esquerda + 43, 159, false, b -> virar(-1), true));
	}

	private void virar(int lado) {
		GrimorioData d = dados();
		if (d != null) pagina = Math.max(0, Math.min(paginas(d) - 1, pagina + lado));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		ctx.drawTexture(LIVRO, (width - LARGURA_LIVRO) / 2, 2, 0, 0, LARGURA_LIVRO, LARGURA_LIVRO);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		GrimorioData d = dados();
		if (d == null) {
			close();
			return;
		}
		pagina = Math.min(pagina, paginas(d) - 1);
		anterior.visible = pagina > 0;
		proxima.visible = pagina < paginas(d) - 1;
		super.render(ctx, mouseX, mouseY, delta);

		int esquerda = (width - LARGURA_LIVRO) / 2;
		int tx = esquerda + 36, largura = 114;

		// Cabeçalho
		Text numero = Text.translatable("book.pageIndicator", pagina + 1, paginas(d));
		ctx.drawText(textRenderer, numero, tx + largura - textRenderer.getWidth(numero), 18, TINTA_CLARA, false);
		Text titulo = Text.translatable("tela.magia.grimorio.titulo");
		ctx.drawText(textRenderer, titulo, tx, 18, TINTA, false);

		List<Feitico> feiticos = d.feiticos();
		if (feiticos.isEmpty()) {
			for (var linha : textRenderer.wrapLines(Text.translatable("tela.magia.grimorio.vazio"), largura)) {
				ctx.drawText(textRenderer, linha, tx, 40, TINTA_CLARA, false);
			}
			return;
		}

		int apontado = apontado(mouseX, mouseY, feiticos.size());
		for (int i = pagina * POR_PAGINA; i < Math.min(feiticos.size(), (pagina + 1) * POR_PAGINA); i++) {
			Feitico f = feiticos.get(i);
			int y = 32 + (i - pagina * POR_PAGINA) * ALTURA_ITEM;
			boolean ativo = i == d.indiceAtual();
			if (i == apontado) ctx.fill(tx - 2, y - 2, tx + largura, y + ALTURA_ITEM - 3, 0x30805020);
			if (ativo) ctx.fill(tx - 2, y - 2, tx - 1, y + ALTURA_ITEM - 3, DOURADO);

			// Bolinha na cor do elemento
			Integer cor = f.elemento().cor.getColorValue();
			ctx.fill(tx + 1, y + 1, tx + 7, y + 7, 0xFF000000 | 0x2A1A0A);
			ctx.fill(tx + 2, y + 2, tx + 6, y + 6, 0xFF000000 | (cor == null ? 0xFFFFFF : cor));

			Text nome = Text.literal(f.nome().getString());   // sem cor: tinta escura no pergaminho
			ctx.drawText(textRenderer, nome, tx + 10, y, ativo ? DOURADO : TINTA, false);
			Text detalhe = f.desvendado()
					? Text.literal(f.combinacao().getString())
					: Text.translatable("tela.magia.grimorio.nao_desvendado");
			ctx.getMatrices().push();
			ctx.getMatrices().translate(tx + 10, y + 9, 0);
			ctx.getMatrices().scale(0.75f, 0.75f, 1f);
			ctx.drawText(textRenderer, detalhe, 0, 0, TINTA_CLARA, false);
			ctx.getMatrices().pop();
		}
	}

	/** Qual feitiço da página está sob o mouse (-1 se nenhum). */
	private int apontado(double mouseX, double mouseY, int total) {
		int tx = (width - LARGURA_LIVRO) / 2 + 36;
		if (mouseX < tx - 2 || mouseX > tx + 114) return -1;
		int linha = (int) Math.floor((mouseY - 30) / ALTURA_ITEM);
		if (mouseY < 30 || linha >= POR_PAGINA) return -1;
		int indice = pagina * POR_PAGINA + linha;
		return indice < total ? indice : -1;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int botao) {
		GrimorioData d = dados();
		if (d != null) {
			int i = apontado(mouseX, mouseY, d.feiticos().size());
			if (i >= 0) {
				if (i != d.indiceAtual()) ClientPlayNetworking.send(new SelecionarFeiticoPayload(i));
				client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.4f));
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, botao);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (tecla != null && tecla.matchesKey(keyCode, scanCode)) {   // R de novo fecha
			close();
			return true;
		}
		if (keyCode == 266) { virar(-1); return true; }   // Page Up
		if (keyCode == 267) { virar(1); return true; }    // Page Down
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
