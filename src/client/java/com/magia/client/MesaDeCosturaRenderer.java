package com.magia.client;

import com.magia.servo.Material;
import com.magia.servo.Material.Encaixe;
import com.magia.servo.MesaDeCosturaBlock;
import com.magia.servo.MesaDeCosturaBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * Desenha em cima da Mesa de Costura as partes já construídas, deitadas como o corpo vai ficar,
 * a parte em construção aparecendo aos poucos, e o que tem dentro de cada pote.
 */
public class MesaDeCosturaRenderer implements BlockEntityRenderer<MesaDeCosturaBlockEntity> {
	private final ModelPart cabeca, chapeu, corpo, bracoD, bracoE, pernaD, pernaE;

	public MesaDeCosturaRenderer(BlockEntityRendererFactory.Context contexto) {
		ModelPart raiz = contexto.getLayerModelPart(ServoCosturadoRenderer.CAMADA);
		cabeca = raiz.getChild("head");
		chapeu = raiz.getChild("hat");
		corpo = raiz.getChild("body");
		bracoD = raiz.getChild("right_arm");
		bracoE = raiz.getChild("left_arm");
		pernaD = raiz.getChild("right_leg");
		pernaE = raiz.getChild("left_leg");
	}

	@Override
	public void render(MesaDeCosturaBlockEntity mesa, float tickDelta, MatrixStack matrizes, VertexConsumerProvider consumidores, int luz, int overlay) {
		if (!mesa.getCachedState().contains(MesaDeCosturaBlock.FACING)) return;
		corpo(mesa, tickDelta, matrizes, consumidores, luz);
		potes(mesa, matrizes, consumidores, luz);
	}

	private void corpo(MesaDeCosturaBlockEntity mesa, float tickDelta, MatrixStack matrizes, VertexConsumerProvider consumidores, int luz) {
		Vec3d meio = mesa.meio().subtract(Vec3d.of(mesa.getPos()));
		matrizes.push();
		matrizes.translate(meio.x, meio.y, meio.z);
		// mesmo jeito que o servo dormente é desenhado deitado
		matrizes.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - mesa.giro()));
		matrizes.translate(0, 0.2, -0.95);
		matrizes.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
		matrizes.scale(-1, -1, 1);
		matrizes.translate(0, -1.501, 0);
		long tempo = mesa.getWorld() == null ? 0 : mesa.getWorld().getTime();
		for (Encaixe e : Encaixe.values()) {
			Material m = mesa.pronta(e);
			int cor = 0xFFFFFFFF;
			boolean construindo = mesa.atual() == e.ordinal();
			if (m == null && construindo) {
				m = mesa.materialAtual();
				// aparecendo: pisca e vai ficando sólida
				float pulso = (float) (Math.sin((tempo + tickDelta) * 0.35) + 1) / 2;
				int alfa = 70 + Math.round(120 * pulso);
				cor = (alfa << 24) | 0xFFFFFF;
			}
			if (m == null) continue;
			RenderLayer camada = construindo && mesa.pronta(e) == null
					? RenderLayer.getEntityTranslucent(ServoCosturadoRenderer.textura(m))
					: RenderLayer.getEntityCutoutNoCull(ServoCosturadoRenderer.textura(m));
			var vc = consumidores.getBuffer(camada);
			ModelPart[] pecas = switch (e) {
				case CABECA -> new ModelPart[]{cabeca, chapeu};
				case TRONCO -> new ModelPart[]{corpo};
				case BRACOS -> new ModelPart[]{bracoD, bracoE};
				case PERNAS -> new ModelPart[]{pernaD, pernaE};
			};
			for (ModelPart p : pecas) p.render(matrizes, vc, luz, OverlayTexture.DEFAULT_UV, cor);
		}
		matrizes.pop();
	}

	/** O que tem dentro dos potes, no pé da mesa (mais itens = pote mais cheio). */
	private void potes(MesaDeCosturaBlockEntity mesa, MatrixStack matrizes, VertexConsumerProvider consumidores, int luz) {
		Direction frente = mesa.getCachedState().get(MesaDeCosturaBlock.FACING);
		Direction paraOPe = frente.getOpposite();
		float giroDoModelo = switch (frente) {
			case EAST -> 90;
			case SOUTH -> 180;
			case WEST -> 270;
			default -> 0;
		};
		// centro de cada pote no modelo do pé (virado para o norte), em pixels
		float[][] centros = {{2, 4.5f}, {2, 10.5f}, {14, 7.5f}};
		int[] slots = {MesaDeCosturaBlockEntity.POTE_CARNE, MesaDeCosturaBlockEntity.POTE_OSSO, MesaDeCosturaBlockEntity.POTE_LINHA};
		var itens = MinecraftClient.getInstance().getItemRenderer();
		for (int i = 0; i < 3; i++) {
			ItemStack s = mesa.inventario.getStack(slots[i]);
			if (s.isEmpty()) continue;
			int camadas = Math.min(3, 1 + s.getCount() / 22);
			for (int k = 0; k < camadas; k++) {
				matrizes.push();
				matrizes.translate(paraOPe.getOffsetX(), 0, paraOPe.getOffsetZ());
				matrizes.translate(0.5, 0, 0.5);
				matrizes.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(giroDoModelo));
				matrizes.translate(-0.5, 0, -0.5);
				matrizes.translate(centros[i][0] / 16f, (11.2f + k * 1.3f) / 16f, centros[i][1] / 16f);
				matrizes.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(k * 50 + i * 30));
				matrizes.scale(0.2f, 0.2f, 0.2f);
				itens.renderItem(s, ModelTransformationMode.FIXED, luz, OverlayTexture.DEFAULT_UV, matrizes, consumidores, mesa.getWorld(), 0);
				matrizes.pop();
			}
		}
	}

	@Override
	public boolean rendersOutsideBoundingBox(MesaDeCosturaBlockEntity mesa) {
		return true;
	}
}
