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
 * Modelo 3D do Elmo do Necromante: o elmo de ferro escuro mais uma coroa de pontas
 * saindo de verdade do topo da cabeça (a da frente é a mais alta).
 */
public class ElmoRenderer implements ArmorRenderer {
	private static final Identifier TEXTURA = Magia.id("textures/entity/elmo_necro.png");
	private BipedEntityModel<LivingEntity> modelo;

	private static BipedEntityModel<LivingEntity> criarModelo() {
		ModelData dados = BipedEntityModel.getModelData(new Dilation(1.0f), 0f);
		ModelPartData cabeca = dados.getRoot().getChild("head");
		// {x, z, altura}: cantos baixos, laterais médias, frente alta
		float[][] pontas = {
				{0, -4.4f, 5}, {-4.4f, -4.4f, 3}, {4.4f, -4.4f, 3},
				{-4.4f, 0, 4}, {4.4f, 0, 4}, {0, 4.4f, 4},
				{-4.4f, 4.4f, 3}, {4.4f, 4.4f, 3},
				{-2.3f, -4.4f, 3}, {2.3f, -4.4f, 3}};
		for (int i = 0; i < pontas.length; i++) {
			float x = pontas[i][0], z = pontas[i][1];
			int h = (int) pontas[i][2];
			int u = 32 + (h - 3) * 4;   // altura 3 → u 32; 4 → 36; 5 → 40
			float inclinacao = 0.22f;
			cabeca.addChild("ponta_" + i,
					ModelPartBuilder.create().uv(u, 0).cuboid(-0.5f, -h, -0.5f, 1, h, 1),
					ModelTransform.of(x, -8.6f, z, -Math.signum(z) * inclinacao, 0, Math.signum(x) * inclinacao));
		}
		return new BipedEntityModel<>(TexturedModelData.of(dados, 64, 32).createModel());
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
