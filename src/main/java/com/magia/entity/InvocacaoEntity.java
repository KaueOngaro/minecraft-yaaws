package com.magia.entity;

import com.magia.Elemento;
import com.magia.feitico.ModEfeitos;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Tudo o que a manifestação Invocação cria no mundo. É um ponto invisível (só partículas)
 * que faz algo a cada instante, conforme o elemento, e some depois de um tempo:
 * Torre de Fogo, Fonte, Redemoinho, Servos, Muralha, Totem de Raios, Bonecos de Neve,
 * Vinhas, Lanterna Sagrada e Fenda.
 */
public class InvocacaoEntity extends Entity {
	private static final TrackedData<Integer> ELEMENTO =
			DataTracker.registerData(InvocacaoEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private int vida = 400;
	private float dano = 4f;
	private UUID dono;
	private final List<UUID> invocados = new ArrayList<>();   // servos e bonecos de neve
	private final List<Long> blocos = new ArrayList<>();      // pedras da muralha

	public InvocacaoEntity(EntityType<? extends InvocacaoEntity> tipo, World world) {
		super(tipo, world);
		noClip = true;
	}

	public InvocacaoEntity(World world, Vec3d pos, LivingEntity dono, Elemento elemento, float dano, int vida) {
		this(ModEntities.INVOCACAO, world);
		setPosition(pos);
		this.dono = dono.getUuid();
		this.dano = dano;
		this.vida = vida;
		dataTracker.set(ELEMENTO, elemento.ordinal());
	}

	public Elemento elemento() {
		return Elemento.values()[dataTracker.get(ELEMENTO)];
	}

	@Override
	protected void initDataTracker(DataTracker.Builder construtor) {
		construtor.add(ELEMENTO, 0);
	}

	private LivingEntity dono() {
		if (dono == null || !(getWorld() instanceof ServerWorld mundo)) return null;
		return mundo.getEntity(dono) instanceof LivingEntity vivo ? vivo : null;
	}

	/** Chamado logo depois de aparecer: cria servos, bonecos ou a muralha. */
	public void aoSurgir(Direction frente) {
		if (!(getWorld() instanceof ServerWorld mundo)) return;
		LivingEntity d = dono();
		switch (elemento()) {
			case NECROMANCIA -> {
				for (int i = 0; i < 2; i++) {
					var esqueleto = EntityType.SKELETON.create(mundo);
					if (esqueleto == null) continue;
					esqueleto.refreshPositionAndAngles(getX() + (i == 0 ? 1 : -1), getY(), getZ(), getYaw(), 0);
					esqueleto.initialize(mundo, mundo.getLocalDifficulty(getBlockPos()), SpawnReason.MOB_SUMMONED, null);
					esqueleto.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));   // não queima no sol
					for (EquipmentSlot s : EquipmentSlot.values()) esqueleto.setEquipmentDropChance(s, 0f);
					esqueleto.addCommandTag(ModEfeitos.TAG_SERVO);
					esqueleto.setPersistent();
					mundo.spawnEntity(esqueleto);
					mundo.spawnParticles(ParticleTypes.SOUL, esqueleto.getX(), esqueleto.getY() + 1, esqueleto.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
					invocados.add(esqueleto.getUuid());
				}
			}
			case GELO -> {
				for (int i = 0; i < 2; i++) {
					SnowGolemEntity boneco = EntityType.SNOW_GOLEM.create(mundo);
					if (boneco == null) continue;
					boneco.refreshPositionAndAngles(getX() + (i == 0 ? 1 : -1), getY(), getZ(), getYaw(), 0);
					boneco.setHasPumpkin(false);
					mundo.spawnEntity(boneco);
					mundo.spawnParticles(ParticleTypes.SNOWFLAKE, boneco.getX(), boneco.getY() + 1, boneco.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
					invocados.add(boneco.getUuid());
				}
			}
			case TERRA -> erguerMuralha(mundo, frente);
			default -> { }
		}
		if (d != null) mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, SoundCategory.PLAYERS, 0.8f, 1.2f);
	}

