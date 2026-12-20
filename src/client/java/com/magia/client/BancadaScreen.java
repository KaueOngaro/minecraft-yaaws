package com.magia.client;

import com.magia.essencia.Essencias;
import com.magia.item.BastaoItem;
import com.magia.item.EssenciaItem;
import com.magia.item.ModItems;
import com.magia.item.VarinhaItem;
import com.magia.tela.BancadaScreenHandler;
import com.magia.varinha.Madeira;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * A tela da Bancada do Artífice. Desenhada só com retângulos (sem imagem de fundo),
 * com um painel ao lado mostrando a ficha da varinha que vai sair.
 */
public class BancadaScreen extends HandledScreen<BancadaScreenHandler> {
	private static final int LARGURA_PAINEL = 150;
	private static final int ESPACO = 4;

	// Cores no estilo do Minecraft
	private static final int CINZA = 0xFFC6C6C6, CINZA_ESCURO = 0xFF555555, BRANCO = 0xFFFFFFFF,
			PRETO = 0xFF000000, FUNDO_SLOT = 0xFF8B8B8B, BORDA_SLOT = 0xFF373737;

	// Ícones "fantasma" mostrando o que vai em cada espaço vazio
	private static final ItemStack ICONE_TRONCO = new ItemStack(Items.OAK_LOG);
	private static final ItemStack ICONE_GEMA = new ItemStack(Items.DIAMOND);
	private static final ItemStack ICONE_BASTAO = BastaoItem.criar(Madeira.CARVALHO, 1);
	private static final ItemStack ICONE_VARINHA = new ItemStack(ModItems.VARINHA);
	private static final ItemStack ICONE_NUCLEO = EssenciaItem.criar(
			Essencias.de(EntityType.SLIME).orElseThrow(), 1);

	private ButtonWidget botaoDesmontar;

	public BancadaScreen(BancadaScreenHandler handler, PlayerInventory inventario, Text titulo) {
		super(handler, inventario, titulo);
		backgroundWidth = 176;
		backgroundHeight = 166;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		// Centraliza contando o painel da prévia
		x = (width - (backgroundWidth + ESPACO + LARGURA_PAINEL)) / 2;
		botaoDesmontar = addDrawableChild(ButtonWidget.builder(
						Text.translatable("bancada.magia.desmontar"),
						botao -> client.interactionManager.clickButton(handler.syncId, BancadaScreenHandler.BOTAO_DESMONTAR))
				.dimensions(x + 118, y + 62, 54, 14)
				.build());
		botaoDesmontar.visible = false;
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		botaoDesmontar.visible = handler.podeDesmontar();
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	@Override
	protected void drawMouseoverTooltip(DrawContext ctx, int mouseX, int mouseY) {
		// Espaço vazio: explica o que vai nele
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id <= BancadaScreenHandler.RESULTADO_VARINHA) {
			String chave = switch (focusedSlot.id) {
				case BancadaScreenHandler.TRONCO -> "tronco";
				case BancadaScreenHandler.GEMA -> "gema";
				case BancadaScreenHandler.PONTA -> "ponta";
				case BancadaScreenHandler.CABO -> "cabo";
				case BancadaScreenHandler.VARINHA -> "varinha";
				case BancadaScreenHandler.NUCLEO -> "nucleo";
				default -> "resultado";
			};
			ctx.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(
					Text.translatable("bancada.magia.espaco." + chave), 160), mouseX, mouseY);
			return;
		}
		super.drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	// ---------- Fundo ----------

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		painel(ctx, x, y, backgroundWidth, backgroundHeight);

		// Divisória entre "Entalhar" e "Montar"
		ctx.fill(x + 44, y + 16, x + 45, y + 76, CINZA_ESCURO);
		ctx.fill(x + 45, y + 16, x + 46, y + 76, BRANCO);

		for (Slot slot : handler.slots) {
			boolean resultado = slot.id == BancadaScreenHandler.RESULTADO_BASTAO
					|| slot.id == BancadaScreenHandler.RESULTADO_VARINHA;
			if (resultado) {
				caixaSlot(ctx, x + slot.x - 5, y + slot.y - 5, 26);
			} else {
				caixaSlot(ctx, x + slot.x - 1, y + slot.y - 1, 18);
			}
		}

		// Setas: tronco ↓ bastões, e diagonal → varinha
		setaBaixo(ctx, x + 25, y + 42);
		setaDireita(ctx, x + 112, y + 42);

		// Ícones fantasmas nos espaços vazios
		fantasma(ctx, BancadaScreenHandler.TRONCO, ICONE_TRONCO);
		fantasma(ctx, BancadaScreenHandler.GEMA, ICONE_GEMA);
		fantasma(ctx, BancadaScreenHandler.PONTA, ICONE_BASTAO);
		fantasma(ctx, BancadaScreenHandler.CABO, ICONE_BASTAO);
		fantasma(ctx, BancadaScreenHandler.VARINHA, ICONE_VARINHA);
		fantasma(ctx, BancadaScreenHandler.NUCLEO, ICONE_NUCLEO);

