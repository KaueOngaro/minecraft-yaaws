package com.magia.feitico;

import com.magia.acessorio.ComandarServosPayload;
import com.magia.acessorio.ItemDeCabecaItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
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
	/** Servo mandado ficar: guarda o lugar "x:y:z" e não segue o dono. */
	private static final String PREFIXO_GUARDA = "magia_guarda:";

	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			if (mundo.getTime() % 10 != 0) return;
			for (MobEntity servo : servosDe(mundo, null)) comandar(mundo, servo);
		});
		PayloadTypeRegistry.playC2S().register(ComandarServosPayload.ID, ComandarServosPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ComandarServosPayload.ID,
				(mensagem, contexto) -> com.magia.acessorio.PoderesDeCabeca.ativar(contexto.player(), mensagem.chamar()));
	}

	// ---------- Ordens do Chapéu do Necromante ----------

	/** Tecla G: ataca o que está na mira; sem alvo, alterna ficar/seguir. Com Shift: chama todos de volta. */
	public static void ordem(ServerPlayerEntity jogador, boolean chamar) {
		if (!ItemDeCabecaItem.usando(jogador, com.magia.Elemento.NECROMANCIA)) {
			avisar(jogador, Text.translatable("mensagem.magia.cabeca.necro.sem_elmo"));
			return;
		}
		ServerWorld mundo = jogador.getServerWorld();
		List<MobEntity> servos = servosDe(mundo, jogador.getUuid());
		if (servos.isEmpty()) {
			avisar(jogador, Text.translatable("mensagem.magia.cabeca.necro.sem_servos"));
			return;
		}
		if (chamar) {
			for (int i = 0; i < servos.size(); i++) {
				MobEntity servo = servos.get(i);
				mundo.spawnParticles(ParticleTypes.SOUL, servo.getX(), servo.getY() + 1, servo.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
				double a = i * Math.PI * 2 / servos.size();
				servo.refreshPositionAndAngles(jogador.getX() + Math.cos(a) * 2, jogador.getY(), jogador.getZ() + Math.sin(a) * 2, jogador.getYaw(), 0);
				servo.setTarget(null);
				servo.getNavigation().stop();
				tirarGuarda(servo);
				mundo.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, servo.getX(), servo.getY() + 0.3, servo.getZ(), 15, 0.3, 0.3, 0.3, 0.03);
			}
			mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, SoundCategory.PLAYERS, 0.8f, 1.4f);
			avisar(jogador, Text.translatable("mensagem.magia.cabeca.necro.chamar", servos.size()));
			return;
		}

		LivingEntity alvo = alvoNaMira(jogador);
		if (alvo != null) {
			for (MobEntity servo : servos) servo.setTarget(alvo);
			alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60, 0, false, false));
			mundo.spawnParticles(ParticleTypes.SCULK_SOUL, alvo.getX(), alvo.getY() + alvo.getHeight() + 0.3, alvo.getZ(), 10, 0.2, 0.2, 0.2, 0.02);
			mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ENTITY_SKELETON_AMBIENT, SoundCategory.PLAYERS, 1f, 0.6f);
			avisar(jogador, Text.translatable("mensagem.magia.cabeca.necro.atacar", alvo.getDisplayName()));
			return;
		}

		// Sem alvo: se algum está seguindo, todos ficam onde estão; senão, todos voltam a seguir
		boolean algumSegue = servos.stream().anyMatch(servo -> guarda(servo) == null);
		for (MobEntity servo : servos) {
			tirarGuarda(servo);
			if (algumSegue) {
				servo.addCommandTag(PREFIXO_GUARDA + servo.getBlockX() + ":" + servo.getBlockY() + ":" + servo.getBlockZ());
				servo.getNavigation().stop();
			}
			mundo.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, servo.getX(), servo.getY() + 0.1, servo.getZ(), 8, 0.3, 0.05, 0.3, 0.01);
		}
		mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ENTITY_SKELETON_STEP, SoundCategory.PLAYERS, 1f, 0.8f);
		avisar(jogador, Text.translatable(algumSegue ? "mensagem.magia.cabeca.necro.ficar" : "mensagem.magia.cabeca.necro.seguir"));
	}

	private static void avisar(PlayerEntity jogador, Text texto) {
		jogador.sendMessage(texto.copy().formatted(Formatting.DARK_PURPLE), true);
	}

	/** O ser vivo que o jogador está olhando (até 32 blocos, sem atravessar paredes). Nunca jogadores nem servos. */
	private static LivingEntity alvoNaMira(PlayerEntity jogador) {
		double alcance = 32;
		Vec3d olho = jogador.getEyePos();
		Vec3d fim = olho.add(jogador.getRotationVec(1f).multiply(alcance));
		var bloco = jogador.raycast(alcance, 1f, false);
		if (bloco.getType() != net.minecraft.util.hit.HitResult.Type.MISS) fim = bloco.getPos();
		EntityHitResult acerto = ProjectileUtil.raycast(jogador, olho, fim,
				jogador.getBoundingBox().stretch(fim.subtract(olho)).expand(1),
				e -> e instanceof LivingEntity && e.isAlive() && !(e instanceof PlayerEntity)
						&& !e.getCommandTags().contains(ModEfeitos.TAG_SERVO),
				olho.squaredDistanceTo(fim));
		return acerto != null ? (LivingEntity) acerto.getEntity() : null;
	}

	private static BlockPos guarda(MobEntity servo) {
		for (String t : servo.getCommandTags()) {
			if (t.startsWith(PREFIXO_GUARDA)) {
				String[] p = t.substring(PREFIXO_GUARDA.length()).split(":");
				try {
					return new BlockPos(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
				} catch (RuntimeException ignorar) {
					return null;
				}
			}
		}
		return null;
	}

	/** Cetro: o servo vai até o lugar e fica guardando ele. */
	public static void irPara(MobEntity servo, BlockPos lugar) {
		tirarGuarda(servo);
		servo.addCommandTag(PREFIXO_GUARDA + lugar.getX() + ":" + lugar.getY() + ":" + lugar.getZ());
		servo.setTarget(null);
		servo.getNavigation().startMovingTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, 1.1);
	}

	/** Cetro: o servo volta a seguir o dono. */
	public static void seguir(MobEntity servo) {
		tirarGuarda(servo);
		servo.setTarget(null);
	}

	/** O servo é deste jogador? */
	public static boolean servoDe(Entity e, PlayerEntity jogador) {
		return e instanceof MobEntity m && m.getCommandTags().contains(ModEfeitos.TAG_SERVO)
				&& m.getCommandTags().contains(PREFIXO_DONO + jogador.getUuidAsString());
	}

	private static void tirarGuarda(MobEntity servo) {
		servo.getCommandTags().removeIf(t -> t.startsWith(PREFIXO_GUARDA));
	}

	public static void levantar(ServerWorld mundo, Vec3d pos, PlayerEntity dono, int vida) {
		for (int i = 0; i < 2; i++) {
			var esqueleto = EntityType.SKELETON.create(mundo);
			if (esqueleto == null) continue;
			esqueleto.refreshPositionAndAngles(pos.x + (i == 0 ? 1 : -1), pos.y, pos.z, dono.getYaw(), 0);
			esqueleto.initialize(mundo, mundo.getLocalDifficulty(esqueleto.getBlockPos()), SpawnReason.MOB_SUMMONED, null);
			// roupa rasgada própria dos servos; o capuz também impede que queimem no sol
			esqueleto.equipStack(EquipmentSlot.HEAD, new ItemStack(com.magia.item.ModItems.CAPUZ_ESFARRAPADO));
			esqueleto.equipStack(EquipmentSlot.CHEST, new ItemStack(com.magia.item.ModItems.TRAPOS_ESFARRAPADOS));
			for (EquipmentSlot s : EquipmentSlot.values()) esqueleto.setEquipmentDropChance(s, 0f);
			var vidaMaxima = esqueleto.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH);
			if (vidaMaxima != null) vidaMaxima.setBaseValue(Math.max(20, vida));
			esqueleto.setHealth(esqueleto.getMaxHealth());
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
	/** Desfaz todos os servos do jogador: viram pó de ossos e almas sobem. */
	public static void dispensar(net.minecraft.server.network.ServerPlayerEntity jogador) {
		ServerWorld mundo = jogador.getServerWorld();
		List<MobEntity> servos = servosDe(mundo, jogador.getUuid());
		for (MobEntity servo : servos) {
			mundo.spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.BONE_MEAL)),
					servo.getX(), servo.getY() + 1, servo.getZ(), 25, 0.3, 0.6, 0.3, 0.05);
			mundo.spawnParticles(ParticleTypes.SOUL, servo.getX(), servo.getY() + 1, servo.getZ(), 8, 0.3, 0.5, 0.3, 0.03);
			mundo.playSound(null, servo.getBlockPos(), SoundEvents.ENTITY_SKELETON_DEATH, SoundCategory.HOSTILE, 0.8f, 0.7f);
			servo.discard();
		}
		jogador.sendMessage(net.minecraft.text.Text.translatable(servos.isEmpty()
				? "mensagem.magia.servos.nenhum" : "mensagem.magia.servos.dispensados", servos.size()), true);
	}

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

	/**
	 * Ataca o monstro mais perto; sem monstros, segue o dono (ou volta ao lugar que guarda).
	 * Nunca mira em jogadores nem em outros servos. Com o Chapéu do Necromante na cabeça do dono, ficam mais fortes.
	 */
	private static void comandar(ServerWorld mundo, MobEntity servo) {
		PlayerEntity dono = dono(mundo, servo);
		if (dono != null && ItemDeCabecaItem.usando(dono, com.magia.Elemento.NECROMANCIA)) {
			servo.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, true, false));
			servo.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 0, true, false));
			servo.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, true, false));
		}
		BlockPos guarda = guarda(servo);
		LivingEntity alvo = servo.getTarget();
		boolean alvoRuim = alvo == null || !alvo.isAlive() || alvo instanceof PlayerEntity
				|| alvo.getCommandTags().contains(ModEfeitos.TAG_SERVO);
		if (!alvoRuim) return;
		var area = guarda != null ? new net.minecraft.util.math.Box(guarda).expand(12) : servo.getBoundingBox().expand(16);
		LivingEntity novo = mundo.getEntitiesByClass(LivingEntity.class, area,
						e -> e instanceof Monster && e.isAlive() && !e.getCommandTags().contains(ModEfeitos.TAG_SERVO))
				.stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(servo))).orElse(null);
		servo.setTarget(novo);
		if (novo == null && guarda != null) {
			if (servo.squaredDistanceTo(Vec3d.ofBottomCenter(guarda)) > 9) {
				servo.getNavigation().startMovingTo(guarda.getX() + 0.5, guarda.getY(), guarda.getZ() + 0.5, 1.0);
			}
		} else if (novo == null && dono != null) {
			double dist = servo.squaredDistanceTo(dono);
			if (dist > 24 * 24) {
				servo.refreshPositionAndAngles(dono.getX(), dono.getY(), dono.getZ(), servo.getYaw(), 0);   // longe demais: vem junto
			} else if (dist > 36) {
				servo.getNavigation().startMovingTo(dono, 1.1);
			}
		}
	}
}
