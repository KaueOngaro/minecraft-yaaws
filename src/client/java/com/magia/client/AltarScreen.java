package com.magia.client;

import com.magia.altar.AltarScreenHandler;
import com.magia.altar.ReceitasDoAltar;
import com.magia.altar.ReceitasDoAltar.Ingrediente;
import com.magia.altar.ReceitasDoAltar.Resultado;
import com.magia.altar.ReceitasDoAltar.Situacao;
import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.Manifestacao;
import com.magia.item.GrimorioItem;
import com.magia.item.ModItems;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Map;

/**
 * Tela do Altar Arcano: grimório à esquerda, reagentes no meio, tinta à direita,
 * botão Escrever e um painel ao lado com a prévia ou o livro de receitas.
 */
public class AltarScreen extends HandledScreen<AltarScreenHandler> {
	private static final int LARGURA_PAINEL = 170;
	private static final int ESPACO = 4;
	private static final int CINZA = 0xFFC6C6C6, CINZA_ESCURO = 0xFF555555, BRANCO = 0xFFFFFFFF,
			PRETO = 0xFF000000, FUNDO_SLOT = 0xFF8B8B8B, BORDA_SLOT = 0xFF373737;

	private static final ItemStack ICONE_GRIMORIO = new ItemStack(ModItems.GRIMORIO);
	private static final ItemStack ICONE_TINTA = new ItemStack(Items.LAPIS_LAZULI);
	private static final ItemStack ICONE_REAGENTE = new ItemStack(Items.BLAZE_ROD);

	private ButtonWidget botaoEscrever;
	private int rolagem = 0;  // rolagem do painel de receitas