		desenharPrevia(ctx);
	}

	private void painel(DrawContext ctx, int px, int py, int largura, int altura) {
		ctx.fill(px, py, px + largura, py + altura, PRETO);
		ctx.fill(px + 1, py + 1, px + largura - 1, py + altura - 1, CINZA);
		ctx.fill(px + 1, py + 1, px + largura - 2, py + 3, BRANCO);
		ctx.fill(px + 1, py + 1, px + 3, py + altura - 2, BRANCO);
		ctx.fill(px + 3, py + altura - 3, px + largura - 1, py + altura - 1, CINZA_ESCURO);
		ctx.fill(px + largura - 3, py + 3, px + largura - 1, py + altura - 1, CINZA_ESCURO);
	}

	private void caixaSlot(DrawContext ctx, int sx, int sy, int tamanho) {
		ctx.fill(sx, sy, sx + tamanho, sy + tamanho, BRANCO);
		ctx.fill(sx, sy, sx + tamanho - 1, sy + tamanho - 1, BORDA_SLOT);
		ctx.fill(sx + 1, sy + 1, sx + tamanho - 1, sy + tamanho - 1, FUNDO_SLOT);
	}

	private void setaDireita(DrawContext ctx, int sx, int sy) {
		ctx.fill(sx, sy - 1, sx + 12, sy + 2, CINZA_ESCURO);
		for (int i = 0; i < 5; i++) {
			ctx.fill(sx + 12 + i, sy - 4 + i, sx + 13 + i, sy + 5 - i, CINZA_ESCURO);
		}
	}

	private void setaBaixo(DrawContext ctx, int sx, int sy) {
		ctx.fill(sx - 1, sy, sx + 2, sy + 4, CINZA_ESCURO);
		for (int i = 0; i < 4; i++) {
			ctx.fill(sx - 4 + i, sy + 4 + i, sx + 5 - i, sy + 5 + i, CINZA_ESCURO);
		}
	}

	private void fantasma(DrawContext ctx, int indice, ItemStack icone) {
		Slot slot = handler.getSlot(indice);
		if (slot.hasStack()) return;
		int sx = x + slot.x, sy = y + slot.y;
		ctx.drawItem(icone, sx, sy);
		ctx.getMatrices().push();
		ctx.getMatrices().translate(0, 0, 250);
		ctx.fill(sx, sy, sx + 16, sy + 16, 0xB08B8B8B);  // véu cinza por cima
		ctx.getMatrices().pop();
	}

	// ---------- Painel de prévia ----------

	private void desenharPrevia(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO;
		int py = y;
		int largura = LARGURA_PAINEL, altura = backgroundHeight;

		// Fundo escuro com borda roxa (mesmo estilo do tooltip)
		ctx.fill(px, py, px + largura, py + altura, 0xF0100010);
		ctx.fill(px + 1, py + 1, px + largura - 1, py + 2, 0xFF5000FF);
		ctx.fill(px + 1, py + altura - 2, px + largura - 1, py + altura - 1, 0xFF28007F);
		ctx.fill(px + 1, py + 1, px + 2, py + altura - 1, 0xFF5000FF);
		ctx.fill(px + largura - 2, py + 1, px + largura - 1, py + altura - 1, 0xFF28007F);

		ItemStack alvo = handler.getSlot(BancadaScreenHandler.RESULTADO_VARINHA).getStack();
		String cabecalho = "bancada.magia.previa";
		if (alvo.isEmpty()) {
			alvo = handler.getSlot(BancadaScreenHandler.VARINHA).getStack();
			cabecalho = "bancada.magia.atual";
		}

		int tx = px + 6, ty = py + 6, larguraTexto = largura - 12;
		if (!(alvo.getItem() instanceof VarinhaItem)) {
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable("bancada.magia.instrucoes"), larguraTexto)) {
				ctx.drawText(textRenderer, linha, tx, ty, 0xFFAAAAAA, false);
				ty += 10;
			}
			return;
		}

		ctx.drawText(textRenderer, Text.translatable(cabecalho).formatted(Formatting.GOLD), tx, ty, BRANCO, false);
		ty += 13;
		ctx.drawItem(alvo, tx, ty - 3);
		for (OrderedText linha : textRenderer.wrapLines(alvo.getName(), larguraTexto - 20)) {
			ctx.drawText(textRenderer, linha, tx + 20, ty + 1, BRANCO, false);
			ty += 10;
		}
		ty += 6;

		List<Text> ficha = VarinhaItem.ficha(VarinhaItem.dados(alvo));
		for (Text linhaFicha : ficha) {
			for (OrderedText linha : textRenderer.wrapLines(linhaFicha, larguraTexto)) {
				ctx.drawText(textRenderer, linha, tx, ty, 0xFFAAAAAA, false);
				ty += 10;
			}
		}
	}
}
