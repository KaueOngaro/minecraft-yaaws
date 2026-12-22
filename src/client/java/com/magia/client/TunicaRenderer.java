package com.magia.client;

import com.magia.Magia;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/**
 * Modelo próprio da Túnica de Mago: corpo, saia caindo até os joelhos, mangas largas na ponta,
 * gola alta e capuz caído nas costas. O pano é pintado na cor do elemento; os bordados ficam dourados.
 */
public class TunicaRenderer implements ArmorRenderer {
	private static final Identifier PANO = Magia.id("textures/entity/tunica.png");
	private static final Identifier BORDADO = Magia.id("textures/entity/tunica_o.png");
	private static final Identifier PANO_NECRO = Magia.id("textures/entity/tunica_necro.png");
	private static final Identifier BORDADO_NECRO = Magia.id("textures/entity/tunica_necro_o.png");
	private BipedEntityModel<LivingEntity> modelo, modeloNecro;

	/** A de Necromancia é um hábito sombrio: murça com ossinhos, caveira no peito, cinto de couro e barra rasgada. */
	private static BipedEntityModel<LivingEntity> criarModeloNecro() {
		ModelData dados = dadosBase();
		ModelPartData corpo = dados.getRoot().getChild("body");
		corpo.addChild("capuz", ModelPartBuilder.create(), ModelTransform.NONE);   // sem o capuz caído nas costas
		corpo.addChild("murca", ModelPartBuilder.create().uv(0, 52).cuboid(-4, -0.2f, -2, 8, 4, 4, new Dilation(0.6f)), ModelTransform.NONE);
		corpo.addChild("caveira", ModelPartBuilder.create().uv(0, 60).cuboid(-1, 1.2f, -3.3f, 2, 2, 1), ModelTransform.NONE);
		corpo.addChild("cordao1", ModelPartBuilder.create().uv(52, 52).cuboid(-1.5f, 10.5f, -2.9f, 1, 6, 1), ModelTransform.of(0, 0, 0, 0, 0, 0.08f));
		corpo.addChild("cordao2", ModelPartBuilder.create().uv(56, 52).cuboid(0.3f, 10.5f, -2.9f, 1, 5, 1), ModelTransform.of(0, 0, 0, 0, 0, -0.1f));
		dados.getRoot().getChild("right_arm").addChild("murca",
				ModelPartBuilder.create().uv(32, 52).cuboid(-3, -2.1f, -2, 4, 3, 4, new Dilation(0.55f)), ModelTransform.NONE);
		dados.getRoot().getChild("left_arm").addChild("murca",
				ModelPartBuilder.create().uv(32, 52).mirrored().cuboid(-1, -2.1f, -2, 4, 3, 4, new Dilation(0.55f)), ModelTransform.NONE);
		return new BipedEntityModel<>(TexturedModelData.of(dados, 64, 64).createModel());
	}

	private static BipedEntityModel<LivingEntity> criarModelo() {
		return new BipedEntityModel<>(TexturedModelData.of(dadosBase(), 64, 64).createModel());
	}

	/** Corpo e braços quase colados ao boneco (pouca "inflação"), para não ficar quadradão. */
	private static ModelData dadosBase() {
		ModelData dados = BipedEntityModel.getModelData(new Dilation(0.3f), 0f);
		ModelPartData corpo = dados.getRoot().getChild("body");
		// a saia é dividida em duas metades presas às pernas (substituem as pernas do modelo),
		// assim ela acompanha o passo e as pernas não atravessam o pano
		dados.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(0, 32).cuboid(-2.1f, -0.5f, -2, 4, 7, 4, new Dilation(0.7f)),
				ModelTransform.pivot(-1.9f, 12, 0));
		dados.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(0, 32).mirrored().cuboid(-1.9f, -0.5f, -2, 4, 7, 4, new Dilation(0.7f)),
				ModelTransform.pivot(1.9f, 12, 0));
		corpo.addChild("gola", ModelPartBuilder.create().uv(24, 44).cuboid(-4, -0.8f, -2, 8, 2, 4, new Dilation(0.45f)),
				ModelTransform.NONE);
		corpo.addChild("capuz", ModelPartBuilder.create().uv(0, 44).cuboid(-3.5f, 0, 0, 7, 5, 2),
				ModelTransform.of(0, -0.3f, 2.3f, 0.14f, 0, 0));
		dados.getRoot().getChild("right_arm").addChild("punho",
				ModelPartBuilder.create().uv(28, 32).cuboid(-3.2f, 7.5f, -2.2f, 4, 3, 4, new Dilation(0.45f)), ModelTransform.NONE);
		dados.getRoot().getChild("left_arm").addChild("punho",
				ModelPartBuilder.create().uv(28, 32).mirrored().cuboid(-0.8f, 7.5f, -2.2f, 4, 3, 4, new Dilation(0.45f)), ModelTransform.NONE);
		return dados;
	}

	@Override
	public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, ItemStack stack, LivingEntity entidade,
			EquipmentSlot slot, int luz, BipedEntityModel<LivingEntity> modeloDoCorpo) {
		boolean necro = com.magia.acessorio.VesteDeMagoItem.elementoDe(stack) == com.magia.Elemento.NECROMANCIA;
		if (modelo == null) {
			modelo = criarModelo();
			modeloNecro = criarModeloNecro();
		}
		BipedEntityModel<LivingEntity> modelo = necro ? modeloNecro : this.modelo;
		modeloDoCorpo.copyBipedStateTo(modelo);
		modelo.setVisible(false);
		modelo.body.visible = true;
		modelo.rightArm.visible = true;
		modelo.leftArm.visible = true;
		modelo.rightLeg.visible = true;
		modelo.leftLeg.visible = true;
		int cor = necro ? 0xFFFFFFFF : 0xFF000000 | DyedColorComponent.getColor(stack, 0xFFFFFF);
		modelo.render(matrizes, ItemRenderer.getArmorGlintConsumer(consumidores, RenderLayer.getArmorCutoutNoCull(necro ? PANO_NECRO : PANO), stack.hasGlint()),
				luz, OverlayTexture.DEFAULT_UV, cor);
		modelo.render(matrizes, consumidores.getBuffer(RenderLayer.getArmorCutoutNoCull(necro ? BORDADO_NECRO : BORDADO)), luz, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
	}
}
