package com.magia.entity;

import com.magia.Elemento;
import com.magia.essencia.Efeito;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

/**
 * Projéteis de Água, Ar e Necromancia (o de Fogo é a BolaDeFogoEntity).
 * - Água (Jato d'Água): empurra forte e apaga o fogo do alvo.
 * - Ar (Lâmina de Vento): muito rápido, corta.
 * - Necromancia (Seta de Ossos): atravessa até 3 inimigos e enfraquece.
 */
public class ProjetilMagicoEntity extends ThrownItemEntity {
	private static final TrackedData<Integer> ELEMENTO =
			DataTracker.registerData(ProjetilMagicoEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int VIDA_MAXIMA = 80;

	private float dano = 5f;
	private float multDuracao = 1f;
	private Efeito efeito = null;
	private int atravessar = 0;
	private final Set<Integer> atingidos = new HashSet<>();

	public ProjetilMagicoEntity(EntityType<? extends ProjetilMagicoEntity> tipo, World world) {
		super(tipo, world);
	}

	public ProjetilMagicoEntity(World world, LivingEntity dono, Elemento elemento) {
		super(ModEntities.PROJETIL_MAGICO, dono, world);
		dataTracker.set(ELEMENTO, elemento.ordinal());
		setItem(new ItemStack(aparencia(elemento)));
		if (elemento == Elemento.NECROMANCIA) atravessar = 3;
	}

	public void configurar(float dano, float multDuracao, Efeito efeito) {
		this.dano = dano;
		this.multDuracao = multDuracao;
		this.efeito = efeito;
	}

	public Elemento elemento() {
		return Elemento.values()[dataTracker.get(ELEMENTO)];
	}

	private static Item aparencia(Elemento e) {
		return switch (e) {
			case AGUA -> Items.HEART_OF_THE_SEA;
			case AR -> Items.WIND_CHARGE;
			case NECROMANCIA -> Items.BONE;
			default -> Items.FIRE_CHARGE;
		};
	}

	@Override
	protected void initDataTracker(DataTracker.Builder construtor) {
		super.initDataTracker(construtor);
		construtor.add(ELEMENTO, Elemento.AGUA.ordinal());
	}

	@Override
	protected Item getDefaultItem() {
		return Items.HEART_OF_THE_SEA;
	}

	@Override
	protected double getGravity() {
		return elemento() == Elemento.AGUA ? 0.01 : 0.0;
	}

	@Override
	public void tick() {
		super.tick();
		World world = getWorld();
		if (world.isClient()) {
			switch (elemento()) {
				case AGUA -> {
					world.addParticle(ParticleTypes.SPLASH, getX(), getY(), getZ(), 0, 0, 0);
					world.addParticle(ParticleTypes.DRIPPING_WATER, getX(), getY(), getZ(), 0, 0, 0);
				}
				case AR -> world.addParticle(ParticleTypes.CLOUD, getX(), getY(), getZ(), 0, 0, 0);
				case NECROMANCIA -> {
					world.addParticle(ParticleTypes.SOUL, getX(), getY(), getZ(), 0, 0.01, 0);
					world.addParticle(ParticleTypes.ASH, getX(), getY(), getZ(), 0, 0, 0);
				}
				default -> { }
			}
		} else if (age > VIDA_MAXIMA) {
			discard();
		}
	}

	@Override
	protected boolean canHit(Entity alvo) {
		return super.canHit(alvo) && !atingidos.contains(alvo.getId());
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		super.onEntityHit(hit);
		Entity alvo = hit.getEntity();
		atingidos.add(alvo.getId());
		float danoFinal = dano * BolaDeFogoEntity.multiplicadorDoNucleo(efeito, random);
		if (danoFinal > 0) alvo.damage(getDamageSources().thrown(this, getOwner()), danoFinal);
		Vec3d direcao = getVelocity().normalize();

		switch (elemento()) {
			case AGUA -> {
				alvo.extinguish();
				alvo.addVelocity(direcao.x * 1.2, 0.35, direcao.z * 1.2);
				alvo.velocityModified = true;
			}
			case AR -> {
				alvo.addVelocity(direcao.x * 0.4, 0.15, direcao.z * 0.4);
				alvo.velocityModified = true;
			}
			case NECROMANCIA -> {
				if (alvo instanceof LivingEntity vivo) {
					vivo.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,
							Math.round(100 * multDuracao), 0), getOwner());
				}
			}
			default -> { }
		}
		BolaDeFogoEntity.aplicarNucleo(this, alvo, efeito, multDuracao);
	}

	@Override
	protected void onCollision(HitResult hit) {
		super.onCollision(hit);
		if (getWorld().isClient()) return;
		boolean continua = hit.getType() == HitResult.Type.ENTITY && atravessar-- > 1;
		if (continua) return;
		impacto();
		discard();
	}

	private void impacto() {
		if (!(getWorld() instanceof ServerWorld mundo)) return;
		switch (elemento()) {
			case AGUA -> {
				mundo.spawnParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 30, 0.4, 0.3, 0.4, 0.1);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 0.8f, 1.2f);
				apagarFogo(mundo, getBlockPos(), 1);
			}
			case AR -> {
				mundo.spawnParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 12, 0.3, 0.3, 0.3, 0.05);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.8f, 1.5f);
			}
			case NECROMANCIA -> {
				mundo.spawnParticles(ParticleTypes.SOUL, getX(), getY(), getZ(), 8, 0.2, 0.2, 0.2, 0.03);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_SKELETON_HURT, SoundCategory.PLAYERS, 0.7f, 0.8f);
			}
			default -> { }
		}
	}

	/** Apaga o fogo dos blocos em volta. */
	public static void apagarFogo(World world, BlockPos centro, int raio) {
		for (BlockPos pos : BlockPos.iterate(centro.add(-raio, -raio, -raio), centro.add(raio, raio, raio))) {
			if (world.getBlockState(pos).getBlock() instanceof AbstractFireBlock) {
				world.removeBlock(pos, false);
			}
		}
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putInt("Elemento", dataTracker.get(ELEMENTO));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		dataTracker.set(ELEMENTO, nbt.getInt("Elemento"));
	}
}
