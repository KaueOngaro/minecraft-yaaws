package com.magia.mana;

import com.magia.Magia;
import com.magia.item.VarinhaItem;
import com.magia.varinha.Atributos;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Tudo sobre a mana do jogador: quanto ele tem, como regenera e como gasta.
 * A mana fica guardada no próprio jogador e é salva junto com o mundo.
 */
@SuppressWarnings("UnstableApiUsage")
public class Mana {
	/** Mana máxima sem torre nem varinha (a torre de mago e madeiras como Abeto aumentam isso). */
	public static final float MAXIMO_BASE = 50f;
	/** 0,25 por tick = 5 por segundo (20 ticks = 1 segundo). */
	public static final float REGENERACAO_POR_TICK = 0.25f;

	/** O "espaço" no jogador onde a mana é guardada (e salva no mundo). */
	public static final AttachmentType<Float> MANA = AttachmentRegistry.<Float>builder()
			.persistent(Codec.FLOAT)
			.initializer(() -> MAXIMO_BASE)
			.buildAndRegister(Magia.id("mana"));

	public static float obter(PlayerEntity jogador) {
		return jogador.getAttachedOrCreate(MANA);
	}

	/** Mana máxima agora, contando a torre de mago e a varinha que está na mão. */
	public static float maximo(PlayerEntity jogador) {
		return MAXIMO_BASE + Torre.bonus(jogador) + VarinhaItem.naMao(jogador).map(d -> d.atributos().manaMaxima).orElse(0f);
	}

	/** Quanto regenera por tick agora, contando a torre por perto, a varinha e se está na chuva/água. */
	private static float regeneracao(PlayerEntity jogador) {
		float bonus = Torre.perto(jogador) ? Torre.BONUS_REGENERACAO : 0f;
		var varinha = VarinhaItem.naMao(jogador);
		if (varinha.isPresent()) {
			Atributos a = varinha.get().atributos();
			bonus += a.regeneracao;
			if (jogador.isTouchingWaterOrRain()) {
				bonus += a.regeneracaoAgua;
			}
		}
		return REGENERACAO_POR_TICK * (1 + bonus);
	}

	public static void definir(ServerPlayerEntity jogador, float valor) {
		jogador.setAttached(MANA, Math.max(0f, Math.min(maximo(jogador), valor)));
		sincronizar(jogador);
	}

	/** Tenta gastar mana. Devolve false (e não gasta nada) se não tiver o suficiente. */
	public static boolean gastar(ServerPlayerEntity jogador, float custo) {
		float atual = obter(jogador);
		if (atual < custo) {
			return false;
		}
		definir(jogador, atual - custo);
		return true;
	}

	/** Manda o valor atual da mana para a tela do jogador. */
	public static void sincronizar(ServerPlayerEntity jogador) {
		ServerPlayNetworking.send(jogador, new ManaPayload(obter(jogador), maximo(jogador)));
	}

	private static void tick(ServerPlayerEntity jogador, int tickDoServidor) {
		float atual = obter(jogador);
		float maximo = maximo(jogador);
		// Regenera, e se trocou para uma varinha com menos mana máxima, corta o excesso
		jogador.setAttached(MANA, Math.min(maximo, atual + regeneracao(jogador)));
		// Atualiza a tela 5 vezes por segundo
		if (tickDoServidor % 4 == 0) {
			sincronizar(jogador);
		}
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(ManaPayload.ID, ManaPayload.CODEC);

		ServerTickEvents.END_SERVER_TICK.register(servidor -> {
			int tick = servidor.getTicks();
			for (ServerPlayerEntity jogador : servidor.getPlayerManager().getPlayerList()) {
				tick(jogador, tick);
			}
		});
	}
}
