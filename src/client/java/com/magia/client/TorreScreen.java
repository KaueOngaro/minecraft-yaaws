package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.mana.Torre;
import com.magia.mana.TorrePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** A tela do Cristal de Mana: altura da torre, mana que ela dá e a escolha da afinidade. */
public class TorreScreen extends Screen {
	private static final int LARGURA = 176, ALTURA = 150, ICONE = 24, PASSO = 30;

	private final BlockPos cristal;
	private final int altura;
	private int afinidade;
	private int x0, y0;

	public TorreScreen(BlockPos cristal, int altura, int afinidade) {
		super(Text.translatable("tela.magia.torre.titulo"));
		this.cristal = cristal;
		this.altura = altura;
		this.afinidade = afinidade;
	}

	/** O servidor manda abrir a tela quando o jogador se liga ao cristal. */
	public static void registrar() {
		ClientPlayNetworking.registerGlobalReceiver(TorrePayloads.Abrir.ID, (mensagem, contexto) ->
				contexto.client().setScreen(new TorreScreen(mensagem.cristal(), mensagem.altura(), mensagem.afinidade())));
	}

	@Override
	protected void init() {
		x0 = (width - LARGURA) / 2;
		y0 = (height - ALTURA) / 2;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private int iconeX(int i) {
		return x0 + (LARGURA - (4 * PASSO + ICONE)) / 2 + i % 5 * PASSO;
	}

	private int iconeY(int i) {
		return y0 + 70 + i / 5 * PASSO;
	}

	private int sob(double mx, double my) {
		for (int i = 0; i < Elemento.MATRIZ.length; i++) {
			if (mx >= iconeX(i) && mx < iconeX(i) + ICONE && my >= iconeY(i) && my < iconeY(i) + ICONE) return i;
		}
		return -1;
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		ctx.fill(x0 - 7, y0 - 7, x0 + LARGURA + 7, y0 + ALTURA + 7, 0xFF1A0A04);
		ctx.fill(x0 - 6, y0 - 6, x0 + LARGURA + 6, y0 + ALTURA + 6, 0xFF4A2412);
		EstiloLivro.pagina(ctx, x0, y0, LARGURA, ALTURA, false);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		centro(ctx, title, y0 + 9, EstiloLivro.DOURADO);
		EstiloLivro.ornamento(ctx, x0 + 24, y0 + 21, LARGURA - 48);
		// Altura e mana, com a barra de progresso até a altura máxima
		centro(ctx, Text.translatable("tela.magia.torre.altura", altura, Torre.ALTURA_MAXIMA, (int) Torre.mana(altura)), y0 + 28, EstiloLivro.TINTA);
		int bx = x0 + 22, bl = LARGURA - 44, by = y0 + 41;
		ctx.fill(bx, by, bx + bl, by + 6, 0xFF1A1030);
		ctx.fill(bx + 1, by + 1, bx + 1 + Math.round((bl - 2) * altura / (float) Torre.ALTURA_MAXIMA), by + 5, 0xFF3EA0F5);
		centro(ctx, Text.translatable("tela.magia.torre.afinidade"), y0 + 55, EstiloLivro.TINTA);

		int sob = sob(mouseX, mouseY);
		for (int i = 0; i < Elemento.MATRIZ.length; i++) {
			Elemento e = Elemento.MATRIZ[i];
			int x = iconeX(i), y = iconeY(i), cor = EstiloLivro.CORES.get(e);
			if (i == afinidade) ctx.fill(x - 2, y - 2, x + ICONE + 2, y + ICONE + 2, EstiloLivro.OURO);
			else if (i == sob) ctx.fill(x - 1, y - 1, x + ICONE + 1, y + ICONE + 1, 0xFFB08A30);
			ctx.fill(x, y, x + ICONE, y + ICONE, 0xFF1A0A04);
			ctx.drawTexture(Magia.id("textures/gui/fundo/" + e.id + ".png"), x + 1, y + 1, ICONE - 2, ICONE - 2, 0, 0, 16, 16, 16, 16);
			int clara = EstiloLivro.misturar(cor, 0xFFF8E8, 0.82f);
			ctx.setShaderColor(0f, 0f, 0f, 0.6f);
			ctx.drawTexture(Magia.id("textures/gui/elemento/" + e.id + ".png"), x + 5, y + 5, 16, 16, 0, 0, 16, 16, 16, 16);
			ctx.setShaderColor(((clara >> 16) & 255) / 255f, ((clara >> 8) & 255) / 255f, (clara & 255) / 255f, 1f);
			ctx.drawTexture(Magia.id("textures/gui/elemento/" + e.id + ".png"), x + 4, y + 4, 16, 16, 0, 0, 16, 16, 16, 16);
			ctx.setShaderColor(1f, 1f, 1f, 1f);
		}
		Text rodape = afinidade < 0 ? Text.translatable("tela.magia.torre.nenhuma")
				: Text.translatable("tela.magia.torre.atual", Text.translatable("elemento.magia." + Elemento.MATRIZ[afinidade].id));
		centro(ctx, rodape, y0 + ALTURA - 16, EstiloLivro.TINTA_CLARA);

		if (sob >= 0) {
			ctx.drawTooltip(textRenderer, List.of(Elemento.MATRIZ[sob].nome(),
					Text.translatable("tela.magia.torre.bonus").formatted(Formatting.GRAY),
					Text.translatable(sob == afinidade ? "tela.magia.torre.tirar" : "tela.magia.torre.escolher").formatted(Formatting.DARK_GRAY)), mouseX, mouseY);
		}
	}

	private void centro(DrawContext ctx, Text texto, int y, int cor) {
		ctx.drawText(textRenderer, texto, x0 + (LARGURA - textRenderer.getWidth(texto)) / 2, y, cor, false);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int botao) {
		int i = sob(mx, my);
		if (botao == 0 && i >= 0) {
			afinidade = i == afinidade ? -1 : i;   // clicar de novo tira a afinidade
			ClientPlayNetworking.send(new TorrePayloads.Escolher(cristal, afinidade));
			client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2f));
			return true;
		}
		return super.mouseClicked(mx, my, botao);
	}

	@Override
	public boolean keyPressed(int tecla, int codigo, int modificadores) {
		if (client.options.inventoryKey.matchesKey(tecla, codigo)) {
			close();
			return true;
		}
		return super.keyPressed(tecla, codigo, modificadores);
	}
}
