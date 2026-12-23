package com.magia.client;

import com.magia.Magia;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** O modelo 3D da vassoura, usado no voo, no suporte e na mão. Origem = meio do cabo; a ponta aponta para -Z. */
final class DesenhoDaVassoura {
	private static final Identifier TEXTURA = Magia.id("textures/entity/vassoura.png");
	private static final Identifier BRILHO = Magia.id("textures/entity/vassoura_brilho.png");
	private static ModelPart modelo;

	private DesenhoDaVassoura() {}

	/**
	 * @param tempo ticks, para o lampião balançar
	 * @param acesa se tem carga (runas e lampião brilham)
	 */
	static void desenhar(MatrixStack m, VertexConsumerProvider vc, int luz, int overlay, float tempo, boolean acesa) {
		if (modelo == null) modelo = ModeloDaVassoura.molde().createModel();
		modelo.getChild("lampiao").pitch = MathHelper.sin(tempo * 0.11f) * 0.12f;
		m.push();
		m.scale(-1, -1, 1);
		modelo.render(m, vc.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURA)), luz, overlay);
		if (acesa) modelo.render(m, vc.getBuffer(RenderLayer.getEyes(BRILHO)), luz, OverlayTexture.DEFAULT_UV);
		m.pop();
	}

	/** Uma luz em pé (duas folhas cruzadas) que vai sumindo de baixo para cima. */
	static void luz(MatrixStack m, VertexConsumerProvider vc, float y0, float y1, float r0, float r1, int cor, float a0, float a1) {
		VertexConsumer v = vc.getBuffer(RenderLayer.getLightning());
		for (int i = 0; i < 2; i++) {
			m.push();
			m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45 + i * 90));
			var p = m.peek().getPositionMatrix();
			for (int s = -1; s <= 1; s += 2) {   // os dois lados da folha
				v.vertex(p, -r0 * s, y0, 0).color(cor(cor, a0));
				v.vertex(p, r0 * s, y0, 0).color(cor(cor, a0));
				v.vertex(p, r1 * s, y1, 0).color(cor(cor, a1));
				v.vertex(p, -r1 * s, y1, 0).color(cor(cor, a1));
			}
			m.pop();
		}
	}

	static int cor(int rgb, float alfa) {
		return Math.round(MathHelper.clamp(alfa, 0, 1) * 255) << 24 | rgb & 0xFFFFFF;
	}
}
