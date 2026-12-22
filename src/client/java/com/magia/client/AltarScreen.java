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
import com.magia.feitico.Modificador;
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


	private ButtonWidget botaoEscrever;
	private final PaginaRolavel pagina = new PaginaRolavel();
	/** Centro do círculo ritual (as posições dos espaços estão no AltarScreenHandler). */
	private static final int CENTRO_X = 78, CENTRO_Y = 45;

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
		botaoEscrever = addDrawableChild(new EstiloLivro.BotaoDeCouro(x + 112, y + 60, 58, 16,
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
		// Espaço vazio: diz o que vai nele (sem ícone, como um círculo ritual de verdade)
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id <= AltarScreenHandler.MODIFICADOR) {
			String chave = switch (focusedSlot.id) {
				case AltarScreenHandler.GRIMORIO -> "grimorio";
				case AltarScreenHandler.ELEMENTO -> "elemento";
				case AltarScreenHandler.MANIFESTACAO -> "manifestacao";
				case AltarScreenHandler.MODIFICADOR -> "modificador";
				default -> "tinta";
			};
			dica(ctx, chave, mouseX, mouseY);
			return;
		}
		super.drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	private void dica(DrawContext ctx, String chave, int mouseX, int mouseY) {
		List<OrderedText> linhas = new java.util.ArrayList<>();
		linhas.add(Text.translatable("altar.magia.espaco." + chave).formatted(Formatting.GOLD).asOrderedText());
		linhas.addAll(textRenderer.wrapLines(Text.translatable("altar.magia.espaco." + chave + ".dica").formatted(Formatting.GRAY), 170));
		// Lista tudo o que o espaço aceita
		Map<? extends Enum<?>, Ingrediente> aceita = switch (chave) {
			case "elemento" -> ReceitasDoAltar.ELEMENTOS;
			case "manifestacao" -> ReceitasDoAltar.MANIFESTACOES;
			case "modificador" -> ReceitasDoAltar.MODIFICADORES;
			default -> Map.of();
		};
		for (Map.Entry<? extends Enum<?>, Ingrediente> e : aceita.entrySet()) {
			Text nome = switch (e.getKey()) {
				case Elemento el -> el.nome();
				case Manifestacao m -> m.nome().formatted(Formatting.WHITE);
				case Modificador mod -> mod.nome();
				default -> Text.empty();
			};
			linhas.add(Text.literal(" • ").append(nome).append(Text.literal(": " + e.getValue().quantidade() + "× ").formatted(Formatting.GRAY))
					.append(e.getValue().item().getName().copy().formatted(Formatting.GRAY)).asOrderedText());
		}
		ctx.drawOrderedTooltip(textRenderer, linhas, mouseX, mouseY);
	}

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

	// ---------- Fundo ----------

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		circuloRitual(ctx, handler.avaliar().situacao() == Situacao.PRONTO);
		for (Slot slot : handler.slots) {
			EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, slot.id == AltarScreenHandler.GRIMORIO);
		}

		desenharPainel(ctx);
	}

	/**
	 * Círculo ritual desenhado no pergaminho: o grimório no centro, os reagentes nos 4 pontos
	 * do círculo, runas nas diagonais. Quando dá para escrever, o círculo brilha em dourado.
	 */
	private void circuloRitual(DrawContext ctx, boolean pronto) {
		int cx = x + CENTRO_X, cy = y + CENTRO_Y;
		double tempo = System.currentTimeMillis() / 1000.0;
		int tinta = 0xC08A6A38;
		int cor = pronto ? 0xFF000000 | EstiloLivro.misturar(0xB08A30, 0xFFD860, (float) (Math.sin(tempo * 5) + 1) / 2) : tinta;

		anel(ctx, cx, cy, 29, cor);
		anel(ctx, cx, cy, 27, pronto ? cor : 0x808A6A38);
		anel(ctx, cx, cy, 13, pronto ? cor : 0x808A6A38);
		// Linhas pontilhadas do centro até os reagentes
		for (int d = 10; d < 15; d += 2) {
			ctx.fill(cx, cy - d - 1, cx + 1, cy - d, tinta);
			ctx.fill(cx, cy + d, cx + 1, cy + d + 1, tinta);
			ctx.fill(cx - d - 1, cy, cx - d, cy + 1, tinta);
			ctx.fill(cx + d, cy, cx + d + 1, cy + 1, tinta);
		}
		// Runas nas diagonais
		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + i * Math.PI / 2;
			int rx = cx + (int) Math.round(Math.cos(a) * 23), ry = cy + (int) Math.round(Math.sin(a) * 23);
			ctx.fill(rx - 1, ry - 3, rx + 1, ry + 3, cor);
			ctx.fill(rx - 3, ry - 1, rx + 3, ry + 1, cor);
			ctx.fill(rx - 1, ry - 1, rx + 1, ry + 1, pronto ? 0xFFFFF4C0 : 0xFFECDCB0);
		}
		// Faíscas girando quando está pronto
		if (pronto) {
			for (int i = 0; i < 3; i++) {
				double a = tempo * 2 + i * Math.PI * 2 / 3;
				int fx = cx + (int) Math.round(Math.cos(a) * 28), fy = cy + (int) Math.round(Math.sin(a) * 28);
				ctx.fill(fx - 1, fy - 1, fx + 2, fy + 2, 0xFFFFF4C0);
			}
		}
		// Legenda do tinteiro
		Text tinteiro = Text.translatable("altar.magia.tinteiro");
		ctx.drawText(textRenderer, tinteiro, x + 141 - textRenderer.getWidth(tinteiro) / 2, y + 46, EstiloLivro.TINTA_CLARA, false);
	}

	private static void anel(DrawContext ctx, int cx, int cy, int raio, int cor) {
		int passos = raio * 7;
		for (int i = 0; i < passos; i++) {
			double a = i * Math.PI * 2 / passos;
			int px = cx + (int) Math.round(Math.cos(a) * raio), py = cy + (int) Math.round(Math.sin(a) * raio);
			ctx.fill(px, py, px + 1, py + 1, cor);
		}
	}

	private void desenharPainel(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO;
		pagina.desenhar(ctx, px + 8, y + 8, LARGURA_PAINEL - 14, backgroundHeight - 16, this::conteudoDaPagina);
	}

	private int conteudoDaPagina(DrawContext ctx, int tx, int topo, int larguraTexto) {
		int[] ty = {topo + 2};

		Resultado r = handler.avaliar();
		Feitico f = r.feitico();
		if (f != null) {
			escrever(ctx, Text.translatable("altar.magia.previa").formatted(Formatting.GOLD), tx, ty, larguraTexto);
			ty[0] += 2;
			EstiloLivro.iconeFeitico(ctx, f, tx, ty[0], 22);
			int topoIcone = ty[0];
			ty[0] += 2;
			escrever(ctx, f.nome(), tx + 27, ty, larguraTexto - 27);
			escrever(ctx, f.combinacao().formatted(Formatting.GRAY), tx + 27, ty, larguraTexto - 27);
			for (Modificador mod : f.modificadores()) {
				escrever(ctx, Text.literal("+ ").append(mod.nome()), tx + 27, ty, larguraTexto - 27);
			}
			ty[0] = Math.max(ty[0], topoIcone + 25);
			EstiloLivro.ornamento(ctx, tx, ty[0], larguraTexto);
			ty[0] += 5;
			if (!f.desvendado()) {
				escrever(ctx, Text.translatable("altar.magia.nao_desvendado").formatted(Formatting.DARK_GRAY, Formatting.ITALIC), tx, ty, larguraTexto);
			}
			ty[0] += 4;
			escrever(ctx, Text.translatable("altar.magia.custo").formatted(Formatting.GRAY), tx, ty, larguraTexto);
			for (Ingrediente ing : r.custo()) {
				escrever(ctx, Text.literal(" • " + ing.quantidade() + "× ").append(ing.item().getName()).formatted(Formatting.WHITE), tx, ty, larguraTexto);
			}
			escrever(ctx, Text.literal(" • " + ReceitasDoAltar.TINTA_POR_FEITICO + "× ").append(ReceitasDoAltar.TINTA.getName()).formatted(Formatting.BLUE), tx, ty, larguraTexto);
			ty[0] += 4;
		}

		if (r.situacao() != Situacao.VAZIO) {
			Formatting cor = r.situacao() == Situacao.PRONTO ? Formatting.GREEN : Formatting.RED;
			MutableText msg = r.situacao() == Situacao.NAO_COMBINA
					? Text.translatable(r.situacao().chave(), r.modificador().nome(), r.manifestacao().nome()).formatted(cor)
					: r.situacao() == Situacao.JA_TEM_MODIFICADOR
					? Text.translatable(r.situacao().chave(), r.feitico().nome(), r.modificador().nome()).formatted(cor)
					: r.situacao() == Situacao.PRONTO && !r.escreveNovo()
					? Text.translatable("altar.magia.situacao.pronto_modificador", r.modificador().nome()).formatted(cor)
					: Text.translatable(r.situacao().chave(),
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
			escrever(ctx, Text.translatable("altar.magia.receitas").formatted(Formatting.GOLD), tx, ty, larguraTexto);
			escrever(ctx, Text.translatable("altar.magia.receitas.dica").formatted(Formatting.DARK_GRAY), tx, ty, larguraTexto);
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.elementos").formatted(Formatting.YELLOW), tx, ty, larguraTexto);
			for (Map.Entry<Elemento, Ingrediente> e : ReceitasDoAltar.ELEMENTOS.entrySet()) {
				escrever(ctx, Text.literal("").append(e.getKey().nome()).append(Text.literal(": ").formatted(Formatting.GRAY))
						.append(listar(e.getValue())), tx, ty, larguraTexto);
			}
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.manifestacoes").formatted(Formatting.YELLOW), tx, ty, larguraTexto);
			for (Map.Entry<Manifestacao, Ingrediente> e : ReceitasDoAltar.MANIFESTACOES.entrySet()) {
				escrever(ctx, Text.literal("").append(e.getKey().nome().formatted(Formatting.WHITE)).append(Text.literal(": ").formatted(Formatting.GRAY))
						.append(listar(e.getValue())), tx, ty, larguraTexto);
			}
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.modificadores").formatted(Formatting.YELLOW), tx, ty, larguraTexto);
			for (Map.Entry<Modificador, Ingrediente> e : ReceitasDoAltar.MODIFICADORES.entrySet()) {
				escrever(ctx, Text.literal("").append(e.getKey().nome()).append(Text.literal(": ").formatted(Formatting.GRAY))
						.append(listar(e.getValue())), tx, ty, larguraTexto);
				escrever(ctx, Text.translatable("modificador.magia." + e.getKey().id + ".desc").formatted(Formatting.DARK_GRAY), tx + 6, ty, larguraTexto - 6);
			}
			ty[0] += 3;
			escrever(ctx, Text.translatable("altar.magia.tinta", ReceitasDoAltar.TINTA_POR_FEITICO).formatted(Formatting.BLUE), tx, ty, larguraTexto);
		}
		return ty[0] - topo;
	}

	private static MutableText listar(Ingrediente ing) {
		return Text.literal(ing.quantidade() + "× ").formatted(Formatting.GRAY)
				.append(ing.item().getName().copy().formatted(Formatting.GRAY));
	}

	/** Escreve com quebra de linha, em tinta. */
	private void escrever(DrawContext ctx, Text texto, int tx, int[] ty, int largura) {
		for (OrderedText linha : textRenderer.wrapLines(EstiloLivro.tinta(texto), largura)) {
			ctx.drawText(textRenderer, linha, tx, ty[0], EstiloLivro.TINTA, false);
			ty[0] += 10;
		}
	}

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX, titleY, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, EstiloLivro.TINTA_CLARA, false);
	}
}
