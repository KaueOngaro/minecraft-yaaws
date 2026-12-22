package com.magia.client;

import com.magia.Elemento;
import com.magia.feitico.RaioPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Desenha as magias do tipo Raio (Beam) com o efeito de cada escola, da ponta da varinha até onde acerta.
 * O servidor só diz o comprimento; a direção vem da mira na hora de desenhar, para o raio não atrasar.
 */
final class RaiosNaTela {
	/** Sem notícia do servidor por este tempo (ticks), o raio some. */
	private static final int VIDA = 5;
	private static final float GROSSURA = 0.042f;

	private static final class Raio {
		RaioPayload dados;
		float comprimento;
		long visto, inicio;
	}

	private static final Map<Integer, Raio> RAIOS = new HashMap<>();
	private static FeixeDeMana feixe;

	private RaiosNaTela() {
	}

	static void registrar() {
		ClientPlayNetworking.registerGlobalReceiver(RaioPayload.ID, (mensagem, contexto) -> {
			ClientWorld mundo = contexto.client().world;
			if (mundo == null) return;
			long agora = mundo.getTime();
			Raio r = RAIOS.get(mensagem.conjurador());
			if (r == null || r.dados.elemento() != mensagem.elemento() || Math.abs(agora - r.visto) > VIDA) {
				r = new Raio();
				r.inicio = agora;
				r.comprimento = mensagem.comprimento();
				RAIOS.put(mensagem.conjurador(), r);
			}
			r.dados = mensagem;
			r.visto = agora;
		});
		WorldRenderEvents.AFTER_ENTITIES.register(RaiosNaTela::desenhar);
	}

	static boolean soltando(PlayerEntity jogador) {
		return RAIOS.containsKey(jogador.getId());
	}

	private static void desenhar(WorldRenderContext ctx) {
		if (RAIOS.isEmpty() || ctx.consumers() == null) return;
		if (feixe == null) feixe = new FeixeDeMana();
		ClientWorld mundo = ctx.world();
		float delta = ctx.tickCounter().getTickDelta(false);
		for (Iterator<Raio> it = RAIOS.values().iterator(); it.hasNext(); ) {
			Raio r = it.next();
			if (Math.abs(mundo.getTime() - r.visto) > VIDA || !(mundo.getEntityById(r.dados.conjurador()) instanceof PlayerEntity jogador)
					|| r.dados.elemento() < 0 || r.dados.elemento() >= Elemento.MATRIZ.length) {
				it.remove();
				continue;
			}
			Elemento e = Elemento.MATRIZ[r.dados.elemento()];
			r.comprimento += (r.dados.comprimento() - r.comprimento) * 0.35f;
			// nos primeiros instantes o raio cresce da varinha até o alvo
			float cresce = MathHelper.clamp((mundo.getTime() - r.inicio + delta) / 3f, 0.05f, 1f);
			Vec3d fim = jogador.getCameraPosVec(delta).add(jogador.getRotationVec(delta).multiply(r.comprimento));
			Vec3d ponta = pontaDaVarinha(jogador, delta);
			ligar(ctx, e, ponta, ponta.lerp(fim, cresce), GROSSURA, jogador.getId());

			Entity a = mundo.getEntityById(r.dados.primeiro()), b = mundo.getEntityById(r.dados.segundo());
			if (a != null && b != null) {
				ligar(ctx, e, a.getLerpedPos(delta).add(0, a.getHeight() / 2, 0), b.getLerpedPos(delta).add(0, b.getHeight() / 2, 0), GROSSURA * 0.7f, b.getId());
			}
		}
	}

	/** De onde o raio sai: em primeira pessoa, perto da varinha na tela; visto de fora, da gema (ou da mão, se o corpo não aparece). */
	private static Vec3d pontaDaVarinha(PlayerEntity j, float delta) {
		MinecraftClient cliente = MinecraftClient.getInstance();
		float lado = PontaDaVarinha.naDireita(j) ? 1 : -1;
		Vec3d olhar = j.getRotationVec(delta);
		float yaw = j.getYaw(delta) * MathHelper.RADIANS_PER_DEGREE;
		Vec3d paraDireita = new Vec3d(-MathHelper.cos(yaw), 0, -MathHelper.sin(yaw));
		if (j == cliente.player && cliente.options.getPerspective().isFirstPerson()) {
			Vec3d cima = paraDireita.crossProduct(olhar);
			return j.getCameraPosVec(delta).add(olhar.multiply(0.9)).add(paraDireita.multiply(0.9 * lado)).add(cima.multiply(-0.03));
		}
		Vec3d gema = PontaDaVarinha.de(j);
		if (gema != null) return gema;
		return j.getCameraPosVec(delta).add(0, -0.68, 0).add(paraDireita.multiply(0.33 * lado)).add(olhar.multiply(0.75));
	}

	private static void ligar(WorldRenderContext ctx, Elemento e, Vec3d de, Vec3d ate, float r, long semente) {
		Vec3d d = ate.subtract(de);
		float comprimento = (float) d.length();
		if (comprimento < 0.05f) return;
		Vec3d camera = ctx.camera().getPos();
		MatrixStack m = ctx.matrixStack();
		m.push();
		m.translate(de.x - camera.x, de.y - camera.y, de.z - camera.z);
		Vec3d n = d.multiply(1 / comprimento);
		m.multiply(new Quaternionf().rotationTo(0, 1, 0, (float) n.x, (float) n.y, (float) n.z));
		float t = ctx.world().getTime() % 72000 + ctx.tickCounter().getTickDelta(false);
		feixe.magia(e, t, r, semente, comprimento, m, ctx.consumers());
		m.pop();
	}
}
