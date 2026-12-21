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


/**
 * A tela da Bancada do Artífice, no estilo de livro do grimório:
 * página esquerda com os espaços, página direita com a ficha da varinha que vai sair.
 */
public class BancadaScreen extends HandledScreen<BancadaScreenHandler> {
	private static final int LARGURA_PAINEL = 150;
	private static final int ESPACO = 6;   // lombada do livro

	// Ícones "fantasma" mostrando o que vai em cada espaço vazio
	private static final ItemStack ICONE_TRONCO = new ItemStack(Items.OAK_LOG);
	private static final ItemStack ICONE_GEMA = new ItemStack(Items.DIAMOND);
	private static final ItemStack ICONE_BASTAO = BastaoItem.criar(Madeira.CARVALHO, 1);
	private static final ItemStack ICONE_VARINHA = new ItemStack(ModItems.VARINHA);
	private static final ItemStack ICONE_NUCLEO = EssenciaItem.criar(
			Essencias.de(EntityType.SLIME).orElseThrow(), 1);

	private ButtonWidget botaoDesmontar;
	private final PaginaRolavel pagina = new PaginaRolavel();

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
		botaoDesmontar = addDrawableChild(new EstiloLivro.BotaoDeCouro(x + 118, y + 62, 54, 14,
				Text.translatable("bancada.magia.desmontar"),
				botao -> client.interactionManager.clickButton(handler.syncId, BancadaScreenHandler.BOTAO_DESMONTAR)));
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

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX, titleY, EstiloLivro.TINTA, false);
		// (o título "Inventário" ficava por cima do espaço dos bastões, então não é desenhado aqui)
	}

	// ---------- Fundo ----------

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		EstiloLivro.ornamento(ctx, x + 8, y + 17, backgroundWidth - 16);

		// Divisória entre "Entalhar" e "Montar"
		EstiloLivro.divisoria(ctx, x + 44, y + 20, y + 78);

		for (Slot slot : handler.slots) {
			boolean resultado = slot.id == BancadaScreenHandler.RESULTADO_BASTAO
					|| slot.id == BancadaScreenHandler.RESULTADO_VARINHA;
			if (resultado) EstiloLivro.slot(ctx, x + slot.x - 5, y + slot.y - 5, 26, true);
			else EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, false);
		}

		// Setas: tronco ↓ bastões, e → varinha
		EstiloLivro.setaBaixo(ctx, x + 25, y + 42, 3);
		EstiloLivro.setaDireita(ctx, x + 121, y + 46, 9);

		// Ícones fantasmas nos espaços vazios
		fantasma(ctx, BancadaScreenHandler.TRONCO, ICONE_TRONCO);
		fantasma(ctx, BancadaScreenHandler.GEMA, ICONE_GEMA);
		fantasma(ctx, BancadaScreenHandler.PONTA, ICONE_BASTAO);
		fantasma(ctx, BancadaScreenHandler.CABO, ICONE_BASTAO);
		fantasma(ctx, BancadaScreenHandler.VARINHA, ICONE_VARINHA);
		fantasma(ctx, BancadaScreenHandler.NUCLEO, ICONE_NUCLEO);

		desenharPrevia(ctx);
	}

	private void fantasma(DrawContext ctx, int indice, ItemStack icone) {
		Slot slot = handler.getSlot(indice);
		if (slot.hasStack()) return;
		int sx = x + slot.x, sy = y + slot.y;
		ctx.drawItem(icone, sx, sy);
		EstiloLivro.veu(ctx, sx, sy);
	}

	// ---------- Página da direita: ficha da varinha (com rolagem) ----------

	private void desenharPrevia(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO;
		pagina.desenhar(ctx, px + 8, y + 8, LARGURA_PAINEL - 14, backgroundHeight - 16, this::conteudoDaFicha);
	}

	private int conteudoDaFicha(DrawContext ctx, int tx, int topo, int larguraTexto) {
		int ty = topo + 2;
		ItemStack alvo = handler.getSlot(BancadaScreenHandler.RESULTADO_VARINHA).getStack();
		String cabecalho = "bancada.magia.previa";
		if (alvo.isEmpty()) {
			alvo = handler.getSlot(BancadaScreenHandler.VARINHA).getStack();
			cabecalho = "bancada.magia.atual";
		}

		if (!(alvo.getItem() instanceof VarinhaItem)) {
			ctx.drawText(textRenderer, Text.translatable("bancada.magia.titulo_previa"), tx, ty, EstiloLivro.TINTA, false);
			EstiloLivro.ornamento(ctx, tx, ty + 12, larguraTexto);
			ty += 18;
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable("bancada.magia.instrucoes"), larguraTexto)) {
				ctx.drawText(textRenderer, linha, tx, ty, EstiloLivro.TINTA_CLARA, false);
				ty += 10;
			}
			return ty - topo;
		}

		ctx.drawText(textRenderer, Text.translatable(cabecalho), tx, ty, EstiloLivro.DOURADO, false);
		ty += 13;
		EstiloLivro.slot(ctx, tx - 1, ty - 4, 18, true);
		ctx.drawItem(alvo, tx, ty - 3);
		int inicioNome = ty;
		for (OrderedText linha : textRenderer.wrapLines(EstiloLivro.tinta(alvo.getName()), larguraTexto - 22)) {
			ctx.drawText(textRenderer, linha, tx + 22, ty + 1, EstiloLivro.TINTA, false);
			ty += 10;
		}
		ty = Math.max(ty, inicioNome + 16) + 4;
		EstiloLivro.ornamento(ctx, tx, ty, larguraTexto);
		ty += 6;

		for (Text linhaFicha : VarinhaItem.ficha(VarinhaItem.dados(alvo))) {
			for (OrderedText linha : textRenderer.wrapLines(EstiloLivro.tinta(linhaFicha), larguraTexto)) {
				ctx.drawText(textRenderer, linha, tx, ty, EstiloLivro.TINTA, false);
				ty += 10;
			}
		}
		return ty - topo;
	}

	// ---------- Rolagem da página ----------

	@Override
	public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
		return pagina.rolar(mx, my, vertical) || super.mouseScrolled(mx, my, horizontal, vertical);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int botao) {
		return (botao == 0 && pagina.clicar(mx, my)) || super.mouseClicked(mx, my, botao);
	}

	@Override
	public boolean mouseDragged(double mx, double my, int botao, double dx, double dy) {
		return pagina.arrastar(my) || super.mouseDragged(mx, my, botao, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int botao) {
		pagina.soltar();
		return super.mouseReleased(mx, my, botao);
	}
}
