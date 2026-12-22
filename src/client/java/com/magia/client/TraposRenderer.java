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
 * Roupa rasgada dos esqueletos servos: capuz com o rosto à mostra, trapos no corpo,
 * mangas curtas (do tamanho do braço fino do esqueleto) e uma capa esfiapada nas costas.
 */
public class TraposRenderer implements ArmorRenderer {
	private static final Identifier TEXTURA = Magia.id("textures/entity/trapos.png");
	private BipedEntityModel<LivingEntity> modelo;

	private static BipedEntityModel<LivingEntity> criarModelo() {
		ModelData dados = new ModelData();
		ModelPartData raiz = dados.getRoot();
		raiz.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4, -8, -4, 8, 8, 8, new Dilation(0.6f)), ModelTransform.NONE);
		raiz.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
		ModelPartData corpo = raiz.addChild("body", ModelPartBuilder.create().uv(16, 16).cuboid(-4, 0, -2, 8, 12, 4, new Dilation(0.3f)),
				ModelTransform.NONE);
		corpo.addChild("capa", ModelPartBuilder.create().uv(0, 32).cuboid(-4, 0, 0, 8, 14, 1, new Dilation(0.1f)),
				ModelTransform.of(0, 0.2f, 2.4f, 0.12f, 0, 0));
		raiz.addChild("right_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-1.5f, -2.2f, -1.5f, 3, 6, 3, new Dilation(0.25f)),
				ModelTransform.pivot(-5, 2, 0));
		raiz.addChild("left_arm", ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.5f, -2.2f, -1.5f, 3, 6, 3, new Dilation(0.25f)),
				ModelTransform.pivot(5, 2, 0));
		raiz.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9f, 12, 0));
		raiz.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9f, 12, 0));
		return new BipedEntityModel<>(TexturedModelData.of(dados, 64, 64).createModel());
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, ItemStack stack, LivingEntity entidade,
			EquipmentSlot slot, int luz, BipedEntityModel<LivingEntity> modeloDoCorpo) {
		if (modelo == null) modelo = criarModelo();
		modeloDoCorpo.copyBipedStateTo(modelo);
		modelo.setVisible(false);
		if (slot == EquipmentSlot.HEAD) {
			modelo.head.visible = true;
		} else {
			modelo.body.visible = true;
			modelo.rightArm.visible = true;
			modelo.leftArm.visible = true;
		}
		ArmorRenderer.renderPart(matrizes, consumidores, luz, stack, modelo, TEXTURA);
	}
}
