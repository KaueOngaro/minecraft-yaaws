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
 * Tela do Altar Arcano no estilo de livro: grimório, reagentes e tinta na página esquerda;
 * prévia do feitiço ou tabela de reagentes na página direita.
 */
public class AltarScreen extends HandledScreen<AltarScreenHandler> {
	private static final int LARGURA_PAINEL = 170;
	private static final int ESPACO = 6;   // lombada do livro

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
		botaoEscrever = addDrawableChild(new EstiloLivro.BotaoDeCouro(x + 126, y + 34, 44, 18,
				Text.translatable("altar.magia.escrever"),
				b -> client.interactionManager.clickButton(handler.syncId, AltarScreenHandler.BOTAO_ESCREVER)));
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
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		EstiloLivro.ornamento(ctx, x + 8, y + 17, backgroundWidth - 16);
		for (Slot slot : handler.slots) {
			EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, slot.id == AltarScreenHandler.GRIMORIO);
		}
		fantasma(ctx, AltarScreenHandler.GRIMORIO, ICONE_GRIMORIO);
		fantasma(ctx, AltarScreenHandler.TINTA, ICONE_TINTA);
		boolean semReagentes = true;
		for (int i = AltarScreenHandler.INGREDIENTE_1; i <= AltarScreenHandler.INGREDIENTE_4; i++) {
			if (handler.getSlot(i).hasStack()) semReagentes = false;
		}
		if (semReagentes) fantasma(ctx, AltarScreenHandler.INGREDIENTE_1, ICONE_REAGENTE);

		// Setas: grimório → reagentes → tinta
		EstiloLivro.setaDireita(ctx, x + 41, y + 43, 7);
		EstiloLivro.setaDireita(ctx, x + 92, y + 43, 4);

		desenharPainel(ctx);
	}

	private void desenharPainel(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO, py = y, largura = LARGURA_PAINEL, altura = backgroundHeight;
		int tx = px + 10, larguraTexto = largura - 20;
		int[] ty = {py + 10};
		int limite = py + altura - 8;
		ctx.enableScissor(px + 4, py + 5, px + largura - 4, py + altura - 5);

		Resultado r = handler.avaliar();
		Feitico f = r.feitico();
		if (f != null) {
			escrever(ctx, Text.translatable("altar.magia.previa").formatted(Formatting.GOLD), tx, ty, larguraTexto);
			ty[0] += 2;
			EstiloLivro.iconeFeitico(ctx, f, tx, ty[0], 22);
			int topo = ty[0];
			ty[0] += 2;
			escrever(ctx, f.nome(), tx + 27, ty, larguraTexto - 27);
			escrever(ctx, f.combinacao().formatted(Formatting.GRAY), tx + 27, ty, larguraTexto - 27);
			ty[0] = Math.max(ty[0], topo + 25);
			EstiloLivro.ornamento(ctx, tx, ty[0], larguraTexto);
			ty[0] += 5;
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
			escrever(ctx, Text.translatable("tooltip.magia.grimorio.paginas", d.feiticos().size()).formatted(Formatting.GOLD), tx, ty, larguraTexto);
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
		for (OrderedText linha : textRenderer.wrapLines(EstiloLivro.tinta(texto), largura)) {
			if (ty[0] >= minimoY) ctx.drawText(textRenderer, linha, tx, ty[0], EstiloLivro.TINTA, false);
			ty[0] += 10;
		}
	}

	private void fantasma(DrawContext ctx, int indice, ItemStack icone) {
		Slot slot = handler.getSlot(indice);
		if (slot.hasStack()) return;
		int sx = x + slot.x, sy = y + slot.y;
		ctx.drawItem(icone, sx, sy);
		EstiloLivro.veu(ctx, sx, sy);
	}

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX, titleY, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, EstiloLivro.TINTA_CLARA, false);
	}
}
