package com.magia.entity;

import com.magia.Elemento;
import com.magia.essencia.Efeito;
import com.magia.feitico.Reacoes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.registry.tag.EntityTypeTags;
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
 * Projéteis de todos os elementos menos Fogo (o de Fogo é a BolaDeFogoEntity).
 * - Água (Jato d'Água): empurra forte e apaga o fogo do alvo.
 * - Ar (Lâmina de Vento): muito rápido, corta.
 * - Necromancia (Seta de Ossos): atravessa até 3 inimigos e enfraquece.
 * - Terra (Rocha): pesada, cai em arco.
 * - Trovão (Faísca): pula para mais 2 inimigos por perto.
 * - Gelo (Estilhaço): deixa lento e congela.
 * - Natureza (Espinho): envenena.
 * - Luz (Lança de Luz): dano dobrado em mortos-vivos.
 * - Vazio (Esfera do Vazio): teleporta o alvo para um lugar próximo aleatório.
 */
public class ProjetilMagicoEntity extends ThrownItemEntity {
	private static final TrackedData<Integer> ELEMENTO =
			DataTracker.registerData(ProjetilMagicoEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int VIDA_MAXIMA = 80;

	private float dano = 5f;
	private float multDuracao = 1f;
	private Efeito efeito = null;
	private int atravessar = 0;
	private int ricochetes = 0;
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

	/** Ricochetear: quantas vezes o projétil pula para outro alvo depois de acertar. */
	public void ricochetes(int n) {
		this.ricochetes = n;
	}

	/** O ser vivo mais perto de "de" que ainda não foi atingido (para ricochetes). */
	public static LivingEntity proximoAlvo(World world, Entity de, Entity dono, Set<Integer> atingidos, double raio) {
		return world.getEntitiesByClass(LivingEntity.class, de.getBoundingBox().expand(raio),
						e -> e != dono && e != de && e.isAlive() && !atingidos.contains(e.getId()) && !(e instanceof PlayerEntity))
				.stream().min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(de))).orElse(null);
	}

	/** Aponta o projétil para o alvo mantendo a velocidade. */
	public static void apontarPara(net.minecraft.entity.projectile.ProjectileEntity p, Entity alvo) {
		double velocidade = Math.max(1.0, p.getVelocity().length());
		Vec3d dir = alvo.getPos().add(0, alvo.getHeight() / 2, 0).subtract(p.getPos()).normalize();
		p.setVelocity(dir.multiply(velocidade));
		p.velocityModified = true;
	}

	public Elemento elemento() {
		return Elemento.values()[dataTracker.get(ELEMENTO)];
	}

	private static Item aparencia(Elemento e) {
		return switch (e) {
			case AGUA -> Items.HEART_OF_THE_SEA;
			case AR -> Items.WIND_CHARGE;
			case NECROMANCIA -> Items.BONE;
			case TERRA -> Items.COBBLESTONE;
			case TROVAO -> Items.GOLD_NUGGET;
			case GELO -> Items.SNOWBALL;
			case NATUREZA -> Items.SWEET_BERRIES;
			case LUZ -> Items.GLOWSTONE_DUST;
			case VAZIO -> Items.ENDER_PEARL;
			case ARCANO -> Items.AMETHYST_SHARD;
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
		return switch (elemento()) {
			case AGUA -> 0.01;
			case TERRA -> 0.04;   // rocha: cai em arco
			default -> 0.0;
		};
	}

	@Override
	public void tick() {
		Vec3d antes = getPos();
		super.tick();
		World world = getWorld();
		if (world.isClient()) {
			switch (elemento()) {
				case AGUA -> {
					world.addParticle(ParticleTypes.SPLASH, getX(), getY(), getZ(), 0, 0, 0);
					world.addParticle(ParticleTypes.DRIPPING_WATER, getX(), getY(), getZ(), 0, 0, 0);
				}
				case AR -> {   // poucas nuvens, para não esconder a lâmina
					world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.88f, 0.97f, 0.97f), 0.7f), getX(), getY(), getZ(), 0, 0, 0);
					if (random.nextInt(4) == 0) world.addParticle(ParticleTypes.CLOUD, getX(), getY(), getZ(), 0, 0, 0);
				}
				case NECROMANCIA -> {
					world.addParticle(ParticleTypes.SOUL, getX(), getY(), getZ(), 0, 0.01, 0);
					world.addParticle(ParticleTypes.ASH, getX(), getY(), getZ(), 0, 0, 0);
				}
				case TERRA -> world.addParticle(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,
						(random.nextInt(3) == 0 ? net.minecraft.block.Blocks.MOSS_BLOCK : net.minecraft.block.Blocks.COBBLESTONE).getDefaultState()),
						getX(), getY(), getZ(), 0, 0, 0);
				case TROVAO -> world.addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
				case GELO -> world.addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
				case NATUREZA -> {   // espinho: lasquinhas verdes e marrons caindo
					world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.28f, 0.5f, 0.16f), 0.6f), getX(), getY(), getZ(), 0, 0, 0);
					if (random.nextInt(3) == 0) world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.4f, 0.26f, 0.12f), 0.5f), getX(), getY(), getZ(), 0, -0.02, 0);
				}
				case ARCANO -> {   // mana: rastro azul brilhante
					world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.35f, 0.9f, 1f), 0.9f), getX(), getY(), getZ(), 0, 0, 0);
					if (random.nextInt(2) == 0) world.addParticle(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 0, 0, 0);
				}
				case LUZ -> {   // poeira dourada
					world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(1f, 0.85f, 0.35f), 0.9f), getX(), getY(), getZ(), 0, 0, 0);
					if (random.nextInt(3) == 0) world.addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
				}
				case VAZIO -> {
					world.addParticle(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 0, 0, 0);
					world.addParticle(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.12f, 0.04f, 0.2f), 1f), getX(), getY(), getZ(), 0, 0, 0);
				}
				default -> { }
			}
		} else if (age > VIDA_MAXIMA) {
			discard();
		} else if (elemento() == Elemento.GELO && !isRemoved()) {
			Vec3d agua = Reacoes.superficieCruzada(this, antes);
			if (agua != null) {   // o gelo para na superfície e a congela
				setPosition(agua);
				reagir(agua);
				impacto();
				discard();
			}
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
		if (elemento() == Elemento.LUZ && alvo instanceof LivingEntity v && v.getType().isIn(EntityTypeTags.UNDEAD)) {
			danoFinal *= 2;
		}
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
			case TERRA -> {
				alvo.addVelocity(direcao.x * 0.5, 0.2, direcao.z * 0.5);
				alvo.velocityModified = true;
			}
			case TROVAO -> {
				if (getWorld() instanceof ServerWorld mundo) saltar(mundo, alvo, danoFinal * 0.6f);
			}
			case GELO -> {
				if (alvo instanceof LivingEntity vivo) {
					vivo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,
							Math.round(80 * multDuracao), 1), getOwner());
					vivo.setFrozenTicks(Math.max(vivo.getFrozenTicks(), 160));
				}
			}
			case NATUREZA -> {
				if (alvo instanceof LivingEntity vivo) {
					vivo.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON,
							Math.round(100 * multDuracao), 1), getOwner());
				}
			}
			case VAZIO -> {
				if (alvo instanceof LivingEntity vivo) teleportarAoAcaso(vivo, 8);
			}
			default -> { }
		}
		BolaDeFogoEntity.aplicarNucleo(this, alvo, efeito, multDuracao);
	}

	@Override
	protected void onCollision(HitResult hit) {
		super.onCollision(hit);
		if (getWorld().isClient()) return;
		reagir(hit.getPos());
		boolean continua = hit.getType() == HitResult.Type.ENTITY && atravessar-- > 1;
		if (continua) return;
		if (hit.getType() == HitResult.Type.ENTITY && ricochetes > 0) {
			Entity atingido = ((EntityHitResult) hit).getEntity();
			LivingEntity proximo = proximoAlvo(getWorld(), atingido, getOwner(), atingidos, 8);
			if (proximo != null) {
				ricochetes--;
				impacto();
				apontarPara(this, proximo);
				getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_SLIME_JUMP, SoundCategory.PLAYERS, 0.8f, 1.5f);
				return;
			}
		}
		impacto();
		discard();
	}

	private void reagir(Vec3d onde) {
		if (getWorld() instanceof ServerWorld mundo) Reacoes.reagir(mundo, getOwner(), elemento(), onde, 2, 1);
	}

	private void impacto() {
		if (!(getWorld() instanceof ServerWorld mundo)) return;
		switch (elemento()) {
			case AGUA -> {
				mundo.spawnParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 30, 0.4, 0.3, 0.4, 0.1);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 0.8f, 1.2f);
			}
			case AR -> {
				mundo.spawnParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 8, 0.3, 0.3, 0.3, 0.05);
				mundo.spawnParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY(), getZ(), 2, 0.2, 0.2, 0.2, 0);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.8f, 1.5f);
			}
			case NECROMANCIA -> {
				mundo.spawnParticles(ParticleTypes.SOUL, getX(), getY(), getZ(), 8, 0.2, 0.2, 0.2, 0.03);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_SKELETON_HURT, SoundCategory.PLAYERS, 0.7f, 0.8f);
			}
			case TERRA -> {
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,
						net.minecraft.block.Blocks.COBBLESTONE.getDefaultState()), getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.1);
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.MOSS_BLOCK.getDefaultState()), getX(), getY(), getZ(), 8, 0.3, 0.3, 0.3, 0.1);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_STONE_BREAK, SoundCategory.PLAYERS, 1f, 0.7f);
			}
			case TROVAO -> {
				mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.3);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_COPPER_BULB_TURN_ON, SoundCategory.PLAYERS, 1f, 1.4f);
			}
			case GELO -> {
				mundo.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.05);
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.BLUE_ICE.getDefaultState()), getX(), getY(), getZ(), 18, 0.2, 0.2, 0.2, 0.1);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.8f, 1.5f);
			}
			case NATUREZA -> {
				mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.OAK_LEAVES.getDefaultState()),
						getX(), getY(), getZ(), 14, 0.2, 0.2, 0.2, 0.1);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_SWEET_BERRY_BUSH_BREAK, SoundCategory.PLAYERS, 1f, 1f);
			}
			case ARCANO -> {
				mundo.spawnParticles(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.35f, 0.9f, 1f), 1.2f),
						getX(), getY(), getZ(), 16, 0.25, 0.25, 0.25, 0.05);
				mundo.spawnParticles(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 20, 0.2, 0.2, 0.2, 0.6);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.PLAYERS, 1f, 1.4f);
			}
			case LUZ -> {
				mundo.spawnParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 15, 0.2, 0.2, 0.2, 0.1);
				mundo.spawnParticles(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(1f, 0.85f, 0.35f), 1.2f), getX(), getY(), getZ(), 16, 0.3, 0.3, 0.3, 0.05);
				mundo.playSound(null, getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1f, 1.6f);
			}
			case VAZIO -> {
				mundo.spawnParticles(ParticleTypes.PORTAL, getX(), getY(), getZ(), 30, 0.3, 0.3, 0.3, 0.5);
				mundo.spawnParticles(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.12f, 0.04f, 0.2f), 1.4f), getX(), getY(), getZ(), 14, 0.25, 0.25, 0.25, 0.05);
				mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.6f, 0.6f);
			}
			default -> { }
		}
	}

	/** Trovão: a faísca pula do primeiro alvo para até 2 inimigos perto dele. */
	private void saltar(ServerWorld mundo, Entity primeiro, float danoSalto) {
		Entity atual = primeiro;
		for (int i = 0; i < 2; i++) {
			Entity de = atual;
			LivingEntity proximo = mundo.getEntitiesByClass(LivingEntity.class, de.getBoundingBox().expand(5),
							e -> e != getOwner() && e.isAlive() && !atingidos.contains(e.getId()) && !(e instanceof PlayerEntity))
					.stream().min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(de))).orElse(null);
			if (proximo == null) return;
			atingidos.add(proximo.getId());
			faiscas(mundo, de.getPos().add(0, de.getHeight() / 2, 0), proximo.getPos().add(0, proximo.getHeight() / 2, 0));
			if (danoSalto > 0) proximo.damage(getDamageSources().indirectMagic(this, getOwner()), danoSalto);
			atual = proximo;
		}
	}

	/** Linha de faíscas entre dois pontos. */
	public static void faiscas(ServerWorld mundo, Vec3d de, Vec3d ate) {
		Vec3d d = ate.subtract(de);
		int n = (int) Math.max(1, d.length() / 0.3);
		for (int i = 0; i <= n; i++) {
			Vec3d p = de.add(d.multiply((double) i / n));
			mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
		}
		mundo.playSound(null, ate.x, ate.y, ate.z, SoundEvents.BLOCK_COPPER_BULB_TURN_ON, SoundCategory.PLAYERS, 0.8f, 1.6f);
	}

	/** Vazio: leva o alvo para um lugar seguro até "raio" blocos de distância (como a fruta do coro). */
	public static void teleportarAoAcaso(LivingEntity alvo, double raio) {
		World w = alvo.getWorld();
		double x0 = alvo.getX(), y0 = alvo.getY(), z0 = alvo.getZ();
		for (int i = 0; i < 16; i++) {
			double x = x0 + (alvo.getRandom().nextDouble() - 0.5) * 2 * raio;
			double y = Math.max(w.getBottomY(), Math.min(w.getTopY() - 1, y0 + alvo.getRandom().nextInt(9) - 4));
			double z = z0 + (alvo.getRandom().nextDouble() - 0.5) * 2 * raio;
			if (alvo.hasVehicle()) alvo.stopRiding();
			if (alvo.teleport(x, y, z, true)) {
				if (w instanceof ServerWorld mundo) {
					mundo.spawnParticles(ParticleTypes.PORTAL, x0, y0 + 1, z0, 30, 0.3, 0.6, 0.3, 0.3);
					mundo.playSound(null, x0, y0, z0, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1f);
				}
				return;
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
