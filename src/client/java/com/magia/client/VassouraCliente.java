package com.magia.client;

import com.magia.bloco.ModBlocks;
import com.magia.entity.ModEntities;
import com.magia.item.ModItems;
import com.magia.vassoura.VassouraEntity;
import com.magia.vassoura.VassouraItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.util.math.RotationAxis;

/** Tudo da vassoura que é só da tela: teclas do voo, desenho na mão e o medidor de carga. */
final class VassouraCliente {
	private static boolean correndo;

	private VassouraCliente() {}

	static void registrar() {
		EntityRendererRegistry.register(ModEntities.VASSOURA, VassouraRenderer::new);
		BlockEntityRendererFactories.register(ModBlocks.SUPORTE_DE_VASSOURA_ENTIDADE, SuporteRenderer::new);
		ClientTickEvents.START_CLIENT_TICK.register(VassouraCliente::teclas);
		HudRenderCallback.EVENT.register(VassouraCliente::medidor);
		BuiltinItemRendererRegistry.INSTANCE.register(ModItems.VASSOURA, (stack, modo, m, vc, luz, overlay) -> {
			m.push();
			m.translate(0.5, 0.5, 0.5);
			m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));   // de pé, com a ponta para cima
			float t = modo == ModelTransformationMode.GUI ? 0 : (System.currentTimeMillis() % 3_600_000) / 50f;
			DesenhoDaVassoura.desenhar(m, vc, luz, overlay, t, VassouraItem.carga(stack) > 0);
			m.pop();
		});
	}

	private static void teclas(MinecraftClient c) {
		if (c.player == null || !(c.player.getVehicle() instanceof VassouraEntity v)) {
			correndo = false;
			return;
		}
		GameOptions o = c.options;
		float frente = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
		float lado = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
		if (frente <= 0) correndo = false;
		else if (o.sprintKey.isPressed()) correndo = true;   // como a pé: continua correndo até soltar o W
		v.comandos(frente, lado, o.jumpKey.isPressed(), o.sneakKey.isPressed(), correndo);
	}

	/** Barrinha vertical ao lado da barra de itens, do lado esquerdo. */
	private static void medidor(DrawContext ctx, RenderTickCounter contador) {
		MinecraftClient c = MinecraftClient.getInstance();
		if (c.player == null || c.options.hudHidden || !(c.player.getVehicle() instanceof VassouraEntity v)) return;
		int alt = 48, x = ctx.getScaledWindowWidth() / 2 - 91 - 44, y = ctx.getScaledWindowHeight() - alt - 6;
		float f = v.carga() / (float) VassouraItem.CARGA_MAXIMA;
		int cheio = Math.round((alt - 4) * f), topo = y + alt - 2 - cheio;
		boolean pouca = v.carga() < 30 * 20;
		ctx.fill(x, y, x + 9, y + alt, 0xFF2A1A0A);
		ctx.fill(x + 1, y + 1, x + 8, y + alt - 1, 0xFFB07A2A);
		ctx.fill(x + 2, y + 2, x + 7, y + alt - 2, 0xFF140A1E);
		if (cheio > 0) {
			ctx.fillGradient(x + 2, topo, x + 7, y + alt - 2, pouca ? 0xFFFF7A5A : 0xFFE6B8FF, pouca ? 0xFFB02020 : 0xFF7A2FD0);
			ctx.fill(x + 3, topo, x + 4, y + alt - 2, 0x50FFFFFF);
		}
		for (int i = 1; i < 5; i++) ctx.fill(x + 1, y + 1 + (alt - 2) * i / 5, x + 3, y + 2 + (alt - 2) * i / 5, 0xFFB07A2A);
		int s = v.carga() / 20;
		String texto = c.player.isCreative() ? "∞" : String.format("%d:%02d", s / 60, s % 60);
		ctx.drawTextWithShadow(c.textRenderer, texto, x - 3 - c.textRenderer.getWidth(texto), y + alt - 10, pouca && !c.player.isCreative() ? 0xFFFF6A5A : 0xFFE6D0FF);
	}
}
