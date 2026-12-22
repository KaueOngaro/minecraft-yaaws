package com.magia.client;

import com.magia.altar.ReceitasDoAltar;
import com.magia.altar.ReceitasDoAltar.Ingrediente;
import com.magia.feitico.Feitico;
import com.magia.feitico.Modificador;
import com.magia.runas.MesaDeRunasScreenHandler;
import com.magia.runas.MesaDeRunasScreenHandler.Resultado;
import com.magia.runas.MesaDeRunasScreenHandler.Situacao;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tela da Mesa de Runas no estilo de livro: grimório, reagente do modificador e tinta na página
 * esquerda; na direita, a lista dos feitiços do grimório para escolher qual recebe o modificador.
 */
public class MesaDeRunasScreen extends HandledScreen<MesaDeRunasScreenHandler> {
	private static final int LARGURA_PAINEL = 170, ESPACO = 6, LINHA = 22, VISIVEIS = 6;

	private EstiloLivro.BotaoDeCouro botaoGravar;
	private int rolagem = 0;
	private Feitico feiticoApontado = null;

	public MesaDeRunasScreen(MesaDeRunasScreenHandler handler, PlayerInventory inventario, Text titulo) {
		super(handler, inventario, titulo);
		backgroundWidth = 176;
		backgroundHeight = 166;
		playerInventoryTitleY = backgroundHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		x = (width - (backgroundWidth + ESPACO + LARGURA_PAINEL)) / 2;
		botaoGravar = addDrawableChild(new EstiloLivro.BotaoDeCouro(x + 110, y + 58, 60, 16,
				Text.translatable("runas.magia.gravar"),
				b -> client.interactionManager.clickButton(handler.syncId, MesaDeRunasScreenHandler.BOTAO_GRAVAR)));
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		botaoGravar.active = handler.avaliar().situacao() == Situacao.PRONTO;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	// ---------- Desenho ----------

	@Override
	protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
		EstiloLivro.livro(ctx, x, y, backgroundWidth, ESPACO, LARGURA_PAINEL, backgroundHeight);
		for (Slot slot : handler.slots) {
			EstiloLivro.slot(ctx, x + slot.x - 1, y + slot.y - 1, 18, slot.id == MesaDeRunasScreenHandler.GRIMORIO);
		}
		previa(ctx);
		lista(ctx, mouseX, mouseY);
	}

