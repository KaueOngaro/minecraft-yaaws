package com.magia.entity;

import com.magia.essencia.Efeito;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Fogo × Projétil: uma bola de fogo que voa reto, deixa um rastro de chamas
 * e explode ao acertar algo, incendiando o alvo. Não destrói blocos.
 * O núcleo (essência) da varinha pode mudar o comportamento dela.
 */
public class BolaDeFogoEntity extends ThrownItemEntity {
	private static final int VIDA_MAXIMA = 100;         // some depois de 5 segundos

	// Valores padrão; a varinha muda estes números conforme os atributos dela
	private float dano = 6.0f;                          // 3 corações
	private float segundosQueimando = 5f;
	private float forcaExplosao = 1.2f;
	private Efeito efeito = null;                       // efeito do núcleo (null = nenhum)
	private int quiques = 0;
	private int ricochetes = 0;
	private final java.util.Set<Integer> atingidos = new java.util.HashSet<>();

	public BolaDeFogoEntity(EntityType<? extends BolaDeFogoEntity> tipo, World world) {
		super(tipo, world);
	}

	public BolaDeFogoEntity(World world, LivingEntity dono) {
		super(ModEntities.BOLA_DE_FOGO, dono, world);
	}

	/** Ajusta a bola de fogo de acordo com a varinha que a lançou. */
	public void configurar(float dano, float segundosQueimando, float forcaExplosao, Efeito efeito) {
		this.dano = dano;
		this.segundosQueimando = segundosQueimando;
		this.forcaExplosao = forcaExplosao;
		this.efeito = efeito;
		if (efeito == Efeito.EXPLOSAO_MAIOR) this.forcaExplosao *= 1.3f;
		if (efeito == Efeito.QUICAR || efeito == Efeito.QUICAR_E_CHAMAS) this.quiques = 1;
	}

	/** Ricochetear: depois de explodir num alvo, a bola segue para o próximo. */
	public void ricochetes(int n) {
		this.ricochetes = n;
	}

	@Override
	protected boolean canHit(Entity alvo) {
		return super.canHit(alvo) && !atingidos.contains(alvo.getId());
	}

	/** Multiplicador de duração (madeiras como Carmesim aumentam). */
	private float multiplicadorDuracao() {
		return segundosQueimando / 5f;
	}

	/** Aparência: usa o visual da Carga de Fogo. */
	@Override
	protected Item getDefaultItem() {
		return Items.FIRE_CHARGE;
	}

	/** Sem gravidade: voa em linha reta. */
	@Override
	protected double getGravity() {
		return 0.0;
	}

	@Override
	public void tick() {
		Vec3d antes = getPos();
		super.tick();
		World world = getWorld();
		if (world.isClient()) {
			// Rastro de chamas e fumaça
			for (int i = 0; i < 2; i++) {
				world.addParticle(ParticleTypes.FLAME,
						getX() + (random.nextDouble() - 0.5) * 0.3,
						getY() + (random.nextDouble() - 0.5) * 0.3,
						getZ() + (random.nextDouble() - 0.5) * 0.3,
						0, 0, 0);
			}
			world.addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
		} else if (age > VIDA_MAXIMA) {
			discard();
		} else if (!isRemoved()) {
			Vec3d agua = com.magia.feitico.Reacoes.superficieCruzada(this, antes);
			if (agua != null) {   // a água apaga a bola de fogo
				((ServerWorld) world).spawnParticles(ParticleTypes.CLOUD, agua.x, agua.y + 0.2, agua.z, 20, 0.3, 0.2, 0.3, 0.04);
				world.playSound(null, agua.x, agua.y, agua.z, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.8f, 1f);
				discard();
			}
		}
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		super.onEntityHit(hit);
		Entity alvo = hit.getEntity();

		float danoFinal = dano;
		if (efeito == Efeito.ECO_SONICO) danoFinal *= 1.5f;
		boolean critico = efeito == Efeito.CRITICO && random.nextFloat() < 0.2f;
		if (critico) danoFinal *= 2f;

		alvo.damage(getDamageSources().thrown(this, getOwner()), danoFinal);
		alvo.setOnFireFor(segundosQueimando);

		if (critico && getWorld() instanceof ServerWorld mundo) {
			mundo.spawnParticles(ParticleTypes.CRIT, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(),
					15, 0.3, 0.3, 0.3, 0.3);
			mundo.playSound(null, alvo.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
					SoundCategory.PLAYERS, 1f, 1f);
		}
		aplicarNucleo(this, alvo, efeito, multiplicadorDuracao());
	}

