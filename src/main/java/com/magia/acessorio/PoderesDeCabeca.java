package com.magia.acessorio;

import com.magia.Elemento;
import com.magia.feitico.Servos;
import com.magia.mana.Mana;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Os poderes dos itens de cabeça. Passivos (a cada meio segundo, e o Gelo a cada tick)
 * e o ativo da tecla G (Necromancia comanda os servos; Vazio dá um teleporte curto).
 */
public class PoderesDeCabeca {
	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			for (ServerPlayerEntity jogador : mundo.getPlayers()) {
				if (!(jogador.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof ItemDeCabecaItem item)) continue;
				if (item.elemento == Elemento.GELO) andarNoGelo(mundo, jogador);
				if (mundo.getTime() % 10 == 0) passivo(mundo, jogador, item.elemento);
			}
		});
		// Imunidades: Ar não sente queda, Trovão absorve raios, Gelo não congela
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entidade, fonte, dano) -> {
			if (!(entidade instanceof ServerPlayerEntity jogador)) return true;
			if (fonte.isOf(DamageTypes.FALL) && ItemDeCabecaItem.usando(jogador, Elemento.AR)) return false;
			if (fonte.isOf(DamageTypes.FREEZE) && ItemDeCabecaItem.usando(jogador, Elemento.GELO)) return false;
			if (fonte.isOf(DamageTypes.LIGHTNING_BOLT) && ItemDeCabecaItem.usando(jogador, Elemento.TROVAO)) {
				Mana.definir(jogador, Math.min(Mana.maximo(jogador), Mana.obter(jogador) + 30));
				jogador.getServerWorld().spawnParticles(ParticleTypes.ELECTRIC_SPARK, jogador.getX(), jogador.getY() + 1, jogador.getZ(), 30, 0.4, 0.8, 0.4, 0.2);
				return false;
			}
			return true;
		});
	}

	private static void efeito(PlayerEntity jogador, RegistryEntry<StatusEffect> efeito, int nivel) {
		int duracao = efeito == StatusEffects.NIGHT_VISION || efeito == StatusEffects.CONDUIT_POWER ? 260 : 40;
		jogador.addStatusEffect(new StatusEffectInstance(efeito, duracao, nivel, true, false, true));
	}

	private static void passivo(ServerWorld mundo, ServerPlayerEntity jogador, Elemento e) {
		switch (e) {
			case FOGO -> efeito(jogador, StatusEffects.FIRE_RESISTANCE, 0);
			case AGUA -> {
				if (jogador.isTouchingWater()) {
					efeito(jogador, StatusEffects.CONDUIT_POWER, 0);
					efeito(jogador, StatusEffects.DOLPHINS_GRACE, 0);
				}
			}
			case AR -> efeito(jogador, StatusEffects.JUMP_BOOST, 1);
			case TERRA -> efeito(jogador, StatusEffects.HASTE, 0);
			case GELO -> jogador.setFrozenTicks(0);
			case NATUREZA -> {
				if (mundo.isDay() && mundo.isSkyVisible(jogador.getBlockPos().up())) efeito(jogador, StatusEffects.REGENERATION, 0);
				if (mundo.getTime() % 60 == 0) crescerPlantas(mundo, jogador);
			}
			case LUZ -> {
				efeito(jogador, StatusEffects.NIGHT_VISION, 0);
				if (mundo.getTime() % 20 == 0) {
					for (LivingEntity m : mundo.getEntitiesByClass(LivingEntity.class, jogador.getBoundingBox().expand(6),
							x -> x.getType().isIn(EntityTypeTags.UNDEAD) && !x.getCommandTags().contains(com.magia.feitico.ModEfeitos.TAG_SERVO))) {
						m.setOnFireFor(3);
						mundo.spawnParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getHeight(), m.getZ(), 4, 0.2, 0.2, 0.2, 0.01);
					}
				}
			}
			case NECROMANCIA -> auraDeCura(mundo, jogador);
			case VAZIO -> {
				for (EndermanEntity ender : mundo.getEntitiesByClass(EndermanEntity.class, jogador.getBoundingBox().expand(32),
						x -> x.getTarget() == jogador)) {
					ender.setTarget(null);
					ender.stopAnger();
				}
			}
			default -> { }
		}
	}

	/** Chapéu do Necromante: servos e Tupilaks do jogador por perto regeneram devagar. */
	private static void auraDeCura(ServerWorld mundo, ServerPlayerEntity jogador) {
		for (LivingEntity m : mundo.getEntitiesByClass(LivingEntity.class, jogador.getBoundingBox().expand(12),
				x -> com.magia.servo.Comandos.criaturaDe(x, jogador))) {
			if (m.getHealth() < m.getMaxHealth()) {
				m.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0, true, false));
				if (mundo.getTime() % 40 == 0) {
					mundo.spawnParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getHeight() * 0.6, m.getZ(), 2, 0.2, 0.3, 0.2, 0.01);
				}
			}
		}
	}

	/** Tiara de Gelo: a água parada embaixo dos pés vira gelo que derrete sozinho. */
	private static void andarNoGelo(ServerWorld mundo, PlayerEntity jogador) {
		if (!jogador.isOnGround() && !mundo.getBlockState(jogador.getBlockPos().down()).isOf(Blocks.FROSTED_ICE)) return;
		BlockPos centro = jogador.getBlockPos().down();
		for (BlockPos p : BlockPos.iterate(centro.add(-2, 0, -2), centro.add(2, 0, 2))) {
			if (p.getSquaredDistance(centro) > 5) continue;
			if (mundo.getFluidState(p).isOf(Fluids.WATER) && mundo.getFluidState(p).isStill()
					&& mundo.getBlockState(p).isOf(Blocks.WATER) && mundo.getBlockState(p.up()).isAir()) {
				mundo.setBlockState(p, Blocks.FROSTED_ICE.getDefaultState());
				mundo.scheduleBlockTick(p, Blocks.FROSTED_ICE, 60 + mundo.getRandom().nextInt(60));
			}
		}
	}

	/** Coroa de Folhas: uma planta perto cresce como se tivesse farinha de osso. */
	private static void crescerPlantas(ServerWorld mundo, PlayerEntity jogador) {
		for (int tentativa = 0; tentativa < 6; tentativa++) {
			BlockPos p = jogador.getBlockPos().add(mundo.getRandom().nextInt(9) - 4, mundo.getRandom().nextInt(3) - 1, mundo.getRandom().nextInt(9) - 4);
			var estado = mundo.getBlockState(p);
			if (estado.getBlock() instanceof Fertilizable f && !estado.isOf(Blocks.GRASS_BLOCK) && f.isFertilizable(mundo, p, estado)) {
				f.grow(mundo, mundo.getRandom(), p, estado);
				mundo.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
				return;
			}
		}
	}

	/** Tecla G (Shift = chamar): o poder ativo do item de cabeça. */
	public static void ativar(ServerPlayerEntity jogador, boolean shift) {
		ItemStack cabeca = jogador.getEquippedStack(EquipmentSlot.HEAD);
		if (!(cabeca.getItem() instanceof ItemDeCabecaItem item)) {
			jogador.sendMessage(Text.translatable("mensagem.magia.cabeca.sem_item").formatted(Formatting.GRAY), true);
			return;
		}
		switch (item.elemento) {
			case NECROMANCIA -> jogador.sendMessage(Text.translatable("mensagem.magia.cabeca.necro.use_cetro").formatted(Formatting.DARK_PURPLE), true);
			case VAZIO -> teleporteCurto(jogador, cabeca);
			default -> jogador.sendMessage(Text.translatable("mensagem.magia.cabeca.sem_ativo").formatted(Formatting.GRAY), true);
		}
	}

	/** Capuz do Vazio: pula até 8 blocos para onde está olhando (sem atravessar paredes). */
	private static void teleporteCurto(ServerPlayerEntity jogador, ItemStack cabeca) {
		if (jogador.getItemCooldownManager().isCoolingDown(cabeca.getItem())) return;
		ServerWorld mundo = jogador.getServerWorld();
		Vec3d olhar = jogador.getRotationVec(1f);
		HitResult acerto = jogador.raycast(8, 1f, false);
		Vec3d destino = acerto.getType() == HitResult.Type.MISS
				? jogador.getPos().add(olhar.multiply(8))
				: acerto.getPos().subtract(olhar.multiply(0.8)).subtract(0, jogador.getStandingEyeHeight() - 0.2, 0);
		mundo.spawnParticles(ParticleTypes.PORTAL, jogador.getX(), jogador.getY() + 1, jogador.getZ(), 40, 0.3, 0.6, 0.3, 0.4);
		mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.2f);
		jogador.requestTeleport(destino.x, destino.y, destino.z);
		jogador.fallDistance = 0;
		mundo.spawnParticles(ParticleTypes.REVERSE_PORTAL, destino.x, destino.y + 1, destino.z, 40, 0.3, 0.6, 0.3, 0.1);
		jogador.getItemCooldownManager().set(cabeca.getItem(), 40);
	}
}
