package com.magia.client;

import com.magia.servo.Material;
import com.magia.servo.Material.Encaixe;
import com.magia.servo.MesaDeCosturaScreenHandler;
import com.magia.servo.MesaDeCosturaScreenHandler.Situacao;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela da Mesa de Costura no estilo de livro: os encaixes em forma de corpo na página esquerda;
 * na direita, os status do servo que vai sair e o que cada parte faz.
 */
public class MesaDeCosturaScreen extends HandledScreen<MesaDeCosturaScreenHandler> {
	private static final int LARGURA_PAINEL = 170, ESPACO = 6;
	private EstiloLivro.BotaoDeCouro botaoCosturar;

	public MesaDeCosturaScreen(MesaDeCosturaScreenHandler handler, PlayerInventory inventario, Text titulo) {
		super(handler, inventario, titulo);
		backgroundWidth = 176;
		backgroundHeight = 166;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		x = (width - (backgroundWidth + ESPACO + LARGURA_PAINEL)) / 2;
		botaoCosturar = addDrawableChild(new EstiloLivro.BotaoDeCouro(x + 100, y + 30, 66, 16,
				Text.translatable("costura.magia.costurar"),
				b -> client.interactionManager.clickButton(handler.syncId, MesaDeCosturaScreenHandler.BOTAO_COSTURAR)));
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		botaoCosturar.active = handler.avaliar() == Situacao.PRONTO;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		// linhas pontilhadas ligando os encaixes, como uma costura
		costura(ctx, x + 47, y + 26, x + 47, y + 31);
		costura(ctx, x + 47, y + 48, x + 47, y + 53);
		costura(ctx, x + 34, y + 39, x + 39, y + 39);
		for (Slot slot : handler.slots) {
			if (slot.id > MesaDeCosturaScreenHandler.LINHA) {
				EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, false);
			} else {
				EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, slot.id != MesaDeCosturaScreenHandler.LINHA);
			}
		}
		// situação embaixo do botão
		Situacao s = handler.avaliar();
		int ty = y + 50;
		for (OrderedText linha : textRenderer.wrapLines(Text.translatable(s.chave())
				.formatted(s == Situacao.PRONTO ? Formatting.DARK_GREEN : Formatting.DARK_RED), 74)) {
			if (ty > y + 66) break;
			ctx.drawText(textRenderer, linha, x + 96, ty, EstiloLivro.TINTA, false);
			ty += 9;
		}
		painel(ctx);
	}

	private void costura(DrawContext ctx, int x0, int y0, int x1, int y1) {
		int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
		for (int i = 0; i <= n; i += 2) {
			int px = x0 + (x1 - x0) * i / Math.max(1, n), py = y0 + (y1 - y0) * i / Math.max(1, n);
			ctx.fill(px, py, px + 1, py + 1, 0xFF6E5A40);
		}
	}

	/** Página direita: status e habilidades do servo com as partes colocadas. */
	private void painel(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO + 8, largura = 152, ty = y + 9;
		ctx.drawText(textRenderer, Text.translatable("costura.magia.previa"), px, ty, EstiloLivro.TINTA, false);
		EstiloLivro.ornamento(ctx, px, y + 20, largura);
		ty = y + 26;
		Material tronco = handler.parte(Encaixe.TRONCO), bracos = handler.parte(Encaixe.BRACOS), pernas = handler.parte(Encaixe.PERNAS);
		String vida = tronco == null ? "?" : String.valueOf((int) tronco.vida / 2);
		String armadura = tronco == null ? "?" : String.valueOf((int) tronco.armadura);
		String dano = bracos == null ? "?" : String.valueOf((int) bracos.dano);
		String vel = pernas == null ? "?" : String.valueOf(Math.round(pernas.velocidade * 100 / 0.25));
		ctx.drawText(textRenderer, Text.translatable("costura.magia.status", vida, armadura), px, ty, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, Text.translatable("costura.magia.status2", dano, vel), px, ty + 10, EstiloLivro.TINTA, false);
		ty += 24;
		for (Encaixe e : Encaixe.values()) {
			Material m = handler.parte(e);
			if (m == null) continue;
			Text t = Text.empty().append(e.nome().copy().formatted(Formatting.DARK_GRAY)).append(": ").append(m.efeito(e));
			for (OrderedText linha : textRenderer.wrapLines(t, largura)) {
				if (ty > y + backgroundHeight - 12) return;
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA, false);
				ty += 9;
			}
			ty += 2;
		}
		if (handler.avaliar() == Situacao.FALTA_PARTE && ty < y + 60) {
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable("costura.magia.dica"), largura)) {
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA_CLARA, false);
				ty += 9;
			}
		}
	}

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX + 90, titleY, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, EstiloLivro.TINTA_CLARA, false);
	}

	@Override
	protected void drawMouseoverTooltip(DrawContext ctx, int mouseX, int mouseY) {
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id <= MesaDeCosturaScreenHandler.LINHA) {
			List<OrderedText> linhas = new ArrayList<>();
			if (focusedSlot.id == MesaDeCosturaScreenHandler.LINHA) {
				linhas.add(Text.translatable("costura.magia.encaixe.linha").formatted(Formatting.GOLD).asOrderedText());
				linhas.addAll(textRenderer.wrapLines(Text.translatable("costura.magia.encaixe.linha.dica",
						MesaDeCosturaScreenHandler.LINHA_POR_CORPO).formatted(Formatting.GRAY), 170));
			} else {
				Encaixe e = Encaixe.values()[focusedSlot.id];
				linhas.add(e.nome().copy().formatted(Formatting.GOLD).asOrderedText());
				linhas.addAll(textRenderer.wrapLines(Text.translatable("costura.magia.encaixe." + e.id + ".dica").formatted(Formatting.GRAY), 170));
				for (Material m : Material.values()) {
					linhas.add(Text.literal(" • " + m.quantidade + "× ").append(m.item.getName())
							.append(Text.literal(": ").append(m.efeito(e)).formatted(Formatting.GRAY)).asOrderedText());
				}
			}
			ctx.drawOrderedTooltip(textRenderer, linhas, mouseX, mouseY);
			return;
		}
		super.drawMouseoverTooltip(ctx, mouseX, mouseY);
	}
}
