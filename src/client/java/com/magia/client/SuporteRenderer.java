package com.magia.client;

import com.magia.vassoura.SuporteBlock;
import com.magia.vassoura.SuporteBlockEntity;
import com.magia.vassoura.VassouraItem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** A vassoura no suporte: flutua girando enquanto carrega e pousa nos ganchos quando está cheia. */
public class SuporteRenderer implements BlockEntityRenderer<SuporteBlockEntity> {
	private static final float POUSADA = 13.1f / 16, NO_ALTO = 1.55f;

	public SuporteRenderer(BlockEntityRendererFactory.Context contexto) {}

	@Override
	public void render(SuporteBlockEntity s, float delta, MatrixStack m, VertexConsumerProvider vc, int luz, int overlay) {
		if (s.vassoura().isEmpty() || s.getWorld() == null) return;
		float t = s.getWorld().getTime() % 72000 + delta;
		float alto = MathHelper.lerp(delta, s.alturaAntes, s.altura), y = MathHelper.lerp(alto, POUSADA, NO_ALTO) + alto * 0.05f * MathHelper.sin(t * 0.08f);
		int carga = VassouraItem.carga(s.vassoura());
		m.push();
		m.translate(0.5, 0, 0.5);
		if (alto > 0.05f) {
			float pulso = 0.75f + 0.25f * MathHelper.sin(t * 0.15f);
			DesenhoDaVassoura.luz(m, vc, 0.45f, y, 0.06f, 0.42f, 0xB46BFF, 0.55f * alto * pulso, 0.03f);
			for (int i = 0; i < 6; i++) {   // centelhas subindo do cristal até a vassoura
				float k = (t * 0.018f + i / 6f) % 1, a = i * 1.05f + t * 0.05f, r = 0.08f + 0.3f * k;
				m.push();
				m.translate(MathHelper.cos(a) * r, 0, MathHelper.sin(a) * r);
				float yy = MathHelper.lerp(k, 0.5f, y), g = 0.03f * alto;
				DesenhoDaVassoura.luz(m, vc, yy - 0.05f, yy + 0.05f, g, g, i % 2 == 0 ? 0xFFE08A : 0xD9A8FF, 1 - k * k, 1 - k * k);
				m.pop();
			}
		}
		m.translate(0, y, 0);
		// deitada nos dois ganchos, de lado para a frente do suporte
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-s.getCachedState().get(SuporteBlock.FACING).asRotation() + 90 + MathHelper.lerp(delta, s.giroAntes, s.giro)));
		int l = WorldRenderer.getLightmapCoordinates(s.getWorld(), s.getPos().up());
		DesenhoDaVassoura.desenhar(m, vc, l, overlay, t, carga > 0);
		m.pop();
	}

	@Override
	public boolean rendersOutsideBoundingBox(SuporteBlockEntity s) {
		return true;
	}
}
