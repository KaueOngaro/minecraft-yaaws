package com.magia.feitico;

import com.magia.Elemento;
import com.magia.entity.BolaDeFogoEntity;
import com.magia.entity.NuvemDoDragaoEntity;
import com.magia.entity.ProjetilMagicoEntity;
import com.magia.essencia.Efeito;
import com.magia.varinha.Atributos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * O que cada feitiço faz ao ser conjurado. Os números base são multiplicados
 * pelos atributos da varinha (poder, dano, duração e afinidade com o elemento).
 */
public class Conjuracao {
	public static final float DANO_BASE = 6f;          // 3 corações
	private static final float VELOCIDADE = 1.6f;
	private static final double ALCANCE_RAIO = 12, ALCANCE_MARCA = 24, RAIO_AREA = 4.5;

	public static float dano(Atributos a, Elemento e) {
		return DANO_BASE * a.poder * Math.max(0.1f, 1 + a.dano) * a.multiplicador(e);
	}

	public static float duracao(Atributos a) {
		return Math.max(0.2f, 1 + a.duracao);
	}

	// ---------- Projétil ----------

	public static void projetil(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Efeito nucleo) {
		float velocidade = VELOCIDADE * (1 + a.velocidade);
		if (e == Elemento.FOGO) {
			BolaDeFogoEntity bola = new BolaDeFogoEntity(mundo, jogador);
			bola.configurar(dano(a, e), 5f * duracao(a), 1.0f + 0.2f * a.poder, nucleo);
			bola.setVelocity(jogador, jogador.getPitch(), jogador.getYaw(), 0f, velocidade, 0f);
			mundo.spawnEntity(bola);
			return;
		}
		ProjetilMagicoEntity p = new ProjetilMagicoEntity(mundo, jogador, e);
		float fator = switch (e) {
			case AGUA -> 0.7f;
			default -> 0.8f;
		};
		if (e == Elemento.AR) velocidade *= 1.6f;
		p.configurar(dano(a, e) * fator, duracao(a), nucleo);
		p.setVelocity(jogador, jogador.getPitch(), jogador.getYaw(), 0f, velocidade, 0f);
		mundo.spawnEntity(p);
	}

	// ---------- Área (onde a mira aponta, ou em volta de quem conjura) ----------

	/** Onde a área cai: no alvo/bloco da mira; mirando no nada, desce até o chão. */
	public static Vec3d pontoMirado(PlayerEntity jogador, double alcance) {
		EntityHitResult r = raioDeVisao(jogador, alcance);
		if (r != null) return r.getEntity().getPos();
		Vec3d fim = fimDoRaio(jogador, alcance).subtract(jogador.getRotationVec(1f).multiply(0.1));
		HitResult chao = jogador.getWorld().raycast(new RaycastContext(fim, fim.add(0, -8, 0),
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, jogador));
		return chao.getType() == HitResult.Type.MISS ? fim : chao.getPos();
	}

