package com.magia.client;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Anota onde está a gema da varinha de cada jogador visto de fora, para o raio sair dela.
 * Não desenha nada: repete os movimentos que o jogo faz para pôr o item na mão (HeldItemFeatureRenderer).
 */
final class PontaDaVarinha extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
	/** Só vale para o quadro atual. */
	private static final Map<Integer, Vec3d> PONTAS = new HashMap<>();

	private PontaDaVarinha(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> contexto) {
		super(contexto);
	}

	static void registrar() {
		// Limpa a cada quadro: o boneco do inventário também passa por aqui, com posições que não são do mundo
		WorldRenderEvents.START.register(ctx -> PONTAS.clear());
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tipo, renderizador, ajudante, contexto) -> {
			if (renderizador instanceof PlayerEntityRenderer jogador) ajudante.register(new PontaDaVarinha(jogador));
		});
	}

	/** Posição da gema no mundo, ou null se o jogador não foi desenhado neste quadro. */
	static Vec3d de(PlayerEntity jogador) {
		return PONTAS.get(jogador.getId());
	}

	static boolean naDireita(PlayerEntity j) {
		return (j.getMainArm() == Arm.RIGHT) == (j.getActiveHand() == Hand.MAIN_HAND);
	}

	@Override
	public void render(MatrixStack m, VertexConsumerProvider consumidores, int luz, AbstractClientPlayerEntity jogador,
					   float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
		if (!RaiosNaTela.soltando(jogador)) return;
		ItemStack varinha = jogador.getStackInHand(jogador.getActiveHand());
		if (varinha.isEmpty()) return;
		MinecraftClient cliente = MinecraftClient.getInstance();
		boolean direita = naDireita(jogador);
		m.push();
		getContextModel().setArmAngle(direita ? Arm.RIGHT : Arm.LEFT, m);
		m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90));
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
		m.translate((direita ? 1 : -1) / 16f, 0.125f, -0.625f);
		cliente.getItemRenderer().getModel(varinha, jogador.getWorld(), jogador, jogador.getId()).getTransformation()
				.getTransformation(direita ? ModelTransformationMode.THIRD_PERSON_RIGHT_HAND : ModelTransformationMode.THIRD_PERSON_LEFT_HAND)
				.apply(!direita, m);
		m.translate(-0.5f, -0.5f, -0.5f);
		Vector3f p = m.peek().getPositionMatrix().transformPosition(13 / 16f, 12.5f / 16f, 0.5f, new Vector3f());   // o meio da gema na textura
		m.pop();
		PONTAS.put(jogador.getId(), cliente.gameRenderer.getCamera().getPos().add(p.x, p.y, p.z));
	}
}
