package com.magia.client;

import com.magia.Magia;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.function.Supplier;

/**
 * Desenha um item de cabeça com o seu modelo 3D próprio (veja ModelosDeCabeca).
 */
public class CabecaRenderer implements ArmorRenderer {
	private final Identifier textura;
	/** O que brilha no escuro (null se nada brilha). */
	private final Identifier brilho;
	private final Supplier<TexturedModelData> molde;
	private BipedEntityModel<LivingEntity> modelo;

	public CabecaRenderer(String nome, Supplier<TexturedModelData> molde) {
		this.textura = Magia.id("textures/entity/c/" + nome + ".png");
		this.brilho = nome.startsWith("coroa_ignea") || nome.startsWith("coroa_da_tempestade") ? Magia.id("textures/entity/c/" + nome + "_b.png") : null;
		this.molde = molde;
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, ItemStack stack, LivingEntity entidade,
			EquipmentSlot slot, int luz, BipedEntityModel<LivingEntity> modeloDoCorpo) {
		if (modelo == null) modelo = new BipedEntityModel<>(molde.get().createModel());
		modeloDoCorpo.copyBipedStateTo(modelo);
		modelo.setVisible(false);
		modelo.head.visible = true;
		ArmorRenderer.renderPart(matrizes, consumidores, luz, stack, modelo, textura);
		if (brilho != null) modelo.render(matrizes, consumidores.getBuffer(RenderLayer.getEyes(brilho)), luz, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
	}
}