	public AltarScreen(AltarScreenHandler handler, PlayerInventory inventario, Text titulo) {
		super(handler, inventario, titulo);
		backgroundWidth = 176;
		backgroundHeight = 166;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		x = (width - (backgroundWidth + ESPACO + LARGURA_PAINEL)) / 2;
		botaoEscrever = addDrawableChild(ButtonWidget.builder(
						Text.translatable("altar.magia.escrever"),
						b -> client.interactionManager.clickButton(handler.syncId, AltarScreenHandler.BOTAO_ESCREVER))
				.dimensions(x + 126, y + 34, 44, 18)
				.build());
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		botaoEscrever.active = handler.avaliar().situacao() == Situacao.PRONTO;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	@Override
	protected void drawMouseoverTooltip(DrawContext ctx, int mouseX, int mouseY) {
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id <= AltarScreenHandler.TINTA) {
			String chave = focusedSlot.id == AltarScreenHandler.GRIMORIO ? "grimorio"
					: focusedSlot.id == AltarScreenHandler.TINTA ? "tinta" : "reagente";
			ctx.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(
					Text.translatable("altar.magia.espaco." + chave), 160), mouseX, mouseY);
			return;
		}
		super.drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		rolagem = Math.max(0, rolagem - (int) Math.signum(vertical) * 2);
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}

	// ---------- Fundo ----------

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		painel(ctx, x, y, backgroundWidth, backgroundHeight);
		for (Slot slot : handler.slots) {
			caixaSlot(ctx, x + slot.x - 1, y + slot.y - 1);
		}
		fantasma(ctx, AltarScreenHandler.GRIMORIO, ICONE_GRIMORIO);
		fantasma(ctx, AltarScreenHandler.TINTA, ICONE_TINTA);
		boolean semReagentes = true;
		for (int i = AltarScreenHandler.INGREDIENTE_1; i <= AltarScreenHandler.INGREDIENTE_4; i++) {
			if (handler.getSlot(i).hasStack()) semReagentes = false;
		}
		if (semReagentes) fantasma(ctx, AltarScreenHandler.INGREDIENTE_1, ICONE_REAGENTE);

		// Setas: grimório → reagentes → tinta
		setaDireita(ctx, x + 40, y + 43);
		setaDireita(ctx, x + 92, y + 43);

		desenharPainel(ctx);
	}

	private void desenharPainel(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO, py = y, largura = LARGURA_PAINEL, altura = backgroundHeight;
		ctx.fill(px, py, px + largura, py + altura, 0xF0100010);
		ctx.fill(px + 1, py + 1, px + largura - 1, py + 2, 0xFF5000FF);
		ctx.fill(px + 1, py + altura - 2, px + largura - 1, py + altura - 1, 0xFF28007F);
		ctx.fill(px + 1, py + 1, px + 2, py + altura - 1, 0xFF5000FF);
		ctx.fill(px + largura - 2, py + 1, px + largura - 1, py + altura - 1, 0xFF28007F);

		int tx = px + 6, larguraTexto = largura - 12;
		int[] ty = {py + 6};
		int limite = py + altura - 6;
		ctx.enableScissor(px + 2, py + 2, px + largura - 2, py + altura - 2);

		Resultado r = handler.avaliar();
		Feitico f = r.feitico();
		if (f != null) {
			escrever(ctx, Text.translatable("altar.magia.previa").formatted(Formatting.GOLD), tx, ty, larguraTexto);
			ty[0] += 2;
			escrever(ctx, f.nome(), tx, ty, larguraTexto);
			escrever(ctx, f.combinacao().formatted(Formatting.GRAY), tx, ty, larguraTexto);
			if (!f.desvendado()) {
				escrever(ctx, Text.translatable("altar.magia.nao_desvendado").formatted(Formatting.DARK_GRAY, Formatting.ITALIC), tx, ty, larguraTexto);
			}
			ty[0] += 4;
			escrever(ctx, Text.translatable("altar.magia.custo").formatted(Formatting.GRAY), tx, ty, larguraTexto);
			for (Map.Entry<net.minecraft.item.Item, Integer> e : r.necessario().entrySet()) {
				escrever(ctx, Text.literal(" • " + e.getValue() + "× ").append(e.getKey().getName()).formatted(Formatting.WHITE), tx, ty, larguraTexto);
			}
			escrever(ctx, Text.literal(" • " + ReceitasDoAltar.TINTA_POR_FEITICO + "× ").append(ReceitasDoAltar.TINTA.getName()).formatted(Formatting.BLUE), tx, ty, larguraTexto);
			ty[0] += 4;
		}

		if (r.situacao() != Situacao.VAZIO) {
			Formatting cor = r.situacao() == Situacao.PRONTO ? Formatting.GREEN : Formatting.RED;
			MutableText msg = Text.translatable(r.situacao().chave(),
					r.elemento() != null ? r.elemento().nome() : Text.empty(),
					r.manifestacao() != null ? r.manifestacao().nome() : Text.empty()).formatted(cor);
			escrever(ctx, msg, tx, ty, larguraTexto);
			ty[0] += 6;
		}

		// Grimório colocado: mostra o que já está escrito
		ItemStack grimorio = handler.grimorio();
		if (grimorio.getItem() instanceof GrimorioItem && f == null) {
			GrimorioData d = GrimorioItem.dados(grimorio);
			escrever(ctx, Text.translatable("tooltip.magia.grimorio.paginas", d.feiticos().size(), GrimorioData.CAPACIDADE).formatted(Formatting.GOLD), tx, ty, larguraTexto);
			for (Feitico conhecido : d.feiticos()) {
				escrever(ctx, Text.literal(" • ").append(conhecido.nome()), tx, ty, larguraTexto);
			}
			ty[0] += 6;
		}

		// Livro de receitas (quando ainda não há feitiço reconhecido)
		if (f == null) {
			int inicio = ty[0];
			ty[0] -= rolagem * 10;
			escrever(ctx, Text.translatable("altar.magia.receitas").formatted(Formatting.GOLD), tx, ty, larguraTexto, inicio);
			escrever(ctx, Text.translatable("altar.magia.receitas.dica").formatted(Formatting.DARK_GRAY), tx, ty, larguraTexto, inicio);
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.elementos").formatted(Formatting.YELLOW), tx, ty, larguraTexto, inicio);
			for (Map.Entry<Elemento, List<Ingrediente>> e : ReceitasDoAltar.ELEMENTOS.entrySet()) {
				escrever(ctx, Text.literal("").append(e.getKey().nome()).append(Text.literal(": ").formatted(Formatting.GRAY))
						.append(listar(e.getValue())), tx, ty, larguraTexto, inicio);
			}
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.manifestacoes").formatted(Formatting.YELLOW), tx, ty, larguraTexto, inicio);
			for (Map.Entry<Manifestacao, List<Ingrediente>> e : ReceitasDoAltar.MANIFESTACOES.entrySet()) {
				escrever(ctx, Text.literal("").append(e.getKey().nome().formatted(Formatting.WHITE)).append(Text.literal(": ").formatted(Formatting.GRAY))
						.append(listar(e.getValue())), tx, ty, larguraTexto, inicio);
			}
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.tinta", ReceitasDoAltar.TINTA_POR_FEITICO).formatted(Formatting.BLUE), tx, ty, larguraTexto, inicio);
			if (ty[0] < limite) rolagem = Math.max(0, rolagem - 1);
		}
		ctx.disableScissor();
	}

	private static MutableText listar(List<Ingrediente> ingredientes) {
		MutableText t = Text.empty();
		for (int i = 0; i < ingredientes.size(); i++) {
			if (i > 0) t.append(Text.literal(" + ").formatted(Formatting.GRAY));
			Ingrediente ing = ingredientes.get(i);
			t.append(Text.literal(ing.quantidade() + "× ").formatted(Formatting.GRAY)).append(ing.item().getName().copy().formatted(Formatting.GRAY));
		}
		return t;
	}

	private void escrever(DrawContext ctx, Text texto, int tx, int[] ty, int largura) {
		escrever(ctx, texto, tx, ty, largura, Integer.MIN_VALUE);
	}

	/** Escreve com quebra de linha; linhas acima de "minimoY" (roladas para cima) não aparecem. */
	private void escrever(DrawContext ctx, Text texto, int tx, int[] ty, int largura, int minimoY) {
		for (OrderedText linha : textRenderer.wrapLines(texto, largura)) {
			if (ty[0] >= minimoY) ctx.drawText(textRenderer, linha, tx, ty[0], 0xFFAAAAAA, false);
			ty[0] += 10;
		}
	}

	// ---------- Desenho básico (mesmo estilo da bancada) ----------

	private void painel(DrawContext ctx, int px, int py, int largura, int altura) {
		ctx.fill(px, py, px + largura, py + altura, PRETO);
		ctx.fill(px + 1, py + 1, px + largura - 1, py + altura - 1, CINZA);
		ctx.fill(px + 1, py + 1, px + largura - 2, py + 3, BRANCO);
		ctx.fill(px + 1, py + 1, px + 3, py + altura - 2, BRANCO);
		ctx.fill(px + 3, py + altura - 3, px + largura - 1, py + altura - 1, CINZA_ESCURO);
		ctx.fill(px + largura - 3, py + 3, px + largura - 1, py + altura - 1, CINZA_ESCURO);
	}

	private void caixaSlot(DrawContext ctx, int sx, int sy) {
		ctx.fill(sx, sy, sx + 18, sy + 18, BRANCO);
		ctx.fill(sx, sy, sx + 17, sy + 17, BORDA_SLOT);
		ctx.fill(sx + 1, sy + 1, sx + 17, sy + 17, FUNDO_SLOT);
	}

	private void setaDireita(DrawContext ctx, int sx, int sy) {
		ctx.fill(sx, sy - 1, sx + 7, sy + 2, CINZA_ESCURO);
		for (int i = 0; i < 4; i++) {
			ctx.fill(sx + 7 + i, sy - 3 + i, sx + 8 + i, sy + 4 - i, CINZA_ESCURO);
		}
	}

	private void fantasma(DrawContext ctx, int indice, ItemStack icone) {
		Slot slot = handler.getSlot(indice);
		if (slot.hasStack()) return;
		int sx = x + slot.x, sy = y + slot.y;
		ctx.drawItem(icone, sx, sy);
		ctx.getMatrices().push();
		ctx.getMatrices().translate(0, 0, 250);
		ctx.fill(sx, sy, sx + 16, sy + 16, 0xB08B8B8B);
		ctx.getMatrices().pop();
	}
}
