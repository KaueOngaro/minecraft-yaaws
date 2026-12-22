package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.entity.ProjetilMagicoEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Projéteis com desenho próprio: o orbe de mana (Mana Blast), o espinho da Natureza e
 * os outros elementos (ver DesenhoDeProjetil). A Necromancia continua como um osso voando.
 */
public class ProjetilRenderer extends EntityRenderer<ProjetilMagicoEntity> {
	private static final Identifier MANA = Magia.id("textures/entity/projetil/mana.png");
	private static final Identifier ESPINHO = Magia.id("textures/entity/projetil/espinho.png");

	private final FlyingItemEntityRenderer<ProjetilMagicoEntity> comoItem;
	private final DesenhoDeProjetil desenho = new DesenhoDeProjetil();
	private final ModelPart nucleo, casca, espinho;

	public ProjetilRenderer(EntityRendererFactory.Context contexto) {
		super(contexto);
		comoItem = new FlyingItemEntityRenderer<>(contexto);
		// orbe: núcleo pequeno e uma casca maior em volta
		ModelData orbe = new ModelData();
		orbe.getRoot().addChild("nucleo", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -1.5f, -1.5f, 3, 3, 3), ModelTransform.NONE);
		orbe.getRoot().addChild("casca", ModelPartBuilder.create().uv(0, 6).cuboid(-2.5f, -2.5f, -2.5f, 5, 5, 5, new Dilation(0.2f)), ModelTransform.NONE);
		ModelPart raizOrbe = TexturedModelData.of(orbe, 32, 32).createModel();
		nucleo = raizOrbe.getChild("nucleo");
		casca = raizOrbe.getChild("casca");
		// espinho: grosso atrás e cada vez mais fino até a ponta (que fica em +X), com farpas
		ModelData e = new ModelData();
		ModelPartData r = e.getRoot().addChild("espinho", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-5, -1, -1, 3, 2, 2)
				.uv(0, 4).cuboid(-2, -0.75f, -0.75f, 3, 1.5f, 1.5f)
				.uv(0, 8).cuboid(1, -0.5f, -0.5f, 3, 1, 1)
				.uv(0, 11).cuboid(4, -0.25f, -0.25f, 2, 0.5f, 0.5f), ModelTransform.NONE);
		r.addChild("farpa1", ModelPartBuilder.create().uv(10, 0).cuboid(-0.5f, -2.2f, -0.25f, 1, 1.5f, 0.5f), ModelTransform.of(-3, 0, 0, 0, 0, -0.6f));
		r.addChild("farpa2", ModelPartBuilder.create().uv(10, 0).cuboid(-0.5f, 0.7f, -0.25f, 1, 1.5f, 0.5f), ModelTransform.of(-1, 0, 0, 0, 0, 0.6f));
		r.addChild("farpa3", ModelPartBuilder.create().uv(10, 0).cuboid(-0.25f, -0.5f, -2.2f, 0.5f, 1, 1.5f), ModelTransform.of(-2, 0, 0, 0, 0.6f, 0));
		espinho = TexturedModelData.of(e, 16, 16).createModel().getChild("espinho");
	}

	@Override
	public void render(ProjetilMagicoEntity p, float yaw, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int luz) {
		Elemento el = p.elemento();
		if (el != Elemento.NECROMANCIA && DesenhoDeProjetil.pertoDemais(p, dispatcher)) return;
		if (el == Elemento.ARCANO) {
			float t = p.age + tickDelta;
			m.push();
			m.translate(0, 0.1, 0);
			m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 18));
			m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 11));
			int brilho = 0xF000F0;   // luz máxima: brilha no escuro
			nucleo.render(m, vc.getBuffer(RenderLayer.getEntityTranslucentEmissive(MANA)), brilho, OverlayTexture.DEFAULT_UV);
			m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * -25));
			float pulso = 1f + 0.12f * MathHelper.sin(t * 0.6f);
			m.scale(pulso, pulso, pulso);
			casca.render(m, vc.getBuffer(RenderLayer.getEntityTranslucentEmissive(MANA)), brilho, OverlayTexture.DEFAULT_UV, 0xB0FFFFFF);
			m.pop();
		} else if (el == Elemento.NATUREZA) {
			m.push();
			m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerp(tickDelta, p.prevYaw, p.getYaw()) - 90));
			m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.lerp(tickDelta, p.prevPitch, p.getPitch())));
			m.scale(1.2f, 1.2f, 1.2f);
			espinho.render(m, vc.getBuffer(RenderLayer.getEntityCutoutNoCull(ESPINHO)), luz, OverlayTexture.DEFAULT_UV);
			m.pop();
		} else if (DesenhoDeProjetil.tem(el)) {
			desenho.desenhar(el, p, tickDelta, m, vc, luz);
		} else {
			comoItem.render(p, yaw, tickDelta, m, vc, luz);
			return;
		}
		super.render(p, yaw, tickDelta, m, vc, luz);
	}

	@Override
	public Identifier getTexture(ProjetilMagicoEntity p) {
		Elemento el = p.elemento();
		return DesenhoDeProjetil.tem(el) ? DesenhoDeProjetil.textura(el) : el == Elemento.NATUREZA ? ESPINHO : MANA;
	}
}
