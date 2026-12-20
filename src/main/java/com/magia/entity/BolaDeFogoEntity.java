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

		if (getWorld() instanceof ServerWorld mundo) {
			if (critico) {
				mundo.spawnParticles(ParticleTypes.CRIT, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(),
						15, 0.3, 0.3, 0.3, 0.3);
				mundo.playSound(null, alvo.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
						SoundCategory.PLAYERS, 1f, 1f);
			}
			if (efeito == Efeito.EMPURRAO) {
				Vec3d empurrao = getVelocity().normalize().multiply(1.6);
				alvo.addVelocity(empurrao.x, 0.5, empurrao.z);
				alvo.velocityModified = true;
			}
		}

		if (alvo instanceof LivingEntity vivo && efeito != null) {
			switch (efeito) {
				case CEGAR -> aplicar(vivo, StatusEffects.BLINDNESS, 3, 0);
				case BRILHO -> aplicar(vivo, StatusEffects.GLOWING, 10, 0);
				case LEVITAR -> aplicar(vivo, StatusEffects.LEVITATION, 2, 0);
				case WITHER -> aplicar(vivo, StatusEffects.WITHER, 4, 0);
				case WITHER_FORTE -> aplicar(vivo, StatusEffects.WITHER, 5, 1);
				case VENENO -> aplicar(vivo, StatusEffects.POISON, 4, 0);
				case FOME -> aplicar(vivo, StatusEffects.HUNGER, 8, 1);
				case ECO_SONICO -> aplicar(vivo, StatusEffects.DARKNESS, 5, 0);
				default -> { }
			}
		}
	}

	private void aplicar(LivingEntity alvo, RegistryEntry<StatusEffect> efeitoStatus, float segundos, int nivel) {
		int ticks = Math.round(segundos * 20 * multiplicadorDuracao());
		alvo.addStatusEffect(new StatusEffectInstance(efeitoStatus, ticks, nivel), getOwner());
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
