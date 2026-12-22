package com.magia.client;

import com.magia.servo.Material;
import com.magia.servo.Material.Encaixe;
import com.magia.servo.MesaDeCosturaBlockEntity;
import com.magia.servo.MesaDeCosturaScreenHandler;
import com.magia.servo.MesaDeCosturaScreenHandler.Situacao;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela da Mesa de Costura no estilo de livro: encaixes em forma de corpo e os três potes
 * (carne podre, ossos e linha) na página esquerda; na direita, os status do servo e o que cada parte faz.
 */
public class MesaDeCosturaScreen extends HandledScreen<MesaDeCosturaScreenHandler> {
	private static final int LARGURA_PAINEL = 170, ESPACO = 6;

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
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		costura(ctx, x + 47, y + 26, x + 47, y + 31);
		costura(ctx, x + 47, y + 48, x + 47, y + 53);
		costura(ctx, x + 34, y + 39, x + 39, y + 39);
		for (Slot slot : handler.slots) {
			int sx = x + slot.x, sy = y + slot.y;
			if (slot.id >= MesaDeCosturaBlockEntity.POTE_CARNE && slot.id <= MesaDeCosturaBlockEntity.POTE_LINHA) {
				pote(ctx, sx, sy);
			} else if (slot.id == MesaDeCosturaBlockEntity.ENCANTO) {
				// encaixe do modificador: moldura roxa (opcional)
				ctx.fill(sx - 2, sy - 2, sx + 18, sy + 18, 0xFF5A2E7A);
				EstiloLivro.slot(ctx, sx - 1, sy - 1, 18, false);
				if (!slot.hasStack()) ctx.drawText(textRenderer, "✦", sx + 5, sy + 4, 0x885A2E7A, false);
			} else {
				EstiloLivro.slot(ctx, sx - 1, sy - 1, 18, slot.id < 4);
			}
		}
		// Partes: pronta (moldura dourada e o material apagado), em construção (barra de progresso)
		for (Encaixe e : Encaixe.values()) {
			Slot s = handler.slots.get(e.ordinal());
			int sx = x + s.x, sy = y + s.y;
			Material pronta = handler.pronta(e);
			if (pronta != null) {
				ctx.fill(sx - 2, sy - 2, sx + 18, sy - 1, EstiloLivro.OURO);
				ctx.fill(sx - 2, sy + 17, sx + 18, sy + 18, EstiloLivro.OURO);
				ctx.fill(sx - 2, sy - 2, sx - 1, sy + 18, EstiloLivro.OURO);
				ctx.fill(sx + 17, sy - 2, sx + 18, sy + 18, EstiloLivro.OURO);
				if (!s.hasStack()) {
					ctx.drawItem(new ItemStack(pronta.item), sx, sy);
					ctx.fill(sx, sy, sx + 16, sy + 16, 200, 0x88E8D8B0);
				}
			}
			if (handler.atual() == e.ordinal()) {
				int w = Math.round(16 * handler.fracao());
				ctx.fill(sx, sy + 17, sx + 16, sy + 19, 0xFF5A2E14);
				ctx.fill(sx, sy + 17, sx + w, sy + 19, EstiloLivro.OURO);
			}
		}
		// rótulos dos potes
		pequeno(ctx, Text.translatable("costura.magia.potes"), x + 98, y + 22);
		Situacao s = handler.avaliar();
		Text msg = s == Situacao.CONSTRUINDO && handler.atual() >= 0
				? Text.translatable(s.chave(), Encaixe.values()[handler.atual()].nome())
				: Text.translatable(s.chave());
		Formatting cor = s == Situacao.CONSTRUINDO || s == Situacao.PRONTA ? Formatting.DARK_GREEN
				: s == Situacao.OCUPADA ? Formatting.DARK_PURPLE : Formatting.DARK_RED;
		int ty = y + 62;
		for (OrderedText linha : textRenderer.wrapLines(msg.copy().formatted(cor), 78)) {
			if (ty > y + 72) break;
			ctx.drawText(textRenderer, linha, x + 94, ty, EstiloLivro.TINTA, false);
			ty += 9;
		}
		painel(ctx);
	}

	/** Um pote de vidro em volta do espaço. */
	private void pote(DrawContext ctx, int sx, int sy) {
		ctx.fill(sx - 1, sy - 9, sx + 17, sy + 19, 0x55C8E0E8);          // vidro
		ctx.fill(sx - 2, sy - 9, sx - 1, sy + 19, 0xAA6E8890);
		ctx.fill(sx + 17, sy - 9, sx + 18, sy + 19, 0xAA6E8890);
		ctx.fill(sx - 2, sy + 19, sx + 18, sy + 20, 0xAA6E8890);
		ctx.fill(sx - 1, sy - 12, sx + 17, sy - 9, 0xFF6A4A2A);           // tampa de rolha
		ctx.fill(sx + 1, sy - 7, sx + 2, sy + 15, 0x66FFFFFF);            // brilho
	}

	private void pequeno(DrawContext ctx, Text t, int px, int py) {
		ctx.drawText(textRenderer, t, px, py, EstiloLivro.TINTA_CLARA, false);
	}

	private void costura(DrawContext ctx, int x0, int y0, int x1, int y1) {
		int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
		for (int i = 0; i <= n; i += 2) {
			int px = x0 + (x1 - x0) * i / Math.max(1, n), py = y0 + (y1 - y0) * i / Math.max(1, n);
			ctx.fill(px, py, px + 1, py + 1, 0xFF6E5A40);
		}
	}

	/** Página direita: status e habilidades do servo com as partes prontas ou colocadas. */
	private void painel(DrawContext ctx) {
		int px = x + backgroundWidth + ESPACO + 8, largura = 152, ty;
		ctx.drawText(textRenderer, Text.translatable("costura.magia.previa"), px, y + 9, EstiloLivro.TINTA, false);
		EstiloLivro.ornamento(ctx, px, y + 20, largura);
		ty = y + 26;
		Material tronco = handler.previsto(Encaixe.TRONCO), bracos = handler.previsto(Encaixe.BRACOS), pernas = handler.previsto(Encaixe.PERNAS);
		String vida = tronco == null ? "?" : String.valueOf((int) tronco.vida / 2);
		String armadura = tronco == null ? "?" : String.valueOf((int) tronco.armadura);
		String dano = bracos == null ? "?" : String.valueOf((int) bracos.dano);
		String vel = pernas == null ? "?" : String.valueOf(Math.round(pernas.velocidade * 100 / 0.25));
		ctx.drawText(textRenderer, Text.translatable("costura.magia.status", vida, armadura), px, ty, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, Text.translatable("costura.magia.status2", dano, vel), px, ty + 10, EstiloLivro.TINTA, false);
		ty += 24;
		boolean alguma = false;
		for (Encaixe e : Encaixe.values()) {
			Material m = handler.previsto(e);
			if (m == null) continue;
			alguma = true;
			Text t = Text.empty().append(e.nome().copy().formatted(Formatting.DARK_GRAY)).append(": ").append(m.efeito(e));
			for (OrderedText linha : textRenderer.wrapLines(t, largura)) {
				if (ty > y + backgroundHeight - 12) return;
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA, false);
				ty += 9;
			}
			ty += 2;
		}
		com.magia.servo.Encanto en = handler.encanto();
		if (en != null) {
			Text t = Text.empty().append(en.nome().copy().formatted(Formatting.DARK_PURPLE)).append(": ").append(en.efeito());
			for (OrderedText linha : textRenderer.wrapLines(t, largura)) {
				if (ty > y + backgroundHeight - 12) return;
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA, false);
				ty += 9;
			}
		}
		if (!alguma) {
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable("costura.magia.dica"), largura)) {
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA_CLARA, false);
				ty += 9;
			}
		}
	}

	/** Clique direito numa parte pronta (com o cursor vazio): descostura ela. */
	@Override
	public boolean mouseClicked(double mx, double my, int botao) {
		if (botao == 1 && handler.getCursorStack().isEmpty() && focusedSlot != null && focusedSlot.id < 4) {
			Encaixe e = Encaixe.values()[focusedSlot.id];
			if ((handler.pronta(e) != null || handler.atual() == e.ordinal()) && client != null && client.interactionManager != null) {
				client.interactionManager.clickButton(handler.syncId, e.ordinal());
				return true;
			}
		}
		return super.mouseClicked(mx, my, botao);
	}

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX + 86, titleY, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, EstiloLivro.TINTA_CLARA, false);
	}

	@Override
	protected void drawMouseoverTooltip(DrawContext ctx, int mouseX, int mouseY) {
		if (focusedSlot != null && focusedSlot.id < 4 && handler.getCursorStack().isEmpty()) {
			Encaixe e = Encaixe.values()[focusedSlot.id];
			if (handler.pronta(e) != null || handler.atual() == e.ordinal()) {
				List<OrderedText> linhas = new ArrayList<>();
				Material m = handler.pronta(e);
				linhas.add(e.nome().copy().formatted(Formatting.GOLD).asOrderedText());
				if (m != null) linhas.add(Text.translatable("costura.magia.pronta", m.item.getName()).formatted(Formatting.GREEN).asOrderedText());
				linhas.add(Text.translatable("costura.magia.descosturar").formatted(Formatting.GRAY).asOrderedText());
				ctx.drawOrderedTooltip(textRenderer, linhas, mouseX, mouseY);
				return;
			}
		}
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id < MesaDeCosturaBlockEntity.TAMANHO) {
			List<OrderedText> linhas = new ArrayList<>();
			int id = focusedSlot.id;
			if (id == MesaDeCosturaBlockEntity.ENCANTO) {
				linhas.add(Text.translatable("costura.magia.encanto").formatted(Formatting.LIGHT_PURPLE).asOrderedText());
				linhas.addAll(textRenderer.wrapLines(Text.translatable("costura.magia.encanto.dica").formatted(Formatting.GRAY), 170));
				for (com.magia.servo.Encanto en : com.magia.servo.Encanto.values()) {
					linhas.add(Text.literal(" • ").append(en.item.getName())
							.append(Text.literal(": ").append(en.efeito()).formatted(Formatting.GRAY)).asOrderedText());
				}
			} else if (id >= MesaDeCosturaBlockEntity.POTE_CARNE) {
				String pote = id == MesaDeCosturaBlockEntity.POTE_CARNE ? "carne" : id == MesaDeCosturaBlockEntity.POTE_OSSO ? "osso" : "linha";
				int gasto = id == MesaDeCosturaBlockEntity.POTE_CARNE ? MesaDeCosturaBlockEntity.GASTO_CARNE
						: id == MesaDeCosturaBlockEntity.POTE_OSSO ? MesaDeCosturaBlockEntity.GASTO_OSSO : MesaDeCosturaBlockEntity.GASTO_LINHA;
				linhas.add(Text.translatable("costura.magia.pote." + pote).formatted(Formatting.GOLD).asOrderedText());
				linhas.addAll(textRenderer.wrapLines(Text.translatable("costura.magia.pote.dica", gasto).formatted(Formatting.GRAY), 170));
			} else {
				Encaixe e = Encaixe.values()[id];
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
