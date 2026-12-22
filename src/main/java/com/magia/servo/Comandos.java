package com.magia.servo;

import com.magia.feitico.Servos;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Quem cada jogador selecionou com o Cetro dos Mortos. As criaturas selecionadas brilham. */
public final class Comandos {
	private static final Map<UUID, Set<UUID>> SELECIONADOS = new HashMap<>();

	private Comandos() {
	}

	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			if (mundo.getTime() % 20 != 0) return;
			for (ServerPlayerEntity jogador : mundo.getPlayers()) {
				Set<UUID> sel = selecaoDe(jogador);
				sel.removeIf(id -> {
					Entity e = mundo.getEntity(id);
					if (!(e instanceof LivingEntity v) || !v.isAlive()) return true;
					v.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false));
					return false;
				});
			}
		});
	}

	private static Set<UUID> selecaoDe(PlayerEntity jogador) {
		return SELECIONADOS.computeIfAbsent(jogador.getUuid(), k -> new LinkedHashSet<>());
	}

	/** A criatura (Tupilak acordado ou servo esqueleto) é deste jogador? */
	public static boolean criaturaDe(Entity e, PlayerEntity jogador) {
		if (e instanceof ServoCosturadoEntity t) return !t.isDormente() && jogador.getUuid().equals(t.getOwnerUuid());
		return Servos.servoDe(e, jogador);
	}

	/** Liga/desliga a seleção. Devolve true se ficou selecionada. */
	public static boolean alternar(PlayerEntity jogador, LivingEntity criatura) {
		Set<UUID> sel = selecaoDe(jogador);
		if (sel.remove(criatura.getUuid())) {
			criatura.removeStatusEffect(StatusEffects.GLOWING);
			return false;
		}
		sel.add(criatura.getUuid());
		criatura.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false));
		return true;
	}

	public static void limpar(ServerWorld mundo, PlayerEntity jogador) {
		for (MobEntity m : selecionados(mundo, jogador)) m.removeStatusEffect(StatusEffects.GLOWING);
		selecaoDe(jogador).clear();
	}

	public static java.util.List<MobEntity> selecionados(ServerWorld mundo, PlayerEntity jogador) {
		java.util.List<MobEntity> lista = new java.util.ArrayList<>();
		for (UUID id : selecaoDe(jogador)) {
			if (mundo.getEntity(id) instanceof MobEntity m && m.isAlive()) lista.add(m);
		}
		return lista;
	}

	/** Todas as criaturas do jogador perto dele (para o Shift sem seleção). */
	public static java.util.List<MobEntity> todasPerto(ServerWorld mundo, PlayerEntity jogador) {
		return mundo.getEntitiesByClass(MobEntity.class, jogador.getBoundingBox().expand(48), m -> criaturaDe(m, jogador));
	}
}