	public static void area(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Vec3d centro) {
		double raio = RAIO_AREA;
		float dano = dano(a, e);
		float dur = duracao(a);

		if (e == Elemento.NECROMANCIA) {
			NuvemDoDragaoEntity nevoa = NuvemDoDragaoEntity.nevoa(mundo, centro.x, centro.y, centro.z, jogador, 3);
			nevoa.setRadius((float) raio);
			nevoa.setDuration(Math.round(120 * dur));
			nevoa.setRadiusGrowth(-0.01f);
			mundo.spawnEntity(nevoa);
			som(mundo, centro, SoundEvents.ENTITY_ZOMBIE_VILLAGER_CURE, 0.6f, 0.6f);
			return;
		}

		for (LivingEntity alvo : mundo.getEntitiesByClass(LivingEntity.class, new Box(net.minecraft.util.math.BlockPos.ofFloored(centro)).expand(raio),
				x -> x != jogador && x.isAlive() && x.getPos().squaredDistanceTo(centro) <= raio * raio)) {
			Vec3d fora = alvo.getPos().subtract(centro).multiply(1, 0, 1).normalize();
			switch (e) {
				case FOGO -> {
					alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.8f);
					alvo.setOnFireFor(4 * dur);
					empurrar(alvo, fora, 0.8, 0.35);
				}
				case AGUA -> {
					alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.4f);
					alvo.extinguish();
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, Math.round(40 * dur), 1), jogador);
					empurrar(alvo, fora, 1.6, 0.4);
				}
				case AR -> empurrar(alvo, fora, 0.6, 1.1);
				default -> { }
			}
		}

		// Visual e som
		ParticleEffect particula = switch (e) {
			case FOGO -> ParticleTypes.FLAME;
			case AGUA -> ParticleTypes.SPLASH;
			default -> ParticleTypes.CLOUD;
		};
		for (int i = 0; i < 48; i++) {
			double ang = i * Math.PI * 2 / 48;
			mundo.spawnParticles(particula, centro.x + Math.cos(ang) * 1.2, centro.y + 0.3, centro.z + Math.sin(ang) * 1.2,
					0, Math.cos(ang), 0.05, Math.sin(ang), 0.5);
		}
		switch (e) {
			case FOGO -> {
				mundo.spawnParticles(ParticleTypes.EXPLOSION, centro.x, centro.y + 0.5, centro.z, 3, 1.2, 0.3, 1.2, 0);
				som(mundo, centro, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.8f, 1.2f);
			}
			case AGUA -> {
				mundo.spawnParticles(ParticleTypes.SPLASH, centro.x, centro.y + 0.5, centro.z, 120, raio / 2, 0.3, raio / 2, 0.2);
				ProjetilMagicoEntity.apagarFogo(mundo, net.minecraft.util.math.BlockPos.ofFloored(centro), (int) raio);
				som(mundo, centro, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1f, 0.8f);
			}
			case AR -> {
				mundo.spawnParticles(ParticleTypes.GUST, centro.x, centro.y + 0.5, centro.z, 6, raio / 2, 0.3, raio / 2, 0);
				som(mundo, centro, SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.4f);
			}
			default -> { }
		}
	}

	private static void empurrar(Entity alvo, Vec3d direcao, double forca, double cima) {
		alvo.addVelocity(direcao.x * forca, cima, direcao.z * forca);
		alvo.velocityModified = true;
	}

	// ---------- Marca (no alvo que você está olhando) ----------

	/** O ser vivo na mira (paredes bloqueiam). */
	public static LivingEntity mirar(PlayerEntity jogador, double alcance) {
		EntityHitResult r = raioDeVisao(jogador, alcance);
		return r != null && r.getEntity() instanceof LivingEntity vivo ? vivo : null;
	}

	public static void marca(ServerWorld mundo, PlayerEntity jogador, LivingEntity alvo, Elemento e, Atributos a) {
		int ticks = Math.round(20 * duracao(a));
		switch (e) {
			case FOGO -> {
				int nivel = Math.max(0, Math.min(2, Math.round(a.poder * a.multiplicador(e)) - 1));
				alvo.addStatusEffect(new StatusEffectInstance(ModEfeitos.BRASA, 6 * ticks, nivel), jogador);
			}
			case AGUA -> {
				alvo.extinguish();
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 8 * ticks, 1), jogador);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 8 * ticks, 0), jogador);
			}
			case AR -> alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 3 * ticks, 0), jogador);
			case NECROMANCIA -> alvo.addStatusEffect(new StatusEffectInstance(ModEfeitos.MALDICAO, 10 * ticks, 0), jogador);
			default -> { }
		}
		if (alvo != jogador) {
			linha(mundo, jogador.getEyePos().add(0, -0.2, 0), alvo.getPos().add(0, alvo.getHeight() / 2, 0), particula(e), 0.4);
		}
		mundo.spawnParticles(particula(e), alvo.getX(), alvo.getBodyY(0.6), alvo.getZ(), 25, 0.3, 0.4, 0.3, 0.05);
		mundo.spawnParticles(ParticleTypes.ENCHANT, alvo.getX(), alvo.getBodyY(1.0), alvo.getZ(), 20, 0.3, 0.3, 0.3, 0.5);
		som(mundo, jogador, SoundEvents.ENTITY_EVOKER_CAST_SPELL, 0.7f, 1.4f);
	}

	// ---------- Raio (contínuo, chamado várias vezes por segundo) ----------

	public static void raio(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, boolean pulso) {
		Vec3d inicio = jogador.getEyePos().add(0, -0.25, 0);
		Vec3d fim = fimDoRaio(jogador, ALCANCE_RAIO);
		EntityHitResult acerto = raioDeVisao(jogador, ALCANCE_RAIO);
		if (acerto != null) fim = acerto.getPos();

		linha(mundo, inicio.add(jogador.getRotationVec(1f).multiply(0.6)), fim, particula(e), 0.35);
		if (!pulso) return;

		if (e == Elemento.FOGO) som(mundo, jogador, SoundEvents.BLOCK_FIRE_AMBIENT, 0.8f, 1.5f);
		if (e == Elemento.AGUA) ProjetilMagicoEntity.apagarFogo(mundo, net.minecraft.util.math.BlockPos.ofFloored(fim), 1);
		if (acerto == null || !(acerto.getEntity() instanceof LivingEntity alvo)) return;

		float dano = dano(a, e);
		Vec3d direcao = jogador.getRotationVec(1f);
		switch (e) {
			case FOGO -> {
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.25f);
				alvo.setOnFireFor(2 * duracao(a));
			}
			case AGUA -> {   // Corrente: puxa o alvo até você
				alvo.extinguish();
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.08f);
				Vec3d puxar = jogador.getPos().subtract(alvo.getPos()).normalize().multiply(0.45);
				alvo.addVelocity(puxar.x, 0.08, puxar.z);
				alvo.velocityModified = true;
			}
			case AR -> {     // Vendaval: empurra sem parar
				alvo.addVelocity(direcao.x * 0.55, 0.12, direcao.z * 0.55);
				alvo.velocityModified = true;
			}
			case NECROMANCIA -> {   // Dreno de Vida
				float tirado = dano * 0.2f;
				if (alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), tirado)) {
					jogador.heal(tirado * 0.5f);
					mundo.spawnParticles(ParticleTypes.HEART, jogador.getX(), jogador.getBodyY(1.1), jogador.getZ(), 1, 0.2, 0.1, 0.2, 0);
				}
			}
			default -> { }
		}
	}

	// ---------- Ajudantes ----------

	public static void somDeConjurar(ServerWorld mundo, PlayerEntity jogador, Elemento e) {
		SoundEvent s = switch (e) {
			case FOGO -> SoundEvents.ENTITY_BLAZE_SHOOT;
			case AGUA -> SoundEvents.ENTITY_GENERIC_SPLASH;
			case AR -> SoundEvents.ENTITY_PHANTOM_FLAP;
			case NECROMANCIA -> SoundEvents.ENTITY_SKELETON_SHOOT;
			default -> SoundEvents.ENTITY_EVOKER_CAST_SPELL;
		};
		som(mundo, jogador, s, 0.8f, 1.2f);
	}

	private static ParticleEffect particula(Elemento e) {
		return switch (e) {
			case FOGO -> ParticleTypes.FLAME;
			case AGUA -> ParticleTypes.SPLASH;
			case AR -> ParticleTypes.CLOUD;
			case NECROMANCIA -> ParticleTypes.SOUL;
			default -> ParticleTypes.ENCHANT;
		};
	}

	private static void som(ServerWorld mundo, Vec3d pos, SoundEvent s, float volume, float tom) {
		mundo.playSound(null, pos.x, pos.y, pos.z, s, SoundCategory.PLAYERS, volume, tom);
	}

	private static void som(ServerWorld mundo, PlayerEntity jogador, SoundEvent s, float volume, float tom) {
		mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), s, SoundCategory.PLAYERS, volume, tom);
	}

	private static void linha(ServerWorld mundo, Vec3d de, Vec3d ate, ParticleEffect particula, double passo) {
		Vec3d d = ate.subtract(de);
		int n = (int) Math.max(1, d.length() / passo);
		for (int i = 0; i <= n; i++) {
			Vec3d p = de.add(d.multiply((double) i / n));
			mundo.spawnParticles(particula, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
		}
	}

	/** Até onde a visão vai antes de bater num bloco. */
	private static Vec3d fimDoRaio(PlayerEntity jogador, double alcance) {
		Vec3d olho = jogador.getEyePos();
		Vec3d longe = olho.add(jogador.getRotationVec(1f).multiply(alcance));
		HitResult bloco = jogador.getWorld().raycast(new RaycastContext(olho, longe,
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, jogador));
		return bloco.getType() == HitResult.Type.MISS ? longe : bloco.getPos();
	}

	/** Primeira entidade na linha de visão (antes de bater num bloco). */
	private static EntityHitResult raioDeVisao(PlayerEntity jogador, double alcance) {
		Vec3d olho = jogador.getEyePos();
		Vec3d fim = fimDoRaio(jogador, alcance);
		Box caixa = jogador.getBoundingBox().stretch(fim.subtract(olho)).expand(1.0);
		return ProjectileUtil.raycast(jogador, olho, fim, caixa,
				x -> !x.isSpectator() && x.canHit() && x instanceof LivingEntity, olho.squaredDistanceTo(fim));
	}
}