	/** Terra: parede de pedra de 5 × 3 virada para quem conjurou. Só ocupa espaços vazios. */
	private void erguerMuralha(ServerWorld mundo, Direction frente) {
		Direction lado = frente.rotateYClockwise();
		BlockPos base = getBlockPos();
		for (int l = -2; l <= 2; l++) {
			for (int a = 0; a < 3; a++) {
				BlockPos pos = base.offset(lado, l).up(a);
				BlockState atual = mundo.getBlockState(pos);
				if (atual.isAir() || atual.isReplaceable()) {
					mundo.setBlockState(pos, Blocks.COBBLESTONE.getDefaultState());
					blocos.add(pos.asLong());
				}
			}
		}
		mundo.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 1, getZ(), 30, 1.5, 1, 1.5, 0.05);
		mundo.playSound(null, base, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1.2f, 0.6f);
	}

	@Override
	public void tick() {
		super.tick();
		World world = getWorld();
		if (world.isClient()) {
			particulas(world);
			return;
		}
		ServerWorld mundo = (ServerWorld) world;
		if (--vida <= 0) {
			limpar(mundo);
			discard();
			return;
		}
		LivingEntity d = dono();
		switch (elemento()) {
			case FOGO -> {   // Torre de Fogo: atira a cada segundo
				if (age % 20 == 0) atirarFogo(mundo, d);
			}
			case AGUA -> {   // Fonte: cura e apaga fogo
				if (age % 20 == 0) {
					for (LivingEntity e : vivosPerto(4, null)) {
						e.extinguish();
						if (e instanceof PlayerEntity) e.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 50, 0));
					}
				}
			}
			case AR -> {     // Redemoinho: puxa e joga para cima
				for (LivingEntity e : vivosPerto(6, d)) {
					Vec3d puxar = getPos().subtract(e.getPos()).multiply(1, 0, 1);
					double dist = puxar.length();
					Vec3d v = dist > 0.5 ? puxar.normalize().multiply(0.12) : Vec3d.ZERO;
					e.addVelocity(v.x, dist < 2 ? 0.14 : 0.02, v.z);
					e.velocityModified = true;
					e.fallDistance = 0;
				}
			}
			case NECROMANCIA -> {
				if (age % 5 == 0) comandarServos(mundo, d);
			}
			case TROVAO -> {   // Totem de Raios: um raio a cada 2 segundos
				if (age % 40 == 0) {
					inimigoMaisPerto(10, d).ifPresent(alvo -> {
						LightningEntity raio = EntityType.LIGHTNING_BOLT.create(mundo);
						if (raio != null) {
							raio.refreshPositionAfterTeleport(alvo.getX(), alvo.getY(), alvo.getZ());
							raio.setCosmetic(true);
							mundo.spawnEntity(raio);
						}
						alvo.damage(mundo.getDamageSources().indirectMagic(this, d), dano);
					});
				}
			}
			case NATUREZA -> {   // Vinhas: prendem quem passa
				if (age % 10 == 0) {
					for (LivingEntity e : vivosPerto(3.5, d)) {
						if (e instanceof PlayerEntity) continue;
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 4));
					}
				}
			}
			case LUZ -> {   // Lanterna Sagrada: queima mortos-vivos
				if (age % 20 == 0) {
					for (LivingEntity e : vivosPerto(7, d)) {
						if (!e.getType().isIn(EntityTypeTags.UNDEAD)) continue;
						e.damage(mundo.getDamageSources().indirectMagic(this, d), dano * 0.6f);
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0));
					}
				}
			}
			case VAZIO -> {   // Fenda: suga e machuca
				for (LivingEntity e : vivosPerto(6, d)) {
					Vec3d puxar = getPos().add(0, 0.5, 0).subtract(e.getPos());
					if (puxar.lengthSquared() > 0.25) {
						Vec3d v = puxar.normalize().multiply(0.09);
						e.addVelocity(v.x, v.y, v.z);
						e.velocityModified = true;
					}
					if (age % 10 == 0 && puxar.lengthSquared() < 2.5) {
						e.damage(mundo.getDamageSources().indirectMagic(this, d), dano * 0.35f);
					}
				}
			}
			default -> { }
		}
	}

	private void atirarFogo(ServerWorld mundo, LivingEntity d) {
		if (d == null) return;
		inimigoMaisPerto(12, d).ifPresent(alvo -> {
			BolaDeFogoEntity bola = new BolaDeFogoEntity(mundo, d);
			bola.setPosition(getX(), getY() + 1.6, getZ());
			bola.configurar(dano * 0.5f, 3f, 0.5f, null);
			Vec3d dir = alvo.getPos().add(0, alvo.getHeight() / 2, 0).subtract(bola.getPos()).normalize();
			bola.setVelocity(dir.x, dir.y, dir.z, 1.4f, 1f);
			mundo.spawnEntity(bola);
			mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.5f, 1.4f);
		});
	}

	/** Esqueletos invocados: atacam monstros por perto e seguem o dono. */
	private void comandarServos(ServerWorld mundo, LivingEntity d) {
		for (UUID id : invocados) {
			if (!(mundo.getEntity(id) instanceof MobEntity servo) || !servo.isAlive()) continue;
			LivingEntity alvo = servo.getTarget();
			boolean alvoRuim = alvo == null || !alvo.isAlive() || alvo instanceof PlayerEntity
					|| alvo.getCommandTags().contains(ModEfeitos.TAG_SERVO);
			if (alvoRuim) {
				LivingEntity novo = mundo.getEntitiesByClass(LivingEntity.class, servo.getBoundingBox().expand(16),
								e -> e instanceof Monster && e.isAlive() && !e.getCommandTags().contains(ModEfeitos.TAG_SERVO))
						.stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(servo))).orElse(null);
				servo.setTarget(novo);
				if (novo == null && d != null && servo.squaredDistanceTo(d) > 36) {
					servo.getNavigation().startMovingTo(d, 1.1);
				}
			}
		}
	}

	private List<LivingEntity> vivosPerto(double raio, LivingEntity ignorar) {
		return getWorld().getEntitiesByClass(LivingEntity.class, new Box(getBlockPos()).expand(raio),
				e -> e != ignorar && e.isAlive() && e.squaredDistanceTo(this) <= raio * raio
						&& !invocados.contains(e.getUuid()));
	}

	private java.util.Optional<LivingEntity> inimigoMaisPerto(double raio, LivingEntity ignorar) {
		return vivosPerto(raio, ignorar).stream()
				.filter(e -> e instanceof Monster || e instanceof HostileEntity)
				.min(Comparator.comparingDouble(e -> e.squaredDistanceTo(this)));
	}

	/** Ao acabar: some com servos, bonecos e as pedras da muralha (se ainda estiverem lá). */
	private void limpar(ServerWorld mundo) {
		for (UUID id : invocados) {
			Entity e = mundo.getEntity(id);
			if (e != null) {
				mundo.spawnParticles(ParticleTypes.POOF, e.getX(), e.getY() + 0.8, e.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
				e.discard();
			}
		}
		for (long l : blocos) {
			BlockPos pos = BlockPos.fromLong(l);
			if (mundo.getBlockState(pos).isOf(Blocks.COBBLESTONE)) {
				mundo.removeBlock(pos, false);
				mundo.spawnParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.01);
			}
		}
	}

	private void particulas(World world) {
		double x = getX(), y = getY(), z = getZ();
		switch (elemento()) {
			case FOGO -> {
				world.addParticle(ParticleTypes.FLAME, x + (random.nextDouble() - 0.5) * 0.4, y + random.nextDouble() * 1.6, z + (random.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
				if (age % 4 == 0) world.addParticle(ParticleTypes.LAVA, x, y + 1.6, z, 0, 0, 0);
			}
			case AGUA -> world.addParticle(ParticleTypes.SPLASH, x + (random.nextDouble() - 0.5) * 2, y + 0.2, z + (random.nextDouble() - 0.5) * 2, 0, 0.3, 0);
			case AR -> {
				double a = age * 0.5, r = 1 + (age % 20) * 0.1;
				world.addParticle(ParticleTypes.CLOUD, x + Math.cos(a) * r, y + (age % 20) * 0.15, z + Math.sin(a) * r, 0, 0.05, 0);
			}
			case NECROMANCIA -> world.addParticle(ParticleTypes.SOUL, x + (random.nextDouble() - 0.5), y + 0.2, z + (random.nextDouble() - 0.5), 0, 0.03, 0);
			case TROVAO -> world.addParticle(ParticleTypes.ELECTRIC_SPARK, x + (random.nextDouble() - 0.5) * 0.6, y + random.nextDouble() * 2, z + (random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
			case GELO -> world.addParticle(ParticleTypes.SNOWFLAKE, x + (random.nextDouble() - 0.5) * 2, y + 1.5, z + (random.nextDouble() - 0.5) * 2, 0, -0.05, 0);
			case NATUREZA -> world.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x + (random.nextDouble() - 0.5) * 6, y + 0.3, z + (random.nextDouble() - 0.5) * 6, 0, 0, 0);
			case LUZ -> {
				world.addParticle(ParticleTypes.END_ROD, x + (random.nextDouble() - 0.5) * 0.5, y + 1.2 + random.nextDouble() * 0.6, z + (random.nextDouble() - 0.5) * 0.5, 0, 0.01, 0);
			}
			case VAZIO -> {
				for (int i = 0; i < 2; i++) {
					world.addParticle(ParticleTypes.REVERSE_PORTAL, x + (random.nextDouble() - 0.5) * 4, y + random.nextDouble() * 2, z + (random.nextDouble() - 0.5) * 4, 0, 0, 0);
				}
				world.addParticle(ParticleTypes.PORTAL, x, y + 0.8, z, (random.nextDouble() - 0.5) * 2, (random.nextDouble() - 0.5) * 2, (random.nextDouble() - 0.5) * 2);
			}
			default -> { }
		}
	}

	@Override
	public boolean damage(DamageSource fonte, float quantia) {
		return false;
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		dataTracker.set(ELEMENTO, nbt.getInt("Elemento"));
		vida = nbt.getInt("Vida");
		dano = nbt.getFloat("Dano");
		if (nbt.containsUuid("Dono")) dono = nbt.getUuid("Dono");
		invocados.clear();
		for (NbtElement e : nbt.getList("Invocados", NbtElement.INT_ARRAY_TYPE)) invocados.add(NbtHelper.toUuid(e));
		blocos.clear();
		for (long l : nbt.getLongArray("Blocos")) blocos.add(l);
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putInt("Elemento", dataTracker.get(ELEMENTO));
		nbt.putInt("Vida", vida);
		nbt.putFloat("Dano", dano);
		if (dono != null) nbt.putUuid("Dono", dono);
		NbtList lista = new NbtList();
		for (UUID id : invocados) lista.add(NbtHelper.fromUuid(id));
		nbt.put("Invocados", lista);
		nbt.put("Blocos", new NbtLongArray(blocos));
	}
}
