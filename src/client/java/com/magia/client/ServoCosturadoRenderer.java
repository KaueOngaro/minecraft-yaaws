package com.magia.client;

import com.magia.Magia;
import com.magia.servo.Material;
import com.magia.servo.Material.Encaixe;
import com.magia.servo.ServoCosturadoEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/**
 * Desenha o Servo Costurado: cada parte do corpo com a textura do seu material.
 * O modelo é desenhado uma vez por encaixe, mostrando só as peças daquele encaixe.
 * Dormente, ele fica deitado de costas em cima da mesa.
 */
public class ServoCosturadoRenderer extends MobEntityRenderer<ServoCosturadoEntity, BipedEntityModel<ServoCosturadoEntity>> {
	public static final EntityModelLayer CAMADA = new EntityModelLayer(Magia.id("servo_costurado"), "main");
	private static final Identifier VAZIO = Magia.id("textures/entity/servo/vazio.png");

	public static TexturedModelData molde() {
		return TexturedModelData.of(BipedEntityModel.getModelData(Dilation.NONE, 0f), 64, 32);
	}

	public ServoCosturadoRenderer(EntityRendererFactory.Context contexto) {
		super(contexto, new BipedEntityModel<>(contexto.getPart(CAMADA)), 0.5f);
		addFeature(new Partes(this, new PecasDoTupilak(contexto::getPart)));
		addFeature(new net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer<>(this, contexto.getHeldItemRenderer()));
		addFeature(new Bau(this));
	}

	/** Chapéu do Necromante na cabeça: mostra vida e tarefa em cima dos seus Tupilaks. */
	@Override
	protected boolean hasLabel(ServoCosturadoEntity servo) {
		var jogador = net.minecraft.client.MinecraftClient.getInstance().player;
		if (servo.isDormente() || jogador == null || !jogador.getUuid().equals(servo.getOwnerUuid())) return super.hasLabel(servo);
		return com.magia.acessorio.ItemDeCabecaItem.usando(jogador, com.magia.Elemento.NECROMANCIA)
				&& servo.squaredDistanceTo(jogador) < 24 * 24;
	}

	@Override
	protected void renderLabelIfPresent(ServoCosturadoEntity servo, net.minecraft.text.Text texto, MatrixStack matrizes,
			VertexConsumerProvider consumidores, int luz, float tickDelta) {
		var jogador = net.minecraft.client.MinecraftClient.getInstance().player;
		if (jogador != null && jogador.getUuid().equals(servo.getOwnerUuid())) {
			String tarefa = servo.isSitting() ? "ficar" : servo.ordem().id;
			if (servo.ordem() == ServoCosturadoEntity.Ordem.POSTO && servo.getMainHandStack().isIn(net.minecraft.registry.tag.ItemTags.HOES)) tarefa = "fazenda";
			texto = net.minecraft.text.Text.literal("❤ " + Math.round(servo.getHealth()) + "/" + Math.round(servo.getMaxHealth()) + "  ")
					.formatted(net.minecraft.util.Formatting.RED)
					.append(net.minecraft.text.Text.translatable("tupilak.magia.tarefa." + tarefa).formatted(net.minecraft.util.Formatting.GRAY));
			if (servo.encanto() != null) {
				texto = texto.copy().append(net.minecraft.text.Text.literal("  ✦").formatted(net.minecraft.util.Formatting.LIGHT_PURPLE));
			}
		}
		super.renderLabelIfPresent(servo, texto, matrizes, consumidores, luz, tickDelta);
	}

	/** O baú amarrado nas costas. */
	private static class Bau extends FeatureRenderer<ServoCosturadoEntity, BipedEntityModel<ServoCosturadoEntity>> {
		private static final net.minecraft.item.ItemStack BAU = new net.minecraft.item.ItemStack(net.minecraft.item.Items.CHEST);

		Bau(FeatureRendererContext<ServoCosturadoEntity, BipedEntityModel<ServoCosturadoEntity>> contexto) {
			super(contexto);
		}

