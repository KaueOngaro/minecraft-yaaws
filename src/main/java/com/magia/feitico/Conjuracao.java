package com.magia.feitico;

import com.magia.Elemento;
import com.magia.entity.BolaDeFogoEntity;
import com.magia.entity.InvocacaoEntity;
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

	public static void projetil(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Efeito nucleo, java.util.List<Modificador> mods) {
		int ricochetes = mods.contains(Modificador.RICOCHETEAR) ? 2 : 0;
		if (mods.contains(Modificador.DIVIDIR)) {   // três projéteis em leque
			for (float desvio : new float[]{-12f, 0f, 12f}) lancar(mundo, jogador, e, a, nucleo, jogador.getYaw() + desvio, ricochetes);
		} else {
			lancar(mundo, jogador, e, a, nucleo, jogador.getYaw(), ricochetes);
		}
	}

	private static void lancar(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Efeito nucleo, float yaw, int ricochetes) {
		float velocidade = VELOCIDADE * (1 + a.velocidade);
		if (e == Elemento.FOGO) {
			BolaDeFogoEntity bola = new BolaDeFogoEntity(mundo, jogador);
			bola.configurar(dano(a, e), 5f * duracao(a), 1.0f + 0.2f * a.poder, nucleo);
			bola.ricochetes(ricochetes);
			bola.setVelocity(jogador, jogador.getPitch(), yaw, 0f, velocidade, 0f);
			mundo.spawnEntity(bola);
			return;
		}
		ProjetilMagicoEntity p = new ProjetilMagicoEntity(mundo, jogador, e);
		float fator = switch (e) {
			case AGUA -> 0f;   // Jato d'Água: só empurra (controle, sem dano)
			case TERRA -> 1.3f;     // Rocha: pesada
			case TROVAO -> 0.6f;    // Faísca: o resto vai nos saltos
			case GELO -> 0.7f;
			case NATUREZA -> 0.5f;  // Espinho: o veneno faz o resto
			case VAZIO -> 0.3f;     // Esfera: o forte é o teleporte
			default -> 0.8f;
		};
		if (e == Elemento.TERRA) velocidade *= 0.8f;
		if (e == Elemento.AR) velocidade *= 1.6f;
		p.configurar(dano(a, e) * fator, duracao(a), nucleo);
		p.ricochetes(ricochetes);
		p.setVelocity(jogador, jogador.getPitch(), yaw, 0f, velocidade, 0f);
		mundo.spawnEntity(p);
	}

	// ---------- Área (onde a mira aponta, ou em volta de quem conjura) ----------

	/** Onde a área cai: no alvo/bloco da mira; mirando no nada, desce até o chão. */
	public static Vec3d pontoMirado(PlayerEntity jogador, double alcance) {
		return pontoMirado(jogador, alcance, null);
	}

	/** Com o Gelo, a superfície da água conta como chão. */
	public static Vec3d pontoMirado(PlayerEntity jogador, double alcance, Elemento e) {
		RaycastContext.FluidHandling agua = e == Elemento.GELO && !jogador.isSubmergedInWater()
				? RaycastContext.FluidHandling.SOURCE_ONLY : RaycastContext.FluidHandling.NONE;
		EntityHitResult r = raioDeVisao(jogador, alcance);
		if (r != null) return r.getEntity().getPos();
		Vec3d fim = fimDoRaio(jogador, alcance, agua).subtract(jogador.getRotationVec(1f).multiply(0.1));
		HitResult chao = jogador.getWorld().raycast(new RaycastContext(fim, fim.add(0, -8, 0),
				RaycastContext.ShapeType.COLLIDER, agua, jogador));
		return chao.getType() == HitResult.Type.MISS ? fim : chao.getPos();
	}

	public static void area(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Vec3d centro, java.util.List<Modificador> mods) {
		area(mundo, jogador, e, a, centro);
		if (mods.contains(Modificador.DIVIDIR)) {   // mais duas áreas, uma de cada lado
			Vec3d lado = ladoDe(jogador).multiply(5);
			area(mundo, jogador, e, a, noChao(mundo, centro.add(lado), e));
			area(mundo, jogador, e, a, noChao(mundo, centro.subtract(lado), e));
		}
	}

	/** Vetor horizontal apontando para a direita de quem conjura. */
	private static Vec3d ladoDe(PlayerEntity jogador) {
		Vec3d olhar = jogador.getRotationVec(1f).multiply(1, 0, 1);
		if (olhar.lengthSquared() < 1e-4) olhar = new Vec3d(0, 0, 1);
		olhar = olhar.normalize();
		return new Vec3d(-olhar.z, 0, olhar.x);
	}

	/** Acerta a altura de um ponto: sobe se estiver dentro de um bloco, desce até o chão se estiver no ar. */
	private static Vec3d noChao(ServerWorld mundo, Vec3d p, Elemento e) {
		HitResult chao = mundo.raycast(new RaycastContext(p.add(0, 3, 0), p.add(0, -6, 0),
				RaycastContext.ShapeType.COLLIDER, e == Elemento.GELO ? RaycastContext.FluidHandling.SOURCE_ONLY : RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
		return chao.getType() == HitResult.Type.MISS ? p : chao.getPos();
	}

	private static void area(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Vec3d centro) {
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

		if (e == Elemento.TROVAO) {   // Tempestade: raios em até 3 inimigos
			mundo.getEntitiesByClass(LivingEntity.class, new Box(net.minecraft.util.math.BlockPos.ofFloored(centro)).expand(raio + 2),
							x -> x != jogador && x.isAlive() && !(x instanceof PlayerEntity))
					.stream().sorted(java.util.Comparator.comparingDouble(x -> x.getPos().squaredDistanceTo(centro)))
					.limit(3).forEach(alvo -> {
						raioCaindo(mundo, alvo.getPos());
						alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano);
					});
			mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, centro.x, centro.y + 0.5, centro.z, 60, raio / 2, 0.5, raio / 2, 0.3);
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
					alvo.extinguish();   // Onda: controle, sem dano
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, Math.round(40 * dur), 1), jogador);
					empurrar(alvo, fora, 1.6, 0.4);
				}
				case AR -> empurrar(alvo, fora, 0.6, 1.1);
				case TERRA -> {   // Tremor
					alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.7f);
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, Math.round(60 * dur), 1), jogador);
					empurrar(alvo, fora, 0.1, 0.45);
				}
				case GELO -> {    // Nevasca
					alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.3f);
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, Math.round(80 * dur), 2), jogador);
					alvo.setFrozenTicks(Math.max(alvo.getFrozenTicks(), 220));
				}
				case NATUREZA -> {   // Raízes: prende (controle, sem dano)
					if (alvo instanceof PlayerEntity) break;
					alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, Math.round(80 * dur), 5), jogador);
					Raizes.prender(mundo, alvo, Math.round(80 * dur));
				}
				case LUZ -> {     // Clarão: cega; mortos-vivos também queimam
					if (!(alvo instanceof PlayerEntity)) {
						alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, Math.round(80 * dur), 0), jogador);
					}
					if (alvo.getType().isIn(net.minecraft.registry.tag.EntityTypeTags.UNDEAD)) {
						alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano);
						alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, Math.round(100 * dur), 0), jogador);
					}
				}
				case VAZIO -> {   // Singularidade: suga para o centro
					alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.4f);
					Vec3d dentro = centro.subtract(alvo.getPos());
					empurrar(alvo, dentro.multiply(1, 0, 1).normalize(), Math.min(1.4, dentro.length() * 0.35), 0.15);
				}
				default -> { }
			}
		}

		Reacoes.reagir(mundo, jogador, e, centro, raio, 0.35f);

		// Visual e som
		ParticleEffect particula = particula(e);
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
				som(mundo, centro, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1f, 0.8f);
			}
			case AR -> {
				mundo.spawnParticles(ParticleTypes.GUST, centro.x, centro.y + 0.5, centro.z, 6, raio / 2, 0.3, raio / 2, 0);
				som(mundo, centro, SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.4f);
			}
			case TERRA -> {
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,
						net.minecraft.block.Blocks.DIRT.getDefaultState()), centro.x, centro.y + 0.2, centro.z, 150, raio / 2, 0.1, raio / 2, 0.2);
				som(mundo, centro, SoundEvents.ENTITY_WARDEN_ATTACK_IMPACT, 1f, 0.6f);
			}
			case GELO -> {
				mundo.spawnParticles(ParticleTypes.SNOWFLAKE, centro.x, centro.y + 1, centro.z, 150, raio / 2, 1, raio / 2, 0.05);
				som(mundo, centro, SoundEvents.BLOCK_POWDER_SNOW_STEP, 1.2f, 0.6f);
			}
			case NATUREZA -> {
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,
						net.minecraft.block.Blocks.ROOTED_DIRT.getDefaultState()), centro.x, centro.y + 0.2, centro.z, 90, raio / 2, 0.1, raio / 2, 0.15);
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,
						net.minecraft.block.Blocks.MANGROVE_ROOTS.getDefaultState()), centro.x, centro.y + 0.3, centro.z, 40, raio / 2, 0.2, raio / 2, 0.1);
				som(mundo, centro, SoundEvents.BLOCK_ROOTS_PLACE, 1.2f, 0.7f);
				som(mundo, centro, SoundEvents.BLOCK_MANGROVE_ROOTS_PLACE, 1.2f, 0.6f);
			}
			case LUZ -> {
				mundo.spawnParticles(ParticleTypes.FLASH, centro.x, centro.y + 1, centro.z, 1, 0, 0, 0, 0);
				mundo.spawnParticles(ParticleTypes.END_ROD, centro.x, centro.y + 1, centro.z, 80, raio / 2, 1, raio / 2, 0.1);
				som(mundo, centro, SoundEvents.BLOCK_BEACON_ACTIVATE, 1f, 1.8f);
			}
			case VAZIO -> {
				mundo.spawnParticles(ParticleTypes.REVERSE_PORTAL, centro.x, centro.y + 1, centro.z, 150, raio / 2, 1, raio / 2, 0.05);
				som(mundo, centro, SoundEvents.BLOCK_PORTAL_TRIGGER, 0.5f, 1.6f);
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

	public static void marca(ServerWorld mundo, PlayerEntity jogador, LivingEntity alvo, Elemento e, Atributos a, java.util.List<Modificador> mods) {
		marca(mundo, jogador, alvo, e, a);
		if (mods.contains(Modificador.DIVIDIR) && alvo != jogador) {   // mais 2 alvos perto do primeiro
			mundo.getEntitiesByClass(LivingEntity.class, alvo.getBoundingBox().expand(8),
							x -> x != alvo && x != jogador && x.isAlive() && !(x instanceof PlayerEntity))
					.stream().sorted(java.util.Comparator.comparingDouble(x -> x.squaredDistanceTo(alvo)))
					.limit(2).forEach(x -> marca(mundo, jogador, x, e, a));
		}
	}

	private static void marca(ServerWorld mundo, PlayerEntity jogador, LivingEntity alvo, Elemento e, Atributos a) {
		if (e == Elemento.NECROMANCIA && com.magia.servo.ServoCosturadoEntity.tentarDespertar(mundo, jogador, alvo)) return;   // a Maldição dá vida ao Tupilak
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
			case TERRA -> {   // Petrificar: não consegue andar
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 4 * ticks, 6), jogador);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 4 * ticks, 2), jogador);
			}
			case TROVAO -> alvo.addStatusEffect(new StatusEffectInstance(ModEfeitos.PARA_RAIOS, 60, 0), jogador);
			case GELO -> {    // Congelar
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 3 * ticks, 6), jogador);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 3 * ticks, 1), jogador);
				alvo.setFrozenTicks(Math.max(alvo.getFrozenTicks(), 300));
			}
			case NATUREZA -> alvo.addStatusEffect(new StatusEffectInstance(ModEfeitos.ESPOROS, 6 * ticks, 0), jogador);
			case LUZ -> {     // Revelar
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 10 * ticks, 0), jogador);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 10 * ticks, 0), jogador);
			}
			case VAZIO -> ProjetilMagicoEntity.teleportarAoAcaso(alvo, 16);   // Exílio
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

	public static void raio(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, boolean pulso, java.util.List<Modificador> mods) {
		// O sopro de gelo para na superfície da água (para congelá-la); os outros atravessam
		Vec3d fim = fimDoRaio(jogador, ALCANCE_RAIO, e == Elemento.GELO && !jogador.isSubmergedInWater()
				? RaycastContext.FluidHandling.SOURCE_ONLY : RaycastContext.FluidHandling.NONE);
		EntityHitResult acerto = raioDeVisao(jogador, ALCANCE_RAIO);
		if (acerto != null) fim = acerto.getPos();

		// Ricochetear: o raio salta do alvo para o vizinho mais perto
		LivingEntity segundo = null;
		if (mods.contains(Modificador.RICOCHETEAR) && acerto != null && acerto.getEntity() instanceof LivingEntity primeiro) {
			segundo = mundo.getEntitiesByClass(LivingEntity.class, primeiro.getBoundingBox().expand(6),
							x -> x != primeiro && x != jogador && x.isAlive())
					.stream().min(java.util.Comparator.comparingDouble(x -> x.squaredDistanceTo(primeiro))).orElse(null);
		}
		// O raio em si é desenhado pela tela de cada um (RaiosNaTela); aqui só as partículas de onde ele bate
		RaioPayload aviso = new RaioPayload(jogador.getId(), e.ordinal(), (float) fim.distanceTo(jogador.getEyePos()),
				segundo == null ? -1 : acerto.getEntity().getId(), segundo == null ? -1 : segundo.getId());
		if (jogador instanceof net.minecraft.server.network.ServerPlayerEntity sj) {
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(sj, aviso);
			for (var outro : net.fabricmc.fabric.api.networking.v1.PlayerLookup.tracking(sj)) {
				if (outro != sj) net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(outro, aviso);
			}
		}
		mundo.spawnParticles(particula(e), fim.x, fim.y, fim.z, 3, 0.08, 0.08, 0.08, 0.02);
		if (!pulso) return;

		if (e == Elemento.FOGO) som(mundo, jogador, SoundEvents.BLOCK_FIRE_AMBIENT, 0.8f, 1.5f);
		if (fim.distanceTo(jogador.getEyePos()) < ALCANCE_RAIO - 0.01) {
			if (e == Elemento.FOGO) Reacoes.raioDeFogo(mundo, jogador, fim, 0.2f);
			else Reacoes.reagir(mundo, jogador, e, fim, 1.5, 1);
		}
		if (acerto == null || !(acerto.getEntity() instanceof LivingEntity alvo)) return;
		aplicarRaio(mundo, jogador, e, a, alvo);
		if (segundo != null) aplicarRaio(mundo, jogador, e, a, segundo);
	}

	/** O que um pulso do raio faz no alvo. */
	private static void aplicarRaio(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, LivingEntity alvo) {
		float dano = dano(a, e);
		Vec3d direcao = jogador.getRotationVec(1f);
		switch (e) {
			case FOGO -> {
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.25f);
				alvo.setOnFireFor(2 * duracao(a));
			}
			case AGUA -> {   // Corrente: puxa o alvo até você
				alvo.extinguish();   // controle, sem dano
				Vec3d puxar = jogador.getPos().subtract(alvo.getPos()).normalize().multiply(0.45);
				alvo.addVelocity(puxar.x, 0.08, puxar.z);
				alvo.velocityModified = true;
			}
			case AR -> {     // Vendaval: empurra sem parar
				alvo.addVelocity(direcao.x * 0.55, 0.12, direcao.z * 0.55);
				alvo.velocityModified = true;
			}
			case TERRA -> {   // Areia: lento e cego
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.1f);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 1), jogador);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 40, 0), jogador);
			}
			case TROVAO -> {  // Corrente Elétrica: passa para até 2 vizinhos
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.2f);
				LivingEntity de = alvo;
				java.util.Set<LivingEntity> ja = new java.util.HashSet<>(java.util.List.of(alvo, jogador));
				for (int i = 0; i < 2; i++) {
					LivingEntity origem = de;
					LivingEntity prox = mundo.getEntitiesByClass(LivingEntity.class, origem.getBoundingBox().expand(4),
									x -> !ja.contains(x) && x.isAlive() && !(x instanceof PlayerEntity))
							.stream().min(java.util.Comparator.comparingDouble(x -> x.squaredDistanceTo(origem))).orElse(null);
					if (prox == null) break;
					ja.add(prox);
					ProjetilMagicoEntity.faiscas(mundo, origem.getPos().add(0, origem.getHeight() / 2, 0), prox.getPos().add(0, prox.getHeight() / 2, 0));
					prox.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.15f);
					de = prox;
				}
			}
			case GELO -> {    // Sopro Gélido: congela aos poucos
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.1f);
				alvo.setFrozenTicks(Math.min(alvo.getFrozenTicks() + 25, 300));
				int nivel = Math.min(4, alvo.getFrozenTicks() / 60);
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, nivel), jogador);
			}
			case NATUREZA -> {   // Fotossíntese: cura o alvo
				alvo.heal(0.6f * a.poder);
				mundo.spawnParticles(ParticleTypes.HAPPY_VILLAGER, alvo.getX(), alvo.getBodyY(0.7), alvo.getZ(), 3, 0.3, 0.3, 0.3, 0);
			}
			case LUZ -> {     // Raio Solar: queima mortos-vivos
				boolean morto = alvo.getType().isIn(net.minecraft.registry.tag.EntityTypeTags.UNDEAD);
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * (morto ? 0.4f : 0.1f));
				if (morto) alvo.setOnFireFor(2);
			}
			case VAZIO -> {   // Desintegrar: dano alto
				alvo.damage(mundo.getDamageSources().indirectMagic(jogador, jogador), dano * 0.35f);
				mundo.spawnParticles(ParticleTypes.REVERSE_PORTAL, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(), 6, 0.3, 0.4, 0.3, 0.05);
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

	// ---------- Invocação (onde a mira aponta; agachado, aos seus pés) ----------

	public static void invocacao(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, boolean aosPes, java.util.List<Modificador> mods) {
		Vec3d pos = aosPes ? jogador.getPos() : pontoMirado(jogador, 16, e);
		if (mods.contains(Modificador.DIVIDIR)) {   // duas invocações, uma de cada lado
			Vec3d lado = ladoDe(jogador).multiply(e == Elemento.TERRA ? 3 : 4);
			invocar(mundo, jogador, e, a, noChao(mundo, pos.add(lado), e));
			invocar(mundo, jogador, e, a, noChao(mundo, pos.subtract(lado), e));
		} else {
			invocar(mundo, jogador, e, a, pos);
		}
	}

	private static void invocar(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a, Vec3d pos) {
		if (e == Elemento.NECROMANCIA) {   // Servos: ficam até morrer
			// a duração vira vida: Extend dobra a vida dos servos (20 → 40)
			Servos.levantar(mundo, pos, jogador, Math.round(20 * Math.max(1f, duracao(a))));
			return;
		}
		int vida = Math.round((e == Elemento.VAZIO || e == Elemento.FOGO ? 160 : 400) * duracao(a));
		InvocacaoEntity inv = new InvocacaoEntity(mundo, pos, jogador, e, dano(a, e), vida);
		mundo.spawnEntity(inv);
		inv.aoSurgir(jogador.getHorizontalFacing());
		mundo.spawnParticles(ParticleTypes.ENCHANT, pos.x, pos.y + 1, pos.z, 40, 0.5, 0.8, 0.5, 0.8);
	}

	// ---------- Pessoal (sempre em você) ----------

	public static void pessoal(ServerWorld mundo, PlayerEntity jogador, Elemento e, Atributos a) {
		float dur = duracao(a);
		int s = Math.round(20 * dur);   // ticks por "segundo de feitiço"
		switch (e) {
			case FOGO -> {
				efeito(jogador, StatusEffects.FIRE_RESISTANCE, 30 * s, 0);
				efeito(jogador, ModEfeitos.MANTO_DE_CHAMAS, 30 * s, 0);
			}
			case AGUA -> {
				jogador.extinguish();
				efeito(jogador, StatusEffects.WATER_BREATHING, 60 * s, 0);
				efeito(jogador, StatusEffects.DOLPHINS_GRACE, 60 * s, 0);
			}
			case AR -> {   // Impulso
				Vec3d olhar = jogador.getRotationVec(1f);
				jogador.setVelocity(olhar.x * 1.8, Math.max(0.35, olhar.y * 1.2 + 0.2), olhar.z * 1.8);
				jogador.velocityModified = true;
				jogador.fallDistance = 0;
				efeito(jogador, StatusEffects.SLOW_FALLING, 30, 0);
				mundo.spawnParticles(ParticleTypes.GUST, jogador.getX(), jogador.getY() + 0.5, jogador.getZ(), 2, 0.2, 0.2, 0.2, 0);
			}
			case NECROMANCIA -> efeito(jogador, ModEfeitos.VAMPIRISMO, 20 * s, 0);
			case TERRA -> {
				efeito(jogador, StatusEffects.RESISTANCE, 20 * s, 0);
				efeito(jogador, ModEfeitos.PELE_DE_PEDRA, 20 * s, 0);
			}
			case TROVAO -> {
				efeito(jogador, StatusEffects.SPEED, 20 * s, 1);
				efeito(jogador, StatusEffects.HASTE, 20 * s, 1);
			}
			case GELO -> {
				efeito(jogador, StatusEffects.ABSORPTION, 30 * s, 1);
				efeito(jogador, ModEfeitos.ARMADURA_DE_GELO, 30 * s, 0);
			}
			case NATUREZA -> efeito(jogador, StatusEffects.REGENERATION, 10 * s, 1);
			case LUZ -> {   // Purificar
				java.util.List<net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect>> ruins =
						jogador.getStatusEffects().stream().map(StatusEffectInstance::getEffectType)
								.filter(t -> !t.value().isBeneficial()).toList();
				ruins.forEach(jogador::removeStatusEffect);
				jogador.extinguish();
				jogador.setFrozenTicks(0);
				jogador.heal(4f * a.poder);
			}
			case VAZIO -> {   // Passo do Vazio
				Vec3d antes = jogador.getPos();
				Vec3d destino = pontoMirado(jogador, 24).subtract(jogador.getRotationVec(1f).multiply(0.5));
				jogador.requestTeleport(destino.x, destino.y, destino.z);
				jogador.fallDistance = 0;
				mundo.spawnParticles(ParticleTypes.PORTAL, antes.x, antes.y + 1, antes.z, 40, 0.3, 0.6, 0.3, 0.3);
				som(mundo, jogador, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.2f);
			}
			default -> { }
		}
		mundo.spawnParticles(particula(e), jogador.getX(), jogador.getBodyY(0.5), jogador.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
	}

	private static void efeito(LivingEntity alvo, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> tipo, int ticks, int nivel) {
		alvo.addStatusEffect(new StatusEffectInstance(tipo, ticks, nivel));
	}

	/** Raio só de enfeite (o dano é dado à parte, sem incendiar nada). */
	private static void raioCaindo(ServerWorld mundo, Vec3d pos) {
		net.minecraft.entity.LightningEntity raio = net.minecraft.entity.EntityType.LIGHTNING_BOLT.create(mundo);
		if (raio == null) return;
		raio.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
		raio.setCosmetic(true);
		mundo.spawnEntity(raio);
	}

	// ---------- Ajudantes ----------

	public static void somDeConjurar(ServerWorld mundo, PlayerEntity jogador, Elemento e) {
		SoundEvent s = switch (e) {
			case FOGO -> SoundEvents.ENTITY_BLAZE_SHOOT;
			case AGUA -> SoundEvents.ENTITY_GENERIC_SPLASH;
			case AR -> SoundEvents.ENTITY_PHANTOM_FLAP;
			case NECROMANCIA -> SoundEvents.ENTITY_SKELETON_SHOOT;
			case TERRA -> SoundEvents.BLOCK_STONE_HIT;
			case TROVAO -> SoundEvents.BLOCK_COPPER_BULB_TURN_ON;
			case GELO -> SoundEvents.BLOCK_POWDER_SNOW_BREAK;
			case NATUREZA -> SoundEvents.BLOCK_AZALEA_LEAVES_BREAK;
			case LUZ -> SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE;
			case VAZIO -> SoundEvents.ENTITY_ENDERMAN_AMBIENT;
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
			case TERRA -> ParticleTypes.ASH;
			case TROVAO -> ParticleTypes.ELECTRIC_SPARK;
			case GELO -> ParticleTypes.SNOWFLAKE;
			case NATUREZA -> new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.ROOTED_DIRT.getDefaultState());
			case LUZ -> ParticleTypes.END_ROD;
			case VAZIO -> ParticleTypes.REVERSE_PORTAL;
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
		return fimDoRaio(jogador, alcance, RaycastContext.FluidHandling.NONE);
	}

	private static Vec3d fimDoRaio(PlayerEntity jogador, double alcance, RaycastContext.FluidHandling liquidos) {
		Vec3d olho = jogador.getEyePos();
		Vec3d longe = olho.add(jogador.getRotationVec(1f).multiply(alcance));
		HitResult bloco = jogador.getWorld().raycast(new RaycastContext(olho, longe,
				RaycastContext.ShapeType.COLLIDER, liquidos, jogador));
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
