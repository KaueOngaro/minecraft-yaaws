package com.magia.entity;

import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

/**
 * Nuvem de bafo do dragão (núcleo de Ender Dragon).
 * Diferente da nuvem normal (que usa Dano Instantâneo e por isso CURA mortos-vivos),
 * esta causa dano mágico direto em qualquer mob, a cada meio segundo, e não machuca quem conjurou.
 */
public class NuvemDoDragaoEntity extends AreaEffectCloudEntity {
	private static final int INTERVALO = 10;  // ticks entre cada dano (10 = meio segundo)
	private float danoPorPulso = 3f;
	private int segundosVeneno = 0;   // Névoa Pútrida: envenena quem fica dentro

	public NuvemDoDragaoEntity(EntityType<? extends NuvemDoDragaoEntity> tipo, World world) {
		super(tipo, world);
		setParticleType(ParticleTypes.DRAGON_BREATH);
		setWaitTime(0);
	}

	public NuvemDoDragaoEntity(World world, double x, double y, double z, LivingEntity dono, float danoPorPulso) {
		this(ModEntities.NUVEM_DO_DRAGAO, world);
		setPosition(x, y, z);
		setOwner(dono);
		this.danoPorPulso = danoPorPulso;
	}

	/** Névoa Pútrida (Necromancia × Área): nuvem verde que envenena, sem dano direto. */
	public static NuvemDoDragaoEntity nevoa(World world, double x, double y, double z, LivingEntity dono, int segundosVeneno) {
		NuvemDoDragaoEntity nuvem = new NuvemDoDragaoEntity(world, x, y, z, dono, 0f);
		nuvem.segundosVeneno = segundosVeneno;
		nuvem.setParticleType(ParticleTypes.SNEEZE);
		return nuvem;
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient() || age % INTERVALO != 0) return;

		float raio = getRadius();
		LivingEntity dono = getOwner();
		for (LivingEntity alvo : getWorld().getEntitiesByClass(LivingEntity.class,
				getBoundingBox().expand(0, 1, 0),
				e -> e != dono && e.isAlive() && e.squaredDistanceTo(getX(), e.getY(), getZ()) <= raio * raio)) {
			if (danoPorPulso > 0) alvo.damage(getDamageSources().indirectMagic(this, dono), danoPorPulso);
			if (segundosVeneno > 0) {
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, segundosVeneno * 20, 0), dono);
			}
		}
	}
}
