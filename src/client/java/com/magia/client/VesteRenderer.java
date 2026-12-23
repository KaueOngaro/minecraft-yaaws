package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.acessorio.VesteDeMagoItem;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Desenha a Túnica, a Calça ou as Botas de Mago com o modelo 3D do elemento da peça.
 * A saia é presa às pernas, assim ela acompanha o passo. Brasas, cristais e runas brilham no escuro.
 */
public class VesteRenderer implements ArmorRenderer {
	private record Veste(BipedEntityModel<LivingEntity> modelo, Identifier pano, Identifier brilho) {}

	private final Function<Elemento, TexturedModelData> molde;
	private final Map<Elemento, Veste> prontas = new EnumMap<>(Elemento.class);

	public VesteRenderer(Function<Elemento, TexturedModelData> molde) {
		this.molde = molde;
	}

	private Veste veste(Elemento e) {
		return prontas.computeIfAbsent(e, k -> new Veste(new BipedEntityModel<>(molde.apply(k).createModel()),
				Magia.id("textures/entity/veste/" + k.id + ".png"), Magia.id("textures/entity/veste/" + k.id + "_brilho.png")));
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, ItemStack stack, LivingEntity entidade,
			EquipmentSlot slot, int luz, BipedEntityModel<LivingEntity> modeloDoCorpo) {
		Veste v = veste(VesteDeMagoItem.elementoDe(stack));
		modeloDoCorpo.copyBipedStateTo(v.modelo);
		v.modelo.setVisible(true);
		v.modelo.render(matrizes, ItemRenderer.getArmorGlintConsumer(consumidores, RenderLayer.getArmorCutoutNoCull(v.pano), stack.hasGlint()),
				luz, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
		v.modelo.render(matrizes, consumidores.getBuffer(RenderLayer.getEyes(v.brilho)), luz, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
	}
}
