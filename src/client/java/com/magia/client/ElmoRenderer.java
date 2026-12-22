package com.magia.client;

import com.magia.Magia;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/**
 * Modelo 3D do Elmo do Necromante: elmo de aço escuro com coroa de pontas, sobrancelha,
 * bochechas, nuca e aletas saltadas, e a frente aberta para o rosto aparecer.
 */
public class ElmoRenderer implements ArmorRenderer {
	private static final Identifier TEXTURA = Magia.id("textures/entity/elmo_necro.png");
	private BipedEntityModel<LivingEntity> modelo;

	/**
	 * Peças do elmo (coordenadas da cabeça: frente = -z, cima = -y). A casca fica 1 pixel afastada
	 * da cabeça e tem a frente vazada, então o rosto aparece por baixo; as outras peças saltam para fora.
	 */
	private static BipedEntityModel<LivingEntity> criarModelo() {
		ModelData dados = BipedEntityModel.getModelData(new Dilation(1.0f), 0f);
		ModelPartData cabeca = dados.getRoot().getChild("head");

		// Coroa: um aro em volta do topo, saltado para fora da casca
		cabeca.addChild("aro_frente", ModelPartBuilder.create().uv(0, 16).cuboid(-5.5f, -9.5f, -5.6f, 11, 2, 1), ModelTransform.NONE);
		cabeca.addChild("aro_tras", ModelPartBuilder.create().uv(0, 19).cuboid(-5.5f, -9.5f, 4.6f, 11, 2, 1), ModelTransform.NONE);
		cabeca.addChild("aro_dir", ModelPartBuilder.create().uv(24, 16).cuboid(-5.6f, -9.5f, -4.6f, 1, 2, 9), ModelTransform.NONE);
		cabeca.addChild("aro_esq", ModelPartBuilder.create().uv(44, 16).cuboid(4.6f, -9.5f, -4.6f, 1, 2, 9), ModelTransform.NONE);

		// Pontas da coroa: base larga + ponta fina, inclinadas para fora
		float[][] pontas = {   // x, z, giro (0 = virada para frente/trás, 1 = para o lado)
				{-3.2f, -5.1f, 0}, {3.2f, -5.1f, 0}, {-5.1f, -5.1f, 0}, {5.1f, -5.1f, 0},
				{-5.1f, 0, 1}, {5.1f, 0, 1}, {-5.1f, 5.1f, 0}, {5.1f, 5.1f, 0}, {0, 5.1f, 0}};
		for (int i = 0; i < pontas.length; i++) {
			float x = pontas[i][0], z = pontas[i][1];
			cabeca.addChild("ponta_" + i, ModelPartBuilder.create()
							.uv(0, 22).cuboid(-1, -2, -0.5f, 2, 2, 1)
							.uv(6, 22).cuboid(-0.5f, -4, -0.5f, 1, 2, 1),
					ModelTransform.of(x, -9.4f, z, -Math.signum(z) * 0.25f, pontas[i][2] * (float) Math.PI / 2, Math.signum(x) * 0.18f));
		}
		// Ponta grande da frente, com uma gema de fogo das almas
		cabeca.addChild("ponta_mestra", ModelPartBuilder.create()
						.uv(0, 25).cuboid(-1, -3, -0.5f, 2, 3, 1)
						.uv(6, 25).cuboid(-0.5f, -6, -0.5f, 1, 3, 1)
						.uv(12, 22).cuboid(-0.5f, -2.3f, -1.1f, 1, 1, 1),
				ModelTransform.of(0, -9.4f, -5.1f, 0.15f, 0, 0));

		// Viseira: sobrancelha saltada, placas das bochechas e protetor de nuca
		cabeca.addChild("sobrancelha", ModelPartBuilder.create().uv(0, 30).cuboid(-5, -5.6f, -6.3f, 10, 1, 2), ModelTransform.NONE);
		cabeca.addChild("bochecha_dir", ModelPartBuilder.create().uv(24, 28).cuboid(-5.3f, -4.5f, -6.1f, 2, 4, 1), ModelTransform.NONE);
		cabeca.addChild("bochecha_esq", ModelPartBuilder.create().uv(24, 28).mirrored().cuboid(3.3f, -4.5f, -6.1f, 2, 4, 1), ModelTransform.NONE);
		cabeca.addChild("nuca", ModelPartBuilder.create().uv(0, 34).cuboid(-5, 0, 0, 10, 3, 1),
				ModelTransform.of(0, -1.2f, 4.9f, 0.35f, 0, 0));
		// Aletas de osso nas laterais
		cabeca.addChild("aleta_dir", ModelPartBuilder.create().uv(24, 34).cuboid(-1, -3, -1.5f, 1, 3, 3),
				ModelTransform.of(-5.2f, -5.5f, 0.5f, 0, 0, -0.35f));
		cabeca.addChild("aleta_esq", ModelPartBuilder.create().uv(24, 34).mirrored().cuboid(0, -3, -1.5f, 1, 3, 3),
				ModelTransform.of(5.2f, -5.5f, 0.5f, 0, 0, 0.35f));
		return new BipedEntityModel<>(TexturedModelData.of(dados, 64, 64).createModel());
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, ItemStack stack, LivingEntity entidade,
			EquipmentSlot slot, int luz, BipedEntityModel<LivingEntity> modeloDoCorpo) {
		if (modelo == null) modelo = criarModelo();
		modeloDoCorpo.copyBipedStateTo(modelo);
		modelo.setVisible(false);
		modelo.head.visible = true;
		ArmorRenderer.renderPart(matrizes, consumidores, luz, stack, modelo, TEXTURA);
	}
}
