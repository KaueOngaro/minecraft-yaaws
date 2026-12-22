package com.magia.client;

import com.magia.Magia;
import com.magia.feitico.Feitico;
import com.magia.item.GrimorioItem;
import com.magia.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/**
 * A barra de mana: uma fileira de 10 cristais em cima da fome, no estilo das barras do Minecraft.
 * É sempre uma fileira só: cada cristal vale 10% da mana máxima, e o número exato fica no meio dela.
 */
public class ManaHud {
	private static final Identifier VAZIA = Magia.id("hud/mana_vazia");
	private static final Identifier MEIA = Magia.id("hud/mana_meia");
	private static final Identifier CHEIA = Magia.id("hud/mana_cheia");
	private static final int COR_NUMERO = 0xFFE4F8FF, COR_CONTORNO = 0xFF0A1636;

	private static final ItemStack ICONE_GRIMORIO = new ItemStack(ModItems.GRIMORIO);

	private static float manaSuave = 50f;  // para a barra deslizar em vez de pular

	public static void registrar() {
		HudRenderCallback.EVENT.register(ManaHud::desenhar);
	}

	private static void desenhar(DrawContext ctx, RenderTickCounter contador) {
		MinecraftClient cliente = MinecraftClient.getInstance();
		if (cliente.player == null || cliente.options.hudHidden || cliente.player.isSpectator()) {
			return;
		}
		int direita = ctx.getScaledWindowWidth() / 2 + 91;   // onde a barra de itens e a de fome terminam
		int altTela = ctx.getScaledWindowHeight();

		manaSuave += (ManaCliente.mana - manaSuave) * 0.25f;
		float fracao = Math.max(0f, Math.min(1f, manaSuave / Math.max(1f, ManaCliente.maximo)));
		int metades = Math.round(fracao * 20);
		if (metades == 0 && ManaCliente.mana >= 1f) metades = 1;   // só fica toda vazia se acabou mesmo

		int y = altTela - alturaDaBarra(cliente);
		for (int i = 0; i < 10; i++) {   // enche da direita para a esquerda, como a fome
			int x = direita - 9 - i * 8;
			ctx.drawGuiTexture(metades >= i * 2 + 2 ? CHEIA : metades == i * 2 + 1 ? MEIA : VAZIA, x, y, 9, 9);
		}
		// O número fica no meio da fileira, por cima dos cristais, com contorno escuro (como o nível de experiência)
		String numero = String.valueOf((int) ManaCliente.mana);
		int nx = direita - 41 - cliente.textRenderer.getWidth(numero) / 2;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				if (dx != 0 || dy != 0) ctx.drawText(cliente.textRenderer, numero, nx + dx, y + 1 + dy, COR_CONTORNO, false);
			}
		}
		ctx.drawText(cliente.textRenderer, numero, nx, y + 1, COR_NUMERO, false);

		if (cliente.player.isHolding(ModItems.VARINHA)) feiticoAtivo(ctx, cliente, direita + 6, altTela - 19);
	}

	/** Distância do fundo da tela: em cima da fome, subindo se ali tiver bolhas de ar ou a vida da montaria. */
	private static int alturaDaBarra(MinecraftClient cliente) {
		if (cliente.interactionManager == null || !cliente.interactionManager.hasStatusBars()) return 33;   // criativo: logo acima dos itens
		int altura = 49;
		if (cliente.player.getVehicle() instanceof LivingEntity montaria) {
			int coracoes = Math.min(30, (int) (montaria.getMaxHealth() + 0.5f) / 2);
			altura += Math.max(0, (coracoes + 9) / 10 - 1) * 10;
		}
		if (cliente.player.isSubmergedIn(FluidTags.WATER) || cliente.player.getAir() < cliente.player.getMaxAir()) altura += 10;
		return altura;
	}

	/** Com a varinha na mão: o feitiço preparado, ao lado da barra de itens. */
	private static void feiticoAtivo(DrawContext ctx, MinecraftClient cliente, int x, int y) {
		ItemStack grimorio = GrimorioItem.encontrar(cliente.player);
		Text feitico = grimorio.isEmpty() ? Text.translatable("hud.magia.sem_grimorio").formatted(Formatting.DARK_GRAY)
				: GrimorioItem.dados(grimorio).atual().<Text>map(Feitico::nome)
				.orElse(Text.translatable("hud.magia.grimorio_vazio").formatted(Formatting.DARK_GRAY));
		Feitico ativo = grimorio.isEmpty() ? null : GrimorioItem.dados(grimorio).atual().orElse(null);
		if (ativo != null) {
			EstiloLivro.iconeFeitico(ctx, ativo, x, y, 13);
		} else {
			ctx.getMatrices().push();
			ctx.getMatrices().translate(x, y + 1, 0);
			ctx.getMatrices().scale(0.75f, 0.75f, 1f);
			ctx.drawItem(grimorio.isEmpty() ? ICONE_GRIMORIO : grimorio, 0, 0);
			ctx.getMatrices().pop();
		}
		ctx.drawTextWithShadow(cliente.textRenderer, feitico, x + 15, y + 3, 0xFFFFFFFF);
	}
}