	/** Página esquerda: o feitiço escolhido, os modificadores que ele tem e o que vai ganhar. */
	private void previa(DrawContext ctx) {
		Resultado r = handler.avaliar();
		int px = x + 60, largura = 108;
		Feitico f = r.feitico();
		if (f != null) {
			EstiloLivro.iconeFeitico(ctx, f, px, y + 18, 18);
			ctx.drawText(textRenderer, textRenderer.trimToWidth(f.nome().getString(), largura - 22), px + 22, y + 19, EstiloLivro.TINTA, false);
			int mx = px + 22;
			for (Modificador mod : f.modificadores()) {
				EstiloLivro.iconeModificador(ctx, mod, mx, y + 29, 9);
				mx += 11;
			}
			if (r.situacao() == Situacao.PRONTO || r.situacao() == Situacao.SEM_TINTA || r.situacao() == Situacao.FALTA_REAGENTE) {
				// o novo, piscando em dourado
				float brilho = (float) (Math.sin(System.currentTimeMillis() / 180.0) + 1) / 2;
				int cor = 0xFF000000 | EstiloLivro.misturar(0xB08A30, 0xFFE070, brilho);
				ctx.fill(mx - 1, y + 28, mx + 10, y + 39, cor);
				EstiloLivro.iconeModificador(ctx, r.modificador(), mx, y + 29, 9);
			}
		}
		boolean bom = r.situacao() == Situacao.PRONTO;
		Text msg = switch (r.situacao()) {
			case NAO_COMBINA -> Text.translatable(r.situacao().chave(), r.modificador().nome(), f.manifestacao().nome());
			case JA_TEM -> Text.translatable(r.situacao().chave(), r.modificador().nome());
			case PRONTO -> Text.translatable(r.situacao().chave(), r.modificador().nome());
			default -> Text.translatable(r.situacao().chave());
		};
		int ty = y + 42;
		for (OrderedText linha : textRenderer.wrapLines(msg.copy().formatted(bom ? Formatting.DARK_GREEN : Formatting.DARK_RED), largura)) {
			if (ty > y + 52) break;
			ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA, false);
			ty += 9;
		}
	}

	private int painelX() {
		return x + backgroundWidth + ESPACO + 8;
	}

	/** Página direita: a lista dos feitiços do grimório. */
	private void lista(DrawContext ctx, int mouseX, int mouseY) {
		int px = painelX(), largura = 150;
		ctx.drawText(textRenderer, Text.translatable("runas.magia.lista"), px, y + 9, EstiloLivro.TINTA, false);
		EstiloLivro.ornamento(ctx, px, y + 20, largura);

		List<Feitico> feiticos = handler.feiticos();
		feiticoApontado = null;
		if (feiticos.isEmpty()) {
			int ty = y + 30;
			String chave = handler.grimorio().isEmpty() ? "runas.magia.lista.sem_grimorio" : "runas.magia.lista.vazia";
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable(chave), largura)) {
				ctx.drawText(textRenderer, linha, px, ty, EstiloLivro.TINTA_CLARA, false);
				ty += 10;
			}
			return;
		}
		rolagem = Math.max(0, Math.min(rolagem, feiticos.size() - VISIVEIS));
		for (int k = rolagem; k < Math.min(feiticos.size(), rolagem + VISIVEIS); k++) {
			Feitico f = feiticos.get(k);
			int ry = y + 26 + (k - rolagem) * LINHA;
			boolean sob = mouseX >= px - 2 && mouseX < px + largura && mouseY >= ry && mouseY < ry + LINHA - 1;
			if (k == handler.escolhido()) ctx.fill(px - 2, ry, px + largura, ry + LINHA - 1, 0x40805020);
			else if (sob) ctx.fill(px - 2, ry, px + largura, ry + LINHA - 1, 0x18805020);
			if (sob) feiticoApontado = f;

			EstiloLivro.iconeFeitico(ctx, f, px, ry + 1, 19);
			ctx.drawText(textRenderer, textRenderer.trimToWidth(f.nome().getString(), largura - 26), px + 23, ry + 2, EstiloLivro.TINTA, false);
			if (f.modificadores().isEmpty()) {
				ctx.drawText(textRenderer, f.manifestacao().nome().getString(), px + 23, ry + 12, EstiloLivro.TINTA_CLARA, false);
			} else {
				int mx = px + 23;
				for (Modificador mod : f.modificadores()) {
					EstiloLivro.iconeModificador(ctx, mod, mx, ry + 11, 9);
					mx += 11;
				}
			}
			// O reagente na mesa não serve para este feitiço: apaga a linha
			if (!handler.serve(f)) ctx.fill(px - 2, ry, px + largura, ry + LINHA - 1, 0x99E8D8B0);
		}
		// Barra de rolagem
		if (feiticos.size() > VISIVEIS) {
			int topo = y + 26, altura = VISIVEIS * LINHA - 1, bx0 = px + largura + 2;
			ctx.fill(bx0, topo, bx0 + 3, topo + altura, 0x30805020);
			int polegar = Math.max(10, altura * VISIVEIS / feiticos.size());
			int pos = topo + (altura - polegar) * rolagem / (feiticos.size() - VISIVEIS);
			ctx.fill(bx0, pos, bx0 + 3, pos + polegar, 0xFF5A2E14);
		}
	}

	@Override
	protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
		ctx.drawText(textRenderer, title, titleX, titleY, EstiloLivro.TINTA, false);
		ctx.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, EstiloLivro.TINTA_CLARA, false);
	}

	@Override
	protected void drawMouseoverTooltip(DrawContext ctx, int mouseX, int mouseY) {
		if (focusedSlot != null && !focusedSlot.hasStack() && focusedSlot.id <= MesaDeRunasScreenHandler.TINTA) {
			String chave = switch (focusedSlot.id) {
				case MesaDeRunasScreenHandler.GRIMORIO -> "grimorio";
				case MesaDeRunasScreenHandler.MODIFICADOR -> "modificador";
				default -> "tinta";
			};
			List<OrderedText> linhas = new ArrayList<>();
			linhas.add(Text.translatable("runas.magia.espaco." + chave).formatted(Formatting.GOLD).asOrderedText());
			linhas.addAll(textRenderer.wrapLines(Text.translatable("runas.magia.espaco." + chave + ".dica").formatted(Formatting.GRAY), 170));
			if (chave.equals("modificador")) {
				for (Map.Entry<Modificador, Ingrediente> e : ReceitasDoAltar.MODIFICADORES.entrySet()) {
					linhas.add(Text.literal(" • ").append(e.getKey().nome())
							.append(Text.literal(": " + e.getValue().quantidade() + "× ").formatted(Formatting.GRAY))
							.append(e.getValue().item().getName().copy().formatted(Formatting.GRAY)).asOrderedText());
				}
			}
			ctx.drawOrderedTooltip(textRenderer, linhas, mouseX, mouseY);
			return;
		}
		if (feiticoApontado != null) {
			List<Text> linhas = new ArrayList<>();
			linhas.add(feiticoApontado.nome());
			linhas.add(feiticoApontado.combinacao().formatted(Formatting.GRAY));
			for (Modificador mod : feiticoApontado.modificadores()) linhas.add(Text.literal(" + ").append(mod.nome()));
			Modificador mod = ReceitasDoAltar.modificadorDe(handler.reagente());
			if (mod != null && !handler.serve(feiticoApontado)) {
				linhas.add(Text.translatable(feiticoApontado.tem(mod) ? "runas.magia.ja_tem_curto" : "runas.magia.nao_serve_curto", mod.nome())
						.formatted(Formatting.RED));
			}
			ctx.drawTooltip(textRenderer, linhas, mouseX, mouseY);
			return;
		}
		super.drawMouseoverTooltip(ctx, mouseX, mouseY);
	}

	// ---------- Mouse ----------

	@Override
	public boolean mouseClicked(double mx, double my, int botao) {
		int px = painelX();
		List<Feitico> feiticos = handler.feiticos();
		if (botao == 0 && mx >= px - 2 && mx < px + 150) {
			for (int k = rolagem; k < Math.min(feiticos.size(), rolagem + VISIVEIS); k++) {
				int ry = y + 26 + (k - rolagem) * LINHA;
				if (my >= ry && my < ry + LINHA - 1) {
					int id = MesaDeRunasScreenHandler.BOTAO_ESCOLHER + k;
					handler.onButtonClick(client.player, id);
					client.interactionManager.clickButton(handler.syncId, id);
					client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.3f));
					return true;
				}
			}
		}
		return super.mouseClicked(mx, my, botao);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
		if (mx >= painelX() - 8) {
			rolagem -= (int) Math.signum(vertical);
			return true;
		}
		return super.mouseScrolled(mx, my, horizontal, vertical);
	}
}
