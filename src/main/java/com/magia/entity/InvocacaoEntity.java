package com.magia.entity;

import com.magia.Elemento;
import com.magia.feitico.ModEfeitos;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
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
 * Torre de Fogo (coluna de chamas), Fonte, Redemoinho, Muralha, Totem de Raios, Bonecos de Neve,
 * Vinhas, Lanterna Sagrada e Fenda.
 */
public class InvocacaoEntity extends Entity {
	private static final TrackedData<Integer> ELEMENTO =
			DataTracker.registerData(InvocacaoEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private int vida = 400;
	private float dano = 4f;
	private UUID dono;
	private final List<UUID> invocados = new ArrayList<>();   // bonecos de neve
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
		erguerCorpo(mundo);
		switch (elemento()) {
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
		// Surgimento: uma explosão de partículas do elemento
		var p = switch (elemento()) {
			case FOGO -> ParticleTypes.FLAME;
			case AGUA -> ParticleTypes.SPLASH;
			case AR -> ParticleTypes.CLOUD;
			case TROVAO -> ParticleTypes.ELECTRIC_SPARK;
			case GELO -> ParticleTypes.SNOWFLAKE;
			case NATUREZA -> ParticleTypes.HAPPY_VILLAGER;
			case LUZ -> ParticleTypes.END_ROD;
			case VAZIO -> ParticleTypes.REVERSE_PORTAL;
			default -> ParticleTypes.POOF;
		};
		mundo.spawnParticles(p, getX(), getY() + 1, getZ(), 80, 0.8, 1, 0.8, 0.2);
		if (elemento() == com.magia.Elemento.FOGO) erupcao(mundo, d);
		for (int i = 0; i < 36; i++) {
			double a = i * Math.PI * 2 / 36;
			mundo.spawnParticles(p, getX() + Math.cos(a) * 0.5, getY() + 0.1, getZ() + Math.sin(a) * 0.5, 0, Math.cos(a), 0.05, Math.sin(a), 0.4);
		}
	}

	/** Torre de Fogo: o chão explode, joga todos para cima e solta destroços. */
	private void erupcao(ServerWorld mundo, LivingEntity d) {
		mundo.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5, getZ(), 1, 0, 0, 0, 0);
		mundo.spawnParticles(ParticleTypes.LAVA, getX(), getY() + 0.5, getZ(), 40, 1.2, 0.3, 1.2, 0);
		mundo.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 200, 0.6, 3, 0.6, 0.25);
		var pedra = new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState());
		var magma = new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.getDefaultState());
		mundo.spawnParticles(pedra, getX(), getY() + 0.3, getZ(), 120, 1.5, 0.3, 1.5, 0.6);
		mundo.spawnParticles(magma, getX(), getY() + 0.3, getZ(), 80, 1.5, 0.3, 1.5, 0.6);
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.5f, 0.7f);
		mundo.playSound(null, getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.5f, 0.5f);
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.5f, 0.6f);
		for (LivingEntity e : vivosPerto(3.5, d)) {
			Vec3d fora = e.getPos().subtract(getPos()).multiply(1, 0, 1);
			Vec3d dir = fora.lengthSquared() > 0.01 ? fora.normalize() : Vec3d.ZERO;
			e.addVelocity(dir.x * 0.5, 1.1, dir.z * 0.5);
			e.velocityModified = true;
			e.damage(mundo.getDamageSources().indirectMagic(this, d), dano);
			e.setOnFireFor(6);
		}
	}

	/**
	 * O "corpo" da invocação: blocos de enfeite (block display) que não ocupam espaço,
	 * não podem ser quebrados e somem quando a invocação acaba.
	 */
	private void erguerCorpo(ServerWorld mundo) {
		switch (elemento()) {
			case FOGO -> {   // Torre de Fogo: cratera de magma com labaredas na borda (a coluna é de partículas)
				enfeite(mundo, Blocks.MAGMA_BLOCK.getDefaultState(), 0, 0.01, 0, 3.4f, 0.12f, 3.4f, true);
				for (int i = 0; i < 8; i++) {
					double a = i * Math.PI / 4;
					enfeite(mundo, Blocks.FIRE.getDefaultState(), Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5, 1.3f, 2.2f, 1.3f, true);
				}
				enfeite(mundo, Blocks.FIRE.getDefaultState(), 0, 0, 0, 2.2f, 4f, 2.2f, true);
			}
			case AGUA -> {   // Fonte: bacia de prismarinho com coluna d'água
				enfeite(mundo, Blocks.PRISMARINE_BRICKS.getDefaultState(), 0, 0, 0, 2f, 0.35f, 2f, false);
				enfeite(mundo, Blocks.DARK_PRISMARINE.getDefaultState(), 0, 0.35, 0, 0.5f, 0.9f, 0.5f, false);
				enfeite(mundo, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 0, 1.25, 0, 0.35f, 0.9f, 0.35f, true);
				enfeite(mundo, Blocks.SEA_LANTERN.getDefaultState(), 0, 2.15, 0, 0.4f, 0.4f, 0.4f, true);
			}
			case TROVAO -> {  // Totem de Raios: base de cobre e um para-raios gigante
				enfeite(mundo, Blocks.CUT_COPPER.getDefaultState(), 0, 0, 0, 1f, 0.6f, 1f, false);
				enfeite(mundo, Blocks.CHISELED_COPPER.getDefaultState(), 0, 0.6, 0, 0.7f, 0.7f, 0.7f, false);
				enfeite(mundo, Blocks.LIGHTNING_ROD.getDefaultState(), 0, 1.3, 0, 1.6f, 2.2f, 1.6f, true);
			}
			case NATUREZA -> {   // Vinhas: tapete de musgo e arbustos em volta
				for (int i = 0; i < 8; i++) {
					double a = i * Math.PI / 4;
					double dx = Math.cos(a) * 2.2, dz = Math.sin(a) * 2.2;
					enfeite(mundo, Blocks.MOSS_CARPET.getDefaultState(), dx, 0, dz, 1.2f, 1f, 1.2f, false);
					if (i % 2 == 0) enfeite(mundo, Blocks.FLOWERING_AZALEA.getDefaultState(), dx, 0, dz, 0.7f, 0.7f, 0.7f, false);
				}
				enfeite(mundo, Blocks.MOSS_BLOCK.getDefaultState(), 0, 0, 0, 1f, 0.5f, 1f, false);
				enfeite(mundo, Blocks.SPORE_BLOSSOM.getDefaultState(), 0, 0.5, 0, 1.2f, 1.2f, 1.2f, false);
			}
			case LUZ -> {   // Lanterna Sagrada: lanterna grande flutuando sobre um pedestal
				enfeite(mundo, Blocks.QUARTZ_PILLAR.getDefaultState(), 0, 0, 0, 0.5f, 1.2f, 0.5f, false);
				enfeite(mundo, Blocks.LANTERN.getDefaultState(), 0, 1.4, 0, 1.6f, 1.6f, 1.6f, true);
			}
			case VAZIO -> {   // Fenda: uma rachadura escura e vertical
				enfeite(mundo, Blocks.BLACK_CONCRETE.getDefaultState(), 0, 0.2, 0, 0.12f, 2.4f, 1.4f, false);
				enfeite(mundo, Blocks.CRYING_OBSIDIAN.getDefaultState(), 0, 0.5, 0, 0.18f, 1.8f, 0.6f, true);
			}
			default -> { }
		}
	}

	/** Cria um bloco de enfeite centrado na invocação, deslocado por (dx, dy, dz) e com o tamanho dado. */
	private void enfeite(ServerWorld mundo, BlockState bloco, double dx, double dy, double dz, float sx, float sy, float sz, boolean brilha) {
		NbtCompound nbt = new NbtCompound();
		nbt.putString("id", "minecraft:block_display");
		nbt.put("block_state", NbtHelper.fromBlockState(bloco));
		NbtCompound t = new NbtCompound();
		t.put("left_rotation", floats(0, 0, 0, 1));
		t.put("right_rotation", floats(0, 0, 0, 1));
		t.put("translation", floats(-sx / 2, 0, -sz / 2));
		t.put("scale", floats(sx, sy, sz));
		nbt.put("transformation", t);
		if (brilha) {
			NbtCompound luz = new NbtCompound();
			luz.putInt("block", 15);
			luz.putInt("sky", 15);
			nbt.put("brightness", luz);
		}
		nbt.putFloat("view_range", 2f);
		EntityType.getEntityFromNbt(nbt, mundo).ifPresent(e -> {
			e.refreshPositionAndAngles(getX() + dx, getY() + dy, getZ() + dz, 0, 0);
			mundo.spawnEntity(e);
			invocados.add(e.getUuid());
		});
	}

	private static NbtList floats(float... valores) {
		NbtList lista = new NbtList();
		for (float v : valores) lista.add(net.minecraft.nbt.NbtFloat.of(v));
		return lista;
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
		if (age % 40 == 1) somAmbiente(mundo);
		if (elemento() == com.magia.Elemento.FOGO && age % 20 == 10) {
			mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_BURN, SoundCategory.PLAYERS, 1.5f, 0.6f);
		}
		switch (elemento()) {
			case FOGO -> {   // Torre de Fogo: quem está dentro da coluna queima e é jogado para cima
				if (age % 10 == 0) {
					for (LivingEntity e : mundo.getEntitiesByClass(LivingEntity.class, new Box(getX() - 1.8, getY() - 0.5, getZ() - 1.8, getX() + 1.8, getY() + 11, getZ() + 1.8),
							e -> e != d && e.isAlive())) {
						e.damage(mundo.getDamageSources().indirectMagic(this, d), dano * 0.35f);
						e.setOnFireFor(5);
						e.addVelocity(0, 0.55, 0);
						e.velocityModified = true;
					}
				}
				if (age % 5 == 0) {   // destroços voando para fora da base
					mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
							getX(), getY() + 0.5, getZ(), 6, 1, 0.5, 1, 0.4);
				}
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
						ProjetilMagicoEntity.faiscas(mundo, getPos().add(0, 3.2, 0), alvo.getPos().add(0, alvo.getHeight() / 2, 0));
						mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 3.2, getZ(), 40, 0.4, 0.4, 0.4, 0.4);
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
			case FOGO -> {   // a coluna: chamas subindo em espiral até ~10 blocos, fumaça e lava no alto
				for (int i = 0; i < 28; i++) {
					double h = random.nextDouble() * 10;
					double r = random.nextDouble() * (1.4 - h * 0.05);
					double a = random.nextDouble() * Math.PI * 2;
					world.addImportantParticle(ParticleTypes.FLAME, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r,
							(random.nextDouble() - 0.5) * 0.05, 0.25 + random.nextDouble() * 0.35, (random.nextDouble() - 0.5) * 0.05);
				}
				for (int braco = 0; braco < 2; braco++) {   // labaredas em espiral
					double h = (age * 0.6 + braco * 5) % 10;
					double a = age * 0.5 + braco * Math.PI;
					world.addImportantParticle(ParticleTypes.FLAME, x + Math.cos(a) * 1.6, y + h, z + Math.sin(a) * 1.6, 0, 0.3, 0);
					world.addImportantParticle(ParticleTypes.SMALL_FLAME, x + Math.cos(a) * 1.8, y + h, z + Math.sin(a) * 1.8, 0, 0.2, 0);
				}
				if (age % 2 == 0) {
					world.addImportantParticle(ParticleTypes.LAVA, x + (random.nextDouble() - 0.5) * 2, y + 1 + random.nextDouble() * 8, z + (random.nextDouble() - 0.5) * 2, 0, 0, 0);
				}
				for (int i = 0; i < 2; i++) {
					world.addImportantParticle(ParticleTypes.LARGE_SMOKE, x + (random.nextDouble() - 0.5) * 2.5, y + 10 + random.nextDouble() * 2, z + (random.nextDouble() - 0.5) * 2.5, 0, 0.12, 0);
				}
				if (age % 3 == 0) {
					world.addImportantParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + (random.nextDouble() - 0.5), y + 11, z + (random.nextDouble() - 0.5), 0, 0.07, 0);
				}
				world.addParticle(ParticleTypes.ASH, x + (random.nextDouble() - 0.5) * 6, y + random.nextDouble() * 10, z + (random.nextDouble() - 0.5) * 6, 0, 0, 0);
			}
			case AGUA -> {   // jorro subindo do topo e caindo em volta
				for (int i = 0; i < 3; i++) {
					world.addParticle(ParticleTypes.SPLASH, x, y + 2.4, z, (random.nextDouble() - 0.5) * 0.6, 0.5, (random.nextDouble() - 0.5) * 0.6);
				}
				world.addParticle(ParticleTypes.FALLING_WATER, x + (random.nextDouble() - 0.5) * 2, y + 2.6, z + (random.nextDouble() - 0.5) * 2, 0, 0, 0);
				world.addParticle(ParticleTypes.BUBBLE_POP, x + (random.nextDouble() - 0.5) * 1.8, y + 0.4, z + (random.nextDouble() - 0.5) * 1.8, 0, 0.02, 0);
				anel(world, ParticleTypes.DOLPHIN, 4, 0.2, 3);
			}
			case AR -> {   // funil de vento com 3 braços
				for (int braco = 0; braco < 3; braco++) {
					for (int k = 0; k < 3; k++) {
						double h = ((age * 0.15 + k * 1.3) % 4.0);
						double a = age * 0.45 + braco * Math.PI * 2 / 3 + h;
						double r = 0.5 + h * 0.6;
						world.addParticle(ParticleTypes.CLOUD, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0, 0.02, 0);
					}
				}
				if (age % 6 == 0) world.addParticle(ParticleTypes.GUST, x + (random.nextDouble() - 0.5) * 3, y + random.nextDouble() * 3, z + (random.nextDouble() - 0.5) * 3, 0, 0, 0);
			}
			case TROVAO -> {   // faíscas em volta do para-raios e um anel elétrico
				for (int i = 0; i < 3; i++) {
					world.addParticle(ParticleTypes.ELECTRIC_SPARK, x + (random.nextDouble() - 0.5) * 0.8, y + 1.3 + random.nextDouble() * 2.2, z + (random.nextDouble() - 0.5) * 0.8, 0, 0, 0);
				}
				anel(world, ParticleTypes.ELECTRIC_SPARK, 10, 0.1, 4);
				if (age % 10 == 0) world.addParticle(ParticleTypes.FLASH, x, y + 3.3, z, 0, 0, 0);
			}
			case GELO -> {
				for (int i = 0; i < 2; i++) {
					world.addParticle(ParticleTypes.SNOWFLAKE, x + (random.nextDouble() - 0.5) * 5, y + 2.5, z + (random.nextDouble() - 0.5) * 5, 0, -0.08, 0);
				}
				anel(world, ParticleTypes.SNOWFLAKE, 3, 0.1, 2);
			}
			case NATUREZA -> {   // esporos e folhas caindo na área das vinhas
				for (int i = 0; i < 2; i++) {
					world.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x + (random.nextDouble() - 0.5) * 7, y + 0.3 + random.nextDouble(), z + (random.nextDouble() - 0.5) * 7, 0, 0, 0);
				}
				world.addParticle(ParticleTypes.CHERRY_LEAVES, x + (random.nextDouble() - 0.5) * 6, y + 2, z + (random.nextDouble() - 0.5) * 6, 0, 0, 0);
				anel(world, ParticleTypes.HAPPY_VILLAGER, 3.5, 0.2, 3);
			}
			case LUZ -> {   // halo girando em volta da lanterna e raios de luz
				for (int i = 0; i < 2; i++) {
					double a = age * 0.2 + i * Math.PI;
					world.addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 1.2, y + 2.2, z + Math.sin(a) * 1.2, 0, 0, 0);
				}
				world.addParticle(ParticleTypes.END_ROD, x + (random.nextDouble() - 0.5) * 0.6, y + 2.2, z + (random.nextDouble() - 0.5) * 0.6,
						(random.nextDouble() - 0.5) * 0.15, 0.08, (random.nextDouble() - 0.5) * 0.15);
				anel(world, ParticleTypes.WAX_OFF, 7, 0.2, 3);
			}
			case VAZIO -> {   // vórtice sendo sugado para a fenda
				for (int i = 0; i < 6; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = 2 + random.nextDouble() * 4;
					world.addParticle(ParticleTypes.REVERSE_PORTAL, x + Math.cos(a) * r, y + random.nextDouble() * 2.6, z + Math.sin(a) * r, 0, 0, 0);
				}
				for (int i = 0; i < 3; i++) {
					world.addParticle(ParticleTypes.PORTAL, x, y + 0.5 + random.nextDouble() * 2, z, (random.nextDouble() - 0.5) * 3, (random.nextDouble() - 0.5) * 2, (random.nextDouble() - 0.5) * 3);
				}
				if (age % 4 == 0) world.addParticle(ParticleTypes.SQUID_INK, x, y + 1.4, z, 0, 0, 0);
				anel(world, ParticleTypes.WITCH, 6, 0.1, 4);
			}
			default -> { }
		}
	}

	/** Som de fundo enquanto a invocação existe. */
	private void somAmbiente(ServerWorld mundo) {
		var som = switch (elemento()) {
			case FOGO -> SoundEvents.BLOCK_FIRE_AMBIENT;
			case AGUA -> SoundEvents.BLOCK_WATER_AMBIENT;
			case AR -> SoundEvents.ENTITY_BREEZE_IDLE_AIR;
			case TROVAO -> SoundEvents.BLOCK_BEACON_AMBIENT;
			case GELO -> SoundEvents.BLOCK_POWDER_SNOW_STEP;
			case NATUREZA -> SoundEvents.BLOCK_AZALEA_LEAVES_STEP;
			case LUZ -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
			case VAZIO -> SoundEvents.BLOCK_PORTAL_AMBIENT;
			default -> null;
		};
		if (som != null) mundo.playSound(null, getBlockPos(), som, SoundCategory.PLAYERS, 1.2f, elemento() == com.magia.Elemento.VAZIO ? 0.6f : 1f);
	}

	/** Marca o alcance da invocação no chão com um anel de partículas. */
	private void anel(World world, net.minecraft.particle.ParticleEffect particula, double raio, double altura, int quantas) {
		for (int i = 0; i < quantas; i++) {
			double a = random.nextDouble() * Math.PI * 2;
			world.addParticle(particula, getX() + Math.cos(a) * raio, getY() + altura, getZ() + Math.sin(a) * raio, 0, 0, 0);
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
