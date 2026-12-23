package com.magia.client;

import com.magia.vassoura.VassouraEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** A vassoura em voo: inclina nas curvas, empina ao subir e deixa um rastro de luz. */
public class VassouraRenderer extends EntityRenderer<VassouraEntity> {
	private static final int[] CORES = {0xFFE08A, 0xC77BFF, 0x7FD4FF};

	public VassouraRenderer(EntityRendererFactory.Context contexto) {
		super(contexto);
		shadowRadius = 0.5f;
	}

	@Override
	public void render(VassouraEntity v, float giro, float delta, MatrixStack m, VertexConsumerProvider vc, int luz) {
		boolean acesa = v.carga() > 0;
		m.push();
		m.translate(0, VassouraEntity.ALTURA_DO_CABO, 0);
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - giro));
		m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(delta, v.empinarAntes, v.empinar)));
		m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-MathHelper.lerp(delta, v.rolarAntes, v.rolar)));
		DesenhoDaVassoura.desenhar(m, vc, luz, OverlayTexture.DEFAULT_UV, v.age + delta, acesa);
		m.pop();
		if (acesa && v.rastro.size() > 2) rastro(v, delta, m, vc);
		super.render(v, giro, delta, m, vc, luz);
	}

	/** Três fitas de luz trançadas saindo das cerdas. */
	private void rastro(VassouraEntity v, float delta, MatrixStack m, VertexConsumerProvider vc) {
		Vec3d aqui = v.getLerpedPos(delta);
		double g = Math.toRadians(v.getYaw(delta));
		List<Vec3d> pontos = new ArrayList<>(v.rastro);
		pontos.set(0, aqui.add(Math.sin(g) * 1.05, VassouraEntity.ALTURA_DO_CABO, -Math.cos(g) * 1.05));   // o começo anda colado na cauda
		VertexConsumer q = vc.getBuffer(RenderLayer.getLightning());
		var p = m.peek().getPositionMatrix();
		int n = pontos.size();
		for (int f = 0; f < 3; f++) {
			for (int i = 0; i + 1 < n; i++) {
				Vec3d a = onda(pontos, i, f, v.age + delta).subtract(aqui), b = onda(pontos, i + 1, f, v.age + delta).subtract(aqui);
				float ta = 1 - i / (n - 1f), tb = 1 - (i + 1) / (n - 1f), la = 0.075f * ta, lb = 0.075f * tb;
				int ca = DesenhoDaVassoura.cor(CORES[f], 0.6f * ta), cb = DesenhoDaVassoura.cor(CORES[f], 0.6f * tb);
				Vec3d dir = b.subtract(a);
				Vec3d l = new Vec3d(-dir.z, 0, dir.x);
				l = l.lengthSquared() < 1e-6 ? new Vec3d(1, 0, 0) : l.normalize();
				Vec3d alto = dir.lengthSquared() < 1e-8 ? new Vec3d(0, 1, 0) : dir.crossProduct(l).normalize();
				for (Vec3d eixo : new Vec3d[]{alto, l}) {   // folha em pé e folha deitada
					for (int s = -1; s <= 1; s += 2) {
						ponto(q, p, a, eixo, -la * s, ca);
						ponto(q, p, a, eixo, la * s, ca);
						ponto(q, p, b, eixo, lb * s, cb);
						ponto(q, p, b, eixo, -lb * s, cb);
					}
				}
			}
		}
	}

	private static Vec3d onda(List<Vec3d> pontos, int i, int fita, float t) {
		double fase = i * 0.75 - t * 0.25 + fita * 2.1, r = 0.1 + 0.012 * i;
		Vec3d d = pontos.get(Math.max(0, i - 1)).subtract(pontos.get(Math.min(pontos.size() - 1, i + 1)));
		double h = Math.max(1e-4, d.horizontalLength());
		return pontos.get(i).add(-d.z / h * Math.cos(fase) * r, Math.sin(fase) * r, d.x / h * Math.cos(fase) * r);
	}

	private static void ponto(VertexConsumer q, org.joml.Matrix4f p, Vec3d o, Vec3d eixo, float k, int cor) {
		q.vertex(p, (float) (o.x + eixo.x * k), (float) (o.y + eixo.y * k), (float) (o.z + eixo.z * k)).color(cor);
	}

	@Override
	public Identifier getTexture(VassouraEntity v) {
		return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
	}
}
