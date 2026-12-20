package com.magia.client;

import com.magia.item.GrimorioItem;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/**
 * Desenha o grimório pendurado no quadril esquerdo de quem carrega um.
 */
public class GrimorioNaCintura extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
	public GrimorioNaCintura(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> contexto) {
		super(contexto);
	}

	public static void registrar() {
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tipo, renderizador, ajudante, contexto) -> {
			if (renderizador instanceof PlayerEntityRenderer jogador) {
				ajudante.register(new GrimorioNaCintura(jogador));
			}
		});
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, int luz, AbstractClientPlayerEntity jogador,
					   float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
		if (jogador.isInvisible()) return;
		ItemStack grimorio = GrimorioItem.encontrar(jogador);
		// Se está na mão, já aparece lá; não desenha duas vezes
		if (grimorio.isEmpty() || grimorio == jogador.getMainHandStack() || grimorio == jogador.getOffHandStack()) return;

		matrizes.push();
		getContextModel().body.rotate(matrizes);              // acompanha o corpo (agachar etc.)
		matrizes.translate(4.6 / 16.0, 10.5 / 16.0, 0.0);      // quadril esquerdo
		if (jogador.isInSneakingPose()) matrizes.translate(0, 0, 0.05);
		matrizes.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-8)); // balança um pouco para fora
		matrizes.scale(0.42f, -0.42f, -0.42f);                 // o modelo do jogador tem o Y invertido
		matrizes.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
		MinecraftClient.getInstance().getItemRenderer().renderItem(jogador, grimorio, ModelTransformationMode.FIXED, false,
				matrizes, consumidores, jogador.getWorld(), luz, OverlayTexture.DEFAULT_UV, jogador.getId());
		matrizes.pop();
	}
}
