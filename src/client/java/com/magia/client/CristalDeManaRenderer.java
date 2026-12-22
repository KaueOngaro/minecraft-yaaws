package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.mana.CristalDeManaBlockEntity;
import com.magia.mana.Torre;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** O cristal flutuando e girando em cima da mesa, com lascas em volta e o feixe de mana para o céu. */
public class CristalDeManaRenderer implements BlockEntityRenderer<CristalDeManaBlockEntity> {
	private static final Identifier TEXTURA = Magia.id("textures/entity/cristal_de_mana.png");
	private static final int BRILHO = 0xF000F0;

	private final ModelPart cristal, nucleo, lasca;

	public CristalDeManaRenderer(BlockEntityRendererFactory.Context contexto) {
		ModelData d = new ModelData();
		// mais largo no meio, fino nas pontas (centro na origem)
		d.getRoot().addChild("cristal", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-1.5f, -5.5f, -1.5f, 3, 1.5f, 3)
				.uv(0, 0).cuboid(-2.5f, -4, -2.5f, 5, 1.5f, 5)
				.uv(0, 0).cuboid(-3, -2.5f, -3, 6, 4, 6)
				.uv(0, 0).cuboid(-2.5f, 1.5f, -2.5f, 5, 2, 5)
				.uv(0, 0).cuboid(-1.5f, 3.5f, -1.5f, 3, 2, 3), ModelTransform.NONE);
		d.getRoot().addChild("nucleo", ModelPartBuilder.create().uv(0, 16).cuboid(-1, -3, -1, 2, 6, 2), ModelTransform.NONE);
		d.getRoot().addChild("lasca", ModelPartBuilder.create()
				.uv(0, 0).cuboid(-0.75f, -1, -0.75f, 1.5f, 2, 1.5f)
				.uv(0, 16).cuboid(-0.35f, -1.8f, -0.35f, 0.7f, 3.6f, 0.7f), ModelTransform.NONE);
		ModelPart raiz = TexturedModelData.of(d, 32, 32).createModel();
		cristal = raiz.getChild("cristal");
		nucleo = raiz.getChild("nucleo");
		lasca = raiz.getChild("lasca");
	}

	/** Cor do cristal e do feixe: azul-mana, ou a do elemento escolhido. */
	private static int cor(Elemento e) {
		return e == null ? 0xFF59D8FF : switch (e) {
			case FOGO -> 0xFFFF6A24;
			case AGUA -> 0xFF2E78FF;
			case AR -> 0xFFDDF2F2;
			case TERRA -> 0xFFB07A3A;
			case TROVAO -> 0xFFFFDC30;
			case GELO -> 0xFF9CEBFF;
			case NATUREZA -> 0xFF52C83A;
			case LUZ -> 0xFFFFF3B8;
			case NECROMANCIA -> 0xFF3FE0B8;   // verde-alma
			case VAZIO -> 0xFFA848FF;
			default -> 0xFF59D8FF;
		};
	}

	@Override
	public void render(CristalDeManaBlockEntity c, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int luz, int overlay) {
		if (c.getWorld() == null) return;
		long tempo = c.getWorld().getTime();
		boolean ativo = c.altura >= Torre.BLOCOS_POR_NIVEL;
		float t = (tempo % 72000) + tickDelta;
		float vel = ativo ? 1f : 0.25f;   // sem torre o cristal fica quase parado, sem feixe e sem lascas
		int cor = cor(c.afinidade());
		RenderLayer camada = RenderLayer.getEntityTranslucentEmissive(TEXTURA);

		m.push();
		m.translate(0.5, 1.1 + 0.05 * MathHelper.sin(t * 0.08f * vel), 0.5);
		m.push();
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 2.5f * vel % 360));
		nucleo.render(m, vc.getBuffer(camada), BRILHO, OverlayTexture.DEFAULT_UV);
		cristal.render(m, vc.getBuffer(camada), ativo ? BRILHO : luz, OverlayTexture.DEFAULT_UV, ativo ? cor : 0xFF8090A8);
		m.pop();
		if (ativo) {
			for (int i = 0; i < 3; i++) {
				m.push();
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * -4 % 360 + i * 120));
				m.translate(0.5, 0.12 * MathHelper.sin(t * 0.12f + i * 2), 0);
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(20));
				lasca.render(m, vc.getBuffer(camada), BRILHO, OverlayTexture.DEFAULT_UV, cor);
				m.pop();
			}
		}
		m.pop();

		if (ativo) {   // quanto mais alta a torre, mais grosso o feixe
			float f = c.altura / (float) Torre.ALTURA_MAXIMA;
			BeaconBlockEntityRenderer.renderBeam(m, vc, BeaconBlockEntityRenderer.BEAM_TEXTURE, tickDelta, 1f, tempo,
					1, BeaconBlockEntityRenderer.MAX_BEAM_HEIGHT, cor, 0.05f + 0.13f * f, 0.09f + 0.16f * f);
		}
	}

	@Override
	public boolean rendersOutsideBoundingBox(CristalDeManaBlockEntity c) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return 256;
	}

	@Override
	public boolean isInRenderDistance(CristalDeManaBlockEntity c, Vec3d camera) {   // o feixe aparece de longe, em qualquer altura
		return Vec3d.ofCenter(c.getPos()).multiply(1, 0, 1).isInRange(camera.multiply(1, 0, 1), getRenderDistance());
	}
}
