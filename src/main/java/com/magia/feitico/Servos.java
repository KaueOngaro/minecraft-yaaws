package com.magia.feitico;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Esqueletos levantados pela Necromancia (Servos). Ficam até morrer, lutam contra monstros
 * e seguem quem os levantou. O dono fica guardado numa etiqueta do esqueleto.
 */
public class Servos {
	/** Quantos servos cada jogador pode ter ao mesmo tempo. */
	public static final int MAXIMO = 6;
	private static final String PREFIXO_DONO = "magia_dono:";

	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			if (mundo.getTime() % 10 != 0) return;
			for (MobEntity servo : servosDe(mundo, null)) comandar(mundo, servo);
		});
	}

	public static void levantar(ServerWorld mundo, Vec3d pos, PlayerEntity dono) {
		for (int i = 0; i < 2; i++) {
			var esqueleto = EntityType.SKELETON.create(mundo);
			if (esqueleto == null) continue;
			esqueleto.refreshPositionAndAngles(pos.x + (i == 0 ? 1 : -1), pos.y, pos.z, dono.getYaw(), 0);
			esqueleto.initialize(mundo, mundo.getLocalDifficulty(esqueleto.getBlockPos()), SpawnReason.MOB_SUMMONED, null);
			esqueleto.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));   // não queima no sol
			for (EquipmentSlot s : EquipmentSlot.values()) esqueleto.setEquipmentDropChance(s, 0f);
			esqueleto.addCommandTag(ModEfeitos.TAG_SERVO);
			esqueleto.addCommandTag(PREFIXO_DONO + dono.getUuidAsString());
			esqueleto.setPersistent();
			mundo.spawnEntity(esqueleto);
			// Surge do chão: terra rachando, fogo das almas e espíritos subindo
			var chao = mundo.getBlockState(esqueleto.getBlockPos().down());
			if (!chao.isAir()) {
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, chao),
						esqueleto.getX(), esqueleto.getY() + 0.1, esqueleto.getZ(), 40, 0.5, 0.1, 0.5, 0.2);
			}
			mundo.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, esqueleto.getX(), esqueleto.getY() + 0.2, esqueleto.getZ(), 40, 0.4, 0.1, 0.4, 0.06);
			mundo.spawnParticles(ParticleTypes.SCULK_SOUL, esqueleto.getX(), esqueleto.getY() + 0.5, esqueleto.getZ(), 15, 0.3, 0.8, 0.3, 0.05);
			mundo.spawnParticles(ParticleTypes.SOUL, esqueleto.getX(), esqueleto.getY() + 1, esqueleto.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
		}
		mundo.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.1, pos.z, 60, 2, 0.05, 2, 0.02);
		mundo.playSound(null, pos.x, pos.y, pos.z, net.minecraft.sound.SoundEvents.ENTITY_WARDEN_EMERGE, net.minecraft.sound.SoundCategory.HOSTILE, 0.6f, 1.6f);
		mundo.playSound(null, pos.x, pos.y, pos.z, net.minecraft.sound.SoundEvents.ENTITY_WITHER_SKELETON_AMBIENT, net.minecraft.sound.SoundCategory.HOSTILE, 1f, 0.7f);
	}

	/** Servos vivos (de um dono, ou de todos se dono == null) neste mundo. */
	public static List<MobEntity> servosDe(ServerWorld mundo, UUID dono) {
		List<MobEntity> lista = new ArrayList<>();
		String etiqueta = dono == null ? null : PREFIXO_DONO + dono;
		for (Entity e : mundo.iterateEntities()) {
			if (e instanceof MobEntity m && m.isAlive() && m.getCommandTags().contains(ModEfeitos.TAG_SERVO)
					&& (etiqueta == null || m.getCommandTags().contains(etiqueta))) {
				lista.add(m);
			}
		}
		return lista;
	}

	private static PlayerEntity dono(ServerWorld mundo, MobEntity servo) {
		for (String t : servo.getCommandTags()) {
			if (t.startsWith(PREFIXO_DONO)) {
				try {
					return mundo.getPlayerByUuid(UUID.fromString(t.substring(PREFIXO_DONO.length())));
				} catch (IllegalArgumentException ignorar) {
					return null;
				}
			}
		}
		return null;
	}

	/** Ataca o monstro mais perto; sem monstros, segue o dono. Nunca mira em jogadores nem em outros servos. */
	private static void comandar(ServerWorld mundo, MobEntity servo) {
		LivingEntity alvo = servo.getTarget();
		boolean alvoRuim = alvo == null || !alvo.isAlive() || alvo instanceof PlayerEntity
				|| alvo.getCommandTags().contains(ModEfeitos.TAG_SERVO);
		if (!alvoRuim) return;
		LivingEntity novo = mundo.getEntitiesByClass(LivingEntity.class, servo.getBoundingBox().expand(16),
						e -> e instanceof Monster && e.isAlive() && !e.getCommandTags().contains(ModEfeitos.TAG_SERVO))
				.stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(servo))).orElse(null);
		servo.setTarget(novo);
		PlayerEntity dono = dono(mundo, servo);
		if (novo == null && dono != null) {
			double dist = servo.squaredDistanceTo(dono);
			if (dist > 24 * 24) {
				servo.refreshPositionAndAngles(dono.getX(), dono.getY(), dono.getZ(), servo.getYaw(), 0);   // longe demais: vem junto
			} else if (dist > 36) {
				servo.getNavigation().startMovingTo(dono, 1.1);
			}
		}
	}
}