		@Override
		public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, int luz, ServoCosturadoEntity servo,
				float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
			if (!servo.temBau()) return;
			matrizes.push();
			getContextModel().body.rotate(matrizes);
			matrizes.translate(0, 0.42, 0.36);
			matrizes.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
			matrizes.scale(0.5f, -0.5f, -0.5f);
			net.minecraft.client.MinecraftClient.getInstance().getItemRenderer().renderItem(BAU,
					net.minecraft.client.render.model.json.ModelTransformationMode.NONE, luz, OverlayTexture.DEFAULT_UV,
					matrizes, consumidores, servo.getWorld(), 0);
			matrizes.pop();
		}
	}

	@Override
	public Identifier getTexture(ServoCosturadoEntity servo) {
		return VAZIO;   // o corpo de verdade é desenhado pelas Partes
	}

	public static Identifier textura(Material m) {
		return Magia.id("textures/entity/servo/" + m.id + ".png");
	}

	@Override
	protected void setupTransforms(ServoCosturadoEntity servo, MatrixStack matrizes, float animacao, float giroDoCorpo, float tickDelta, float escala) {
		super.setupTransforms(servo, matrizes, animacao, giroDoCorpo, tickDelta, escala);
		if (servo.isDormente()) {
			// deitado de costas, centralizado em cima da mesa
			matrizes.translate(0, 0.2, -0.95);
			matrizes.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
		}
	}

	/** O que brilha no escuro (o resto da imagem é transparente). */
	private static Identifier brilho(Material m) {
		return Magia.id("textures/entity/servo/" + m.id + "_brilho.png");
	}

	/** Esconde as costas atrás do baú, gira a roda de varas do Blaze e faz flutuar os cristais do Ender. */
	private static void animarTronco(ModelPart tronco, ServoCosturadoEntity servo, float tempo) {
		if (servo.isDormente()) tempo = 0;
		if (tronco.hasChild("costas")) tronco.getChild("costas").visible = !servo.temBau();
		if (tronco.hasChild("roda")) {
			tronco.getChild("roda").visible = !servo.temBau();
			tronco.getChild("roda").roll = tempo * 0.06f;
		}
		if (tronco.hasChild("flutua")) tronco.getChild("flutua").pivotY = (float) Math.sin(tempo * 0.09) * 0.8f;
	}

	private static class Partes extends FeatureRenderer<ServoCosturadoEntity, BipedEntityModel<ServoCosturadoEntity>> {
		private final PecasDoTupilak pecas;

		Partes(FeatureRendererContext<ServoCosturadoEntity, BipedEntityModel<ServoCosturadoEntity>> contexto, PecasDoTupilak pecas) {
			super(contexto);
			this.pecas = pecas;
		}

		@Override
		public void render(MatrixStack matrizes, VertexConsumerProvider consumidores, int luz, ServoCosturadoEntity servo,
				float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
			BipedEntityModel<ServoCosturadoEntity> m = getContextModel();
			int overlay = LivingEntityRenderer.getOverlay(servo, 0);
			for (Encaixe e : Encaixe.values()) {
				// a pose (andar, balançar os braços) vem do modelo base; o desenho vem do modelo do material
				ModelPart[] base = switch (e) {
					case CABECA -> new ModelPart[]{m.head};
					case TRONCO -> new ModelPart[]{m.body};
					case BRACOS -> new ModelPart[]{m.rightArm, m.leftArm};
					case PERNAS -> new ModelPart[]{m.rightLeg, m.leftLeg};
				};
				Material mat = servo.parte(e);
				ModelPart[] desenho = pecas.pecas(mat, e);
				if (e == Encaixe.TRONCO) animarTronco(desenho[0], servo, animationProgress);
				var consumidor = consumidores.getBuffer(RenderLayer.getEntityCutoutNoCull(textura(mat)));
				for (int i = 0; i < desenho.length; i++) {
					desenho[i].copyTransform(base[i]);
					desenho[i].render(matrizes, consumidor, luz, overlay == 0 ? OverlayTexture.DEFAULT_UV : overlay);
				}
				// olhos, brasas e cristais só se acendem quando a Maldição dá vida ao corpo
				if (servo.isDormente() || servo.isInvisible()) continue;
				var aceso = consumidores.getBuffer(RenderLayer.getEyes(brilho(mat)));
				for (ModelPart p : desenho) p.render(matrizes, aceso, luz, OverlayTexture.DEFAULT_UV);
			}
		}
	}
}
