package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.EnumMap;
import java.util.Map;

/** Desenha e anima os projéteis 3D de Fogo, Água, Ar, Terra, Trovão, Gelo, Luz e Vazio. */
final class DesenhoDeProjetil {
	private static final int BRILHO = 0xF000F0;   // luz máxima: brilha no escuro
	private static final Map<Elemento, Identifier> TEXTURAS = new EnumMap<>(Elemento.class);

	static {
		for (Elemento e : new Elemento[]{Elemento.FOGO, Elemento.AGUA, Elemento.AR, Elemento.TERRA,
				Elemento.TROVAO, Elemento.GELO, Elemento.LUZ, Elemento.VAZIO}) {
			TEXTURAS.put(e, Magia.id("textures/entity/projetil/" + e.id + ".png"));
		}
	}

	private final Map<Elemento, ModelPart> modelos = new EnumMap<>(Elemento.class);

	DesenhoDeProjetil() {
		modelos.put(Elemento.FOGO, ModelosDeProjetil.fogo());
		modelos.put(Elemento.AGUA, ModelosDeProjetil.agua());
		modelos.put(Elemento.AR, ModelosDeProjetil.ar());
		modelos.put(Elemento.TERRA, ModelosDeProjetil.terra());
		modelos.put(Elemento.TROVAO, ModelosDeProjetil.trovao());
		modelos.put(Elemento.GELO, ModelosDeProjetil.gelo());
		modelos.put(Elemento.LUZ, ModelosDeProjetil.luz());
		modelos.put(Elemento.VAZIO, ModelosDeProjetil.vazio());
	}

	static boolean tem(Elemento e) {
		return TEXTURAS.containsKey(e);
	}

	static Identifier textura(Elemento e) {
		return TEXTURAS.get(e);
	}

	/** Recém-lançado e colado na câmera: não desenha, para não tapar a tela de quem conjurou. */
	static boolean pertoDemais(Entity p, EntityRenderDispatcher d) {
		return p.age < 2 && d.camera.getFocusedEntity().squaredDistanceTo(p) < 12.25;
	}

	void desenhar(Elemento el, Entity p, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int luz) {
		float t = p.age + tickDelta;
		ModelPart raiz = modelos.get(el);
		Identifier tex = TEXTURAS.get(el);
		RenderLayer brilhante = RenderLayer.getEntityTranslucentEmissive(tex);
		RenderLayer translucido = RenderLayer.getEntityTranslucent(tex);
		RenderLayer solido = RenderLayer.getEntityCutoutNoCull(tex);
		m.push();
		m.translate(0, p.getHeight() / 2, 0);
		// a frente do modelo (+X) aponta para onde o projétil voa
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerpAngleDegrees(tickDelta, p.prevYaw, p.getYaw()) - 90));
		m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(tickDelta, p.prevPitch, p.getPitch())));
		switch (el) {
			case FOGO -> {
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 14));
				for (int i = 0; i < 5; i++) {   // cada chama estica e encolhe no seu ritmo
					m.push();
					m.scale(1f + 0.3f * MathHelper.sin(t * 1.3f + i * 2.1f), 1, 1);
					parte(raiz, "chama" + i, m, vc, brilhante, BRILHO);
					m.pop();
				}
				parte(raiz, "nucleo", m, vc, brilhante, BRILHO);
				escala(m, 1f + 0.07f * MathHelper.sin(t * 0.9f));
				parte(raiz, "casca", m, vc, brilhante, BRILHO);
			}
			case AGUA -> {
				float b = 0.1f * MathHelper.sin(t * 0.8f);   // balança: estica de um lado, encolhe do outro
				m.scale(1 + b, 1 - b, 1 - b * 0.6f);
				parte(raiz, "miolo", m, vc, translucido, luz);
				parte(raiz, "pingo", m, vc, translucido, luz);
				parte(raiz, "gota", m, vc, translucido, luz);
			}
			case AR -> {
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 32));
				escala(m, 1.2f);
				for (String g : new String[]{"eco", "lamina", "fio"}) parte(raiz, g, m, vc, brilhante, BRILHO);
			}
			case TERRA -> {
				m.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(t * 16));   // rola para a frente
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 5));
				escala(m, 1.25f);
				parte(raiz, "pedra", m, vc, solido, luz);
				parte(raiz, "musgo", m, vc, solido, luz);
			}
			case TROVAO -> {   // muda de ângulo aos saltos, como um raio de verdade
				int salto = (int) (t / 2);
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(salto * 137.5f));
				m.scale(1f + 0.12f * (salto % 3 - 1), 1f + 0.2f * (salto % 2), 1);
				parte(raiz, "nucleo", m, vc, brilhante, BRILHO);
				if (salto % 3 != 0) parte(raiz, "galho", m, vc, brilhante, BRILHO);
				parte(raiz, "brilho", m, vc, brilhante, BRILHO);
			}
			case GELO -> {
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 12));
				escala(m, 1.15f);
				parte(raiz, "estaca", m, vc, translucido, luz);
				parte(raiz, "lasca", m, vc, translucido, luz);
			}
			case LUZ -> {
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 10));
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 13));
				parte(raiz, "centro", m, vc, brilhante, BRILHO);
				parte(raiz, "raios", m, vc, brilhante, BRILHO);
				escala(m, 1f + 0.15f * MathHelper.sin(t * 0.7f));
				parte(raiz, "pontas", m, vc, brilhante, BRILHO);
				parte(raiz, "halo", m, vc, brilhante, BRILHO);
			}
			case VAZIO -> {
				m.push();
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 6));
				parte(raiz, "esfera", m, vc, solido, luz);
				m.pop();
				m.push();
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(20 + 12 * MathHelper.sin(t * 0.15f)));
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 15));
				parte(raiz, "anel", m, vc, solido, BRILHO);
				m.pop();
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 9));
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * -20));
				parte(raiz, "anel2", m, vc, solido, BRILHO);
			}
			default -> { }
		}
		m.pop();
	}

	private static void escala(MatrixStack m, float s) {
		m.scale(s, s, s);
	}

	private static void parte(ModelPart raiz, String nome, MatrixStack m, VertexConsumerProvider vc, RenderLayer camada, int luz) {
		raiz.getChild(nome).render(m, vc.getBuffer(camada), luz, OverlayTexture.DEFAULT_UV);
	}
}
