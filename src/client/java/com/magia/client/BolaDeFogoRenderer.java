package com.magia.client;

import com.magia.Elemento;
import com.magia.entity.BolaDeFogoEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** A bola de fogo: núcleo claro, casca translúcida e chamas para trás. */
public class BolaDeFogoRenderer extends EntityRenderer<BolaDeFogoEntity> {
	private final DesenhoDeProjetil desenho = new DesenhoDeProjetil();

	public BolaDeFogoRenderer(EntityRendererFactory.Context contexto) {
		super(contexto);
	}

	@Override
	public void render(BolaDeFogoEntity p, float yaw, float tickDelta, MatrixStack m, VertexConsumerProvider vc, int luz) {
		if (DesenhoDeProjetil.pertoDemais(p, dispatcher)) return;
		desenho.desenhar(Elemento.FOGO, p, tickDelta, m, vc, luz);
		super.render(p, yaw, tickDelta, m, vc, luz);
	}

	@Override
	public Identifier getTexture(BolaDeFogoEntity p) {
		return DesenhoDeProjetil.textura(Elemento.FOGO);
	}
}