	/** Efeitos do núcleo da varinha ao acertar (usado por todos os projéteis mágicos). */
	public static void aplicarNucleo(net.minecraft.entity.projectile.ProjectileEntity projetil, Entity alvo, Efeito efeito, float multDuracao) {
		if (efeito == null) return;
		if (efeito == Efeito.EMPURRAO && !projetil.getWorld().isClient()) {
			Vec3d empurrao = projetil.getVelocity().normalize().multiply(1.6);
			alvo.addVelocity(empurrao.x, 0.5, empurrao.z);
			alvo.velocityModified = true;
		}
		if (alvo instanceof LivingEntity vivo) {
			switch (efeito) {
				case CEGAR -> aplicar(projetil, vivo, StatusEffects.BLINDNESS, 3 * multDuracao, 0);
				case BRILHO -> aplicar(projetil, vivo, StatusEffects.GLOWING, 10 * multDuracao, 0);
				case LEVITAR -> aplicar(projetil, vivo, StatusEffects.LEVITATION, 2 * multDuracao, 0);
				case WITHER -> aplicar(projetil, vivo, StatusEffects.WITHER, 4 * multDuracao, 0);
				case WITHER_FORTE -> aplicar(projetil, vivo, StatusEffects.WITHER, 5 * multDuracao, 1);
				case VENENO -> aplicar(projetil, vivo, StatusEffects.POISON, 4 * multDuracao, 0);
				case FOME -> aplicar(projetil, vivo, StatusEffects.HUNGER, 8 * multDuracao, 1);
				case ECO_SONICO -> aplicar(projetil, vivo, StatusEffects.DARKNESS, 5 * multDuracao, 0);
				default -> { }
			}
		}
	}

	/** Multiplicador de dano do núcleo (Coelho: crítico; Warden: eco sônico). */
	public static float multiplicadorDoNucleo(Efeito efeito, net.minecraft.util.math.random.Random random) {
		float m = efeito == Efeito.ECO_SONICO ? 1.5f : 1f;
		if (efeito == Efeito.CRITICO && random.nextFloat() < 0.2f) m *= 2f;
		return m;
	}

	private static void aplicar(net.minecraft.entity.projectile.ProjectileEntity projetil, LivingEntity alvo,
								RegistryEntry<StatusEffect> efeitoStatus, float segundos, int nivel) {
		alvo.addStatusEffect(new StatusEffectInstance(efeitoStatus, Math.round(segundos * 20), nivel), projetil.getOwner());
	}

	@Override
	protected void onCollision(HitResult hit) {
		if (hit.getType() == HitResult.Type.BLOCK) {
			if (efeito == Efeito.ATRAVESSAR) return;       // Phantom: passa direto pelos blocos
			if (quiques > 0) {                               // Slime: quica antes de explodir
				quicar((BlockHitResult) hit);
				return;
			}
		}
		super.onCollision(hit);
		if (!getWorld().isClient()) {
			explodir();
			com.magia.feitico.Reacoes.reagir((ServerWorld) getWorld(), getOwner(), com.magia.Elemento.FOGO, hit.getPos(), 1.6, 0.5f);
			if (hit.getType() == HitResult.Type.ENTITY && ricochetes > 0) {
				Entity atingido = ((net.minecraft.util.hit.EntityHitResult) hit).getEntity();
				atingidos.add(atingido.getId());
				LivingEntity proximo = ProjetilMagicoEntity.proximoAlvo(getWorld(), atingido, getOwner(), atingidos, 8);
				if (proximo != null) {
					ricochetes--;
					ProjetilMagicoEntity.apontarPara(this, proximo);
					return;
				}
			}
			discard();
		}
	}

	private void quicar(BlockHitResult hit) {
		quiques--;
		Vec3d v = getVelocity();
		Direction.Axis eixo = hit.getSide().getAxis();
		Vec3d refletida = switch (eixo) {
			case X -> new Vec3d(-v.x, v.y, v.z);
			case Y -> new Vec3d(v.x, -v.y, v.z);
			case Z -> new Vec3d(v.x, v.y, -v.z);
		};
		setVelocity(refletida.multiply(0.85));
		if (!getWorld().isClient()) {
			getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_SLIME_JUMP, SoundCategory.PLAYERS, 1f, 1.2f);
		}
	}

	private void explodir() {
		World world = getWorld();
		// ExplosionSourceType.NONE = explosão que não quebra blocos
		world.createExplosion(this, getX(), getY(), getZ(), forcaExplosao, false, World.ExplosionSourceType.NONE);

		if (efeito == Efeito.CHAO_EM_CHAMAS || efeito == Efeito.QUICAR_E_CHAMAS) {
			incendiarChao(2);
		}
		if (efeito == Efeito.NUVEM) {
			// Dano por pulso = 25% do dano da bola de fogo, a cada meio segundo
			LivingEntity dono = getOwner() instanceof LivingEntity vivo ? vivo : null;
			NuvemDoDragaoEntity nuvem = new NuvemDoDragaoEntity(world, getX(), getY(), getZ(), dono, dano * 0.25f);
			nuvem.setRadius(2.5f);
			nuvem.setDuration(Math.round(100 * multiplicadorDuracao()));
			world.spawnEntity(nuvem);
		}
		if (efeito == Efeito.TELEPORTE && getOwner() instanceof ServerPlayerEntity dono && random.nextFloat() < 0.25f) {
			dono.requestTeleport(getX(), getY(), getZ());
			dono.onLanding();
			world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1f, 1f);
		}
	}

	/** Blaze: coloca fogo nos espaços vazios em volta do impacto. */
	private void incendiarChao(int raio) {
		World world = getWorld();
		BlockPos centro = getBlockPos();
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (dx * dx + dz * dz > raio * raio) continue;
				for (int dy = -1; dy <= 1; dy++) {
					BlockPos pos = centro.add(dx, dy, dz);
					if (random.nextFloat() < 0.6f && world.isAir(pos)
							&& AbstractFireBlock.canPlaceAt(world, pos, Direction.UP)) {
						world.setBlockState(pos, AbstractFireBlock.getState(world, pos));
					}
				}
			}
		}
	}
}
