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

import org.joml.Quaternionf;
import org.joml.Vector3f;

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
	private final List<UUID> giratorios = new ArrayList<>();  // enfeites que giram (buraco negro)
	private Direction frenteMuralha = null;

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
		com.magia.feitico.Reacoes.reagir(mundo, d, elemento(), getPos(), elemento() == com.magia.Elemento.FOGO ? 3 : 4, 0.5f);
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
			case TERRA -> {   // a muralha sobe camada por camada (ver tick)
				frenteMuralha = frente;
				erguerMuralha(mundo, 0);
			}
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
			case AGUA -> {   // Gêiser: borda de prismarinho, espelho d'água e uma luz no fundo
				for (int i = 0; i < 8; i++) {
					double a = i * Math.PI / 4;
					enfeite(mundo, Blocks.PRISMARINE_BRICKS.getDefaultState(), Math.cos(a) * 1.6, 0, Math.sin(a) * 1.6, 1f, 0.45f, 1f, false);
				}
				enfeite(mundo, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 0, 0.3, 0, 2.6f, 0.06f, 2.6f, true);
				enfeite(mundo, Blocks.SEA_LANTERN.getDefaultState(), 0, 0.02, 0, 0.8f, 0.25f, 0.8f, true);
			}
			case TROVAO -> {  // Tempestade: para-raios no chão (a nuvem é só de partículas)
				enfeite(mundo, Blocks.CUT_COPPER.getDefaultState(), 0, 0, 0, 0.8f, 0.4f, 0.8f, false);
				enfeite(mundo, Blocks.LIGHTNING_ROD.getDefaultState(), 0, 0.4, 0, 1.2f, 1.6f, 1.2f, true);
			}
			case GELO -> {   // Nevasca: chão de neve e espinhos de gelo em volta
				enfeite(mundo, Blocks.SNOW_BLOCK.getDefaultState(), 0, 0.01, 0, 5f, 0.08f, 5f, false);
				float[] alturas = {2.6f, 1.6f, 3.2f, 1.9f, 2.8f, 1.4f};
				for (int i = 0; i < 6; i++) {
					double a = i * Math.PI / 3 + 0.3;
					enfeite(mundo, Blocks.PACKED_ICE.getDefaultState(), Math.cos(a) * 2.6, 0, Math.sin(a) * 2.6, 0.7f, alturas[i], 0.7f, false);
					enfeite(mundo, Blocks.BLUE_ICE.getDefaultState(), Math.cos(a) * 2.6, alturas[i], Math.sin(a) * 2.6, 0.4f, 0.6f, 0.4f, true);
				}
			}
			case NATUREZA -> {   // Vinhas: tapete de musgo, raízes subindo e azaleias
				for (int i = 0; i < 8; i++) {
					double a = i * Math.PI / 4;
					double dx = Math.cos(a) * 2.2, dz = Math.sin(a) * 2.2;
					enfeite(mundo, Blocks.MOSS_CARPET.getDefaultState(), dx, 0, dz, 1.4f, 1f, 1.4f, false);
					if (i % 2 == 0) enfeite(mundo, Blocks.FLOWERING_AZALEA.getDefaultState(), dx, 0, dz, 0.8f, 0.8f, 0.8f, false);
					else enfeite(mundo, Blocks.MANGROVE_ROOTS.getDefaultState(), dx, 0, dz, 0.5f, 1.4f + (i % 3) * 0.5f, 0.5f, false);
				}
				enfeite(mundo, Blocks.MOSS_BLOCK.getDefaultState(), 0, 0, 0, 1.2f, 0.4f, 1.2f, false);
				enfeite(mundo, Blocks.AZALEA.getDefaultState(), 0, 0.4, 0, 1.4f, 1.4f, 1.4f, false);
			}
			case LUZ -> {   // Pilar de Luz: um feixe vindo do céu sobre um círculo de quartzo
				enfeite(mundo, Blocks.QUARTZ_BLOCK.getDefaultState(), 0, 0.01, 0, 3f, 0.1f, 3f, true);
				enfeite(mundo, Blocks.WHITE_CONCRETE.getDefaultState(), 0, 0.1, 0, 0.35f, 28f, 0.35f, true);
				enfeite(mundo, Blocks.YELLOW_STAINED_GLASS.getDefaultState(), 0, 0.1, 0, 0.9f, 28f, 0.9f, true);
			}
			case VAZIO -> {   // Buraco negro: esfera escura girando (3 cubos tortos) com um núcleo que chora
				for (int i = 0; i < 3; i++) {
					var e = enfeite(mundo, Blocks.BLACK_CONCRETE.getDefaultState(), 0, 1.6, 0, 1.4f, 1.4f, 1.4f, false, rotacaoBase(i, 0));
					if (e != null) giratorios.add(e.getUuid());
				}
				var nucleo = enfeite(mundo, Blocks.CRYING_OBSIDIAN.getDefaultState(), 0, 1.6, 0, 0.6f, 0.6f, 0.6f, true, rotacaoBase(3, 0));
				if (nucleo != null) giratorios.add(nucleo.getUuid());
			}
			default -> { }
		}
	}

	/** Cria um bloco de enfeite centrado na invocação, deslocado por (dx, dy, dz) e com o tamanho dado. */
	private Entity enfeite(ServerWorld mundo, BlockState bloco, double dx, double dy, double dz, float sx, float sy, float sz, boolean brilha) {
		return enfeite(mundo, bloco, dx, dy, dz, sx, sy, sz, brilha, null);
	}

	/**
	 * Igual, mas girado. Com rotação, o bloco gira em volta do próprio centro;
	 * sem rotação, (dx, dy, dz) é o meio da base.
	 */
	private Entity enfeite(ServerWorld mundo, BlockState bloco, double dx, double dy, double dz,
			float sx, float sy, float sz, boolean brilha, Quaternionf rotacao) {
		NbtCompound nbt = new NbtCompound();
		nbt.putString("id", "minecraft:block_display");
		nbt.put("block_state", NbtHelper.fromBlockState(bloco));
		nbt.put("transformation", transformacao(sx, sy, sz, rotacao));
		if (brilha) {
			NbtCompound luz = new NbtCompound();
			luz.putInt("block", 15);
			luz.putInt("sky", 15);
			nbt.put("brightness", luz);
		}
		nbt.putFloat("view_range", 4f);
		Entity e = EntityType.getEntityFromNbt(nbt, mundo).orElse(null);
		if (e == null) return null;
		e.refreshPositionAndAngles(getX() + dx, getY() + dy, getZ() + dz, 0, 0);
		mundo.spawnEntity(e);
		invocados.add(e.getUuid());
		return e;
	}

	private static NbtCompound transformacao(float sx, float sy, float sz, Quaternionf rotacao) {
		NbtCompound t = new NbtCompound();
		Vector3f meio;
		if (rotacao == null) {
			rotacao = new Quaternionf();
			meio = new Vector3f(sx / 2, 0, sz / 2);
		} else {
			meio = rotacao.transform(new Vector3f(sx / 2, sy / 2, sz / 2));
		}
		t.put("left_rotation", floats(rotacao.x, rotacao.y, rotacao.z, rotacao.w));
		t.put("right_rotation", floats(0, 0, 0, 1));
		t.put("translation", floats(-meio.x, -meio.y, -meio.z));
		t.put("scale", floats(sx, sy, sz));
		return t;
	}

	/** Rotação de cada cubo do buraco negro: uma inclinação própria e o giro em volta do eixo vertical. */
	private static Quaternionf rotacaoBase(int i, float giro) {
		return new Quaternionf().rotateY(giro * (i % 2 == 0 ? 1 : -1.3f)).rotateXYZ(i * 0.62f, i * 0.91f + 0.4f, i * 0.33f);
	}

	/** Gira os enfeites do buraco negro, com animação suave (interpolação) de meio segundo. */
	private void girar(ServerWorld mundo) {
		float giro = age * 0.09f;
		for (int i = 0; i < giratorios.size(); i++) {
			Entity e = mundo.getEntity(giratorios.get(i));
			if (e == null) continue;
			float tamanho = i < 3 ? 1.4f : 0.6f;
			NbtCompound nbt = e.writeNbt(new NbtCompound());
			nbt.put("transformation", transformacao(tamanho, tamanho, tamanho, rotacaoBase(i, giro)));
			nbt.putInt("start_interpolation", 0);
			nbt.putInt("interpolation_duration", 10);
			e.readNbt(nbt);
		}
	}

	private static NbtList floats(float... valores) {
		NbtList lista = new NbtList();
		for (float v : valores) lista.add(net.minecraft.nbt.NbtFloat.of(v));
		return lista;
	}

	/** Pedras que a muralha pode ter (para tirar só elas quando acabar). */
	private static final java.util.Set<net.minecraft.block.Block> PEDRAS = java.util.Set.of(
			Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE_STAIRS, Blocks.MOSSY_COBBLESTONE_STAIRS,
			Blocks.COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE_WALL);

	/** Sorteio fixo desta muralha (o mesmo em todas as camadas). */
	private java.util.Random sorteio(int l, int camada) {
		return new java.util.Random(getUuid().getLeastSignificantBits() * 31 + l * 1013L + camada * 7919L);
	}

	/** Altura de cada coluna: mais alta no meio, irregular nas pontas. */
	private int altura(int l) {
		java.util.Random r = sorteio(l, -1);
		int base = Math.abs(l) == 2 ? 2 : 3;
		return base + (r.nextInt(3) == 0 ? 1 : 0) - (Math.abs(l) == 2 && r.nextInt(3) == 0 ? 1 : 0);
	}

	private static BlockState pedra(java.util.Random r) {
		return (r.nextFloat() < 0.4f ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).getDefaultState();
	}

	private static BlockState degrau(java.util.Random r, Direction virado) {
		return (r.nextFloat() < 0.4f ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS).getDefaultState()
				.with(net.minecraft.block.StairsBlock.FACING, virado);
	}

	/**
	 * Terra: uma camada da muralha, virada para quem conjurou. Pedra e pedra musgosa misturadas,
	 * colunas de alturas diferentes, escadas e lajes no topo e ameias aqui e ali. Só ocupa espaços vazios.
	 */
	private void erguerMuralha(ServerWorld mundo, int camada) {
		if (frenteMuralha == null) return;
		Direction lado = frenteMuralha.rotateYClockwise();
		BlockPos base = getBlockPos();
		boolean algum = false;
		for (int l = -2; l <= 2; l++) {
			java.util.Random r = sorteio(l, camada);
			int alt = altura(l);
			BlockPos pos = base.offset(lado, l).up(camada);
			BlockState bloco = null;
			if (camada < alt - 1) {
				bloco = pedra(r);
			} else if (camada == alt - 1) {
				float x = r.nextFloat();
				if (Math.abs(l) == 2 && x < 0.6f) {
					bloco = degrau(r, l < 0 ? lado : lado.getOpposite());   // sobe em direção ao meio
				} else if (x < 0.3f) {
					bloco = degrau(r, r.nextBoolean() ? frenteMuralha : frenteMuralha.getOpposite());
				} else if (x < 0.45f) {
					bloco = (r.nextBoolean() ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB).getDefaultState();
				} else {
					bloco = pedra(r);
				}
			} else if (camada == alt && Math.abs(l) <= 1 && r.nextFloat() < 0.35f) {
				bloco = (r.nextBoolean() ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL).getDefaultState();   // ameia
			}
			if (bloco != null && colocar(mundo, pos, bloco)) algum = true;
			// escombros na base: um degrau encostado na frente ou atrás da muralha
			if (camada == 0 && r.nextFloat() < 0.35f) {
				Direction d = r.nextBoolean() ? frenteMuralha : frenteMuralha.getOpposite();
				BlockPos p = pos.offset(d);
				if (mundo.getBlockState(p.down()).isSolidBlock(mundo, p.down())) colocar(mundo, p, degrau(r, d.getOpposite()));
			}
		}
		if (!algum && camada > 0) return;
		mundo.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + camada + 0.5, getZ(), 6, 1.6, 0.2, 1.6, 0.01);
		mundo.playSound(null, base, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1.4f, 0.5f + camada * 0.15f);
		if (camada == 0) mundo.playSound(null, base, SoundEvents.ENTITY_WARDEN_DIG, SoundCategory.BLOCKS, 1f, 1.2f);
	}

	private boolean colocar(ServerWorld mundo, BlockPos pos, BlockState bloco) {
		BlockState atual = mundo.getBlockState(pos);
		if (!atual.isAir() && !atual.isReplaceable()) return false;
		mundo.setBlockState(pos, bloco);
		blocos.add(pos.asLong());
		mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, bloco),
				pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 12, 0.4, 0.2, 0.4, 0.15);
		return true;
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
			case TERRA -> {
				if (age == 5) erguerMuralha(mundo, 1);
				if (age == 10) erguerMuralha(mundo, 2);
				if (age == 15) erguerMuralha(mundo, 3);
				if (age == 20) erguerMuralha(mundo, 4);
			}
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
				if (age % 40 == 0) com.magia.feitico.Reacoes.reagir(mundo, d, elemento(), getPos(), 2.5, 0.3f);
				if (age % 5 == 0) {   // destroços voando para fora da base
					mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.BLACKSTONE.getDefaultState()),
							getX(), getY() + 0.5, getZ(), 6, 1, 0.5, 1, 0.4);
				}
			}
			case AGUA -> {   // Fonte: cura e apaga fogo
				if (age % 20 == 0) {
					com.magia.feitico.Reacoes.reagir(mundo, d, elemento(), getPos(), 4, 1);
					for (LivingEntity e : vivosPerto(4, null)) {
						e.extinguish();
						if (e instanceof PlayerEntity) e.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 50, 0));
					}
				}
			}
			case AR -> {     // Tornado: gira, puxa e levanta os mobs; lá em cima, arremessa
				for (LivingEntity e : mundo.getEntitiesByClass(LivingEntity.class,
						new Box(getX() - 7, getY() - 2, getZ() - 7, getX() + 7, getY() + 12, getZ() + 7),
						x -> x != d && x.isAlive() && !invocados.contains(x.getUuid()))) {
					double altura = e.getY() - getY();
					if (altura > 11 || altura < -2) continue;
					Vec3d r = e.getPos().subtract(getPos()).multiply(1, 0, 1);
					double dist = Math.max(0.3, r.length());
					Vec3d fora = r.multiply(1 / dist);
					Vec3d giro = new Vec3d(-fora.z, 0, fora.x);
					Vec3d v;
					if (altura > 8.5) {   // arremessado para fora
						v = fora.multiply(1.1).add(0, 0.3, 0);
					} else {
						double raioDoFunil = 0.6 + altura * 0.35;
						v = giro.multiply(0.32).add(fora.multiply(dist > raioDoFunil ? -0.12 : 0.04)).add(0, dist < raioDoFunil + 1.5 ? 0.2 : 0.04, 0);
					}
					e.setVelocity(e.getVelocity().multiply(0.6).add(v));
					e.velocityModified = true;
					e.fallDistance = 0;
				}
			}
			case TROVAO -> {   // Tempestade: um raio sai da nuvem a cada 1,5 segundo
				if (age % 30 == 0) {
					inimigoMaisPerto(11, d).ifPresent(alvo -> {
						LightningEntity raio = EntityType.LIGHTNING_BOLT.create(mundo);
						if (raio != null) {
							raio.refreshPositionAfterTeleport(alvo.getX(), alvo.getY(), alvo.getZ());
							raio.setCosmetic(true);
							mundo.spawnEntity(raio);
						}
						alvo.damage(mundo.getDamageSources().indirectMagic(this, d), dano);
						mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, alvo.getX(), alvo.getY() + 0.2, alvo.getZ(), 40, 0.6, 0.2, 0.6, 0.5);
					});
				}
				if (age % 25 == 7) {   // trovões ao longe
					mundo.playSound(null, getX(), getY() + 9, getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 0.6f, 0.8f + random.nextFloat() * 0.4f);
				}
			}
			case NATUREZA -> {   // Vinhas: prendem quem passa
				if (age % 10 == 0) {
					for (LivingEntity e : vivosPerto(3.5, d)) {
						if (e instanceof PlayerEntity) continue;
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 4));
						mundo.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.getDefaultState()),
								e.getX(), e.getY() + 0.3, e.getZ(), 10, 0.3, 0.3, 0.3, 0);
					}
				}
			}
			case LUZ -> {   // Pilar de Luz: queima mortos-vivos
				if (age % 20 == 0) {
					for (LivingEntity e : vivosPerto(7, d)) {
						if (!e.getType().isIn(EntityTypeTags.UNDEAD)) continue;
						e.damage(mundo.getDamageSources().indirectMagic(this, d), dano * 0.6f);
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0));
					}
				}
			}
			case VAZIO -> {   // Buraco negro: suga cada vez mais forte perto do centro e machuca quem chega lá
				if (age % 10 == 0) girar(mundo);
				Vec3d centro = getPos().add(0, 1.6, 0);
				for (LivingEntity e : vivosPerto(8, d)) {
					Vec3d puxar = centro.subtract(e.getPos().add(0, e.getHeight() / 2, 0));
					double dist = puxar.length();
					if (dist > 0.4) {
						Vec3d v = puxar.multiply(1 / dist).multiply(0.05 + 0.25 / Math.max(1, dist));
						e.addVelocity(v.x, v.y, v.z);
						e.velocityModified = true;
						e.fallDistance = 0;
					}
					if (age % 10 == 0 && dist < 2) {
						e.damage(mundo.getDamageSources().indirectMagic(this, d), dano * 0.4f);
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
			if (PEDRAS.contains(mundo.getBlockState(pos).getBlock())) {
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
			case AGUA -> {   // gêiser: jato alto no centro, água caindo em volta e névoa
				for (int i = 0; i < 8; i++) {
					world.addImportantParticle(ParticleTypes.SPLASH, x + (random.nextDouble() - 0.5) * 0.5, y + 0.3 + random.nextDouble() * 6, z + (random.nextDouble() - 0.5) * 0.5,
							(random.nextDouble() - 0.5) * 0.3, 0.6 + random.nextDouble() * 0.4, (random.nextDouble() - 0.5) * 0.3);
				}
				for (int i = 0; i < 3; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = 0.8 + random.nextDouble() * 2.2;
					world.addImportantParticle(ParticleTypes.FALLING_WATER, x + Math.cos(a) * r, y + 5 + random.nextDouble() * 2, z + Math.sin(a) * r, 0, 0, 0);
				}
				world.addParticle(ParticleTypes.BUBBLE_POP, x + (random.nextDouble() - 0.5) * 2.4, y + 0.35, z + (random.nextDouble() - 0.5) * 2.4, 0, 0.02, 0);
				if (age % 3 == 0) world.addImportantParticle(ParticleTypes.CLOUD, x + (random.nextDouble() - 0.5) * 2, y + 6.5, z + (random.nextDouble() - 0.5) * 2, 0, 0.02, 0);
				anel(world, ParticleTypes.DOLPHIN, 4, 0.2, 3);
			}
			case AR -> {   // tornado: funil que abre para cima, com poeira do chão
				for (int braco = 0; braco < 4; braco++) {
					for (int k = 0; k < 6; k++) {
						double h = (age * 0.25 + k * 1.75 + braco * 0.4) % 10.5;
						double a = age * 0.55 + braco * Math.PI / 2 + h * 0.8;
						double r = 0.4 + h * 0.38;
						world.addImportantParticle(ParticleTypes.CLOUD, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r,
								-Math.sin(a) * 0.12, 0.03, Math.cos(a) * 0.12);
					}
				}
				BlockState chao = world.getBlockState(getBlockPos().down());
				if (chao.isAir()) chao = Blocks.DIRT.getDefaultState();
				var poeira = new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, chao);
				for (int i = 0; i < 3; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = 0.5 + random.nextDouble() * 1.5;
					world.addParticle(poeira, x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, -Math.sin(a) * 0.3, 0.4, Math.cos(a) * 0.3);
				}
				if (age % 4 == 0) world.addImportantParticle(ParticleTypes.GUST, x + (random.nextDouble() - 0.5) * 4, y + random.nextDouble() * 9, z + (random.nextDouble() - 0.5) * 4, 0, 0, 0);
			}
			case TROVAO -> {   // tempestade: nuvem de fumaça escura com relâmpagos dentro dela
				for (int i = 0; i < 3; i++) {   // nuvem de fumaça escura
					double a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 4;
					world.addImportantParticle(ParticleTypes.LARGE_SMOKE, x + Math.cos(a) * r, y + 8.8 + random.nextDouble() * 0.8, z + Math.sin(a) * r, 0, 0, 0);
				}
				for (int i = 0; i < 2; i++) {
					world.addImportantParticle(ParticleTypes.ELECTRIC_SPARK, x + (random.nextDouble() - 0.5) * 6, y + 8.5 + random.nextDouble() * 2, z + (random.nextDouble() - 0.5) * 6, 0, 0, 0);
				}
				if (age % 7 == 0) world.addImportantParticle(ParticleTypes.FLASH, x + (random.nextDouble() - 0.5) * 4, y + 9.5, z + (random.nextDouble() - 0.5) * 4, 0, 0, 0);
				world.addParticle(ParticleTypes.ELECTRIC_SPARK, x + (random.nextDouble() - 0.5) * 0.6, y + 0.5 + random.nextDouble() * 1.6, z + (random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
				anel(world, ParticleTypes.ELECTRIC_SPARK, 11, 0.1, 4);
			}
			case GELO -> {   // nevasca girando em volta dos espinhos de gelo
				for (int i = 0; i < 6; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 5;
					world.addImportantParticle(ParticleTypes.SNOWFLAKE, x + Math.cos(a) * r, y + 0.5 + random.nextDouble() * 4, z + Math.sin(a) * r,
							-Math.sin(a) * 0.25, -0.05, Math.cos(a) * 0.25);
				}
				world.addParticle(ParticleTypes.WHITE_ASH, x + (random.nextDouble() - 0.5) * 8, y + random.nextDouble() * 4, z + (random.nextDouble() - 0.5) * 8, 0, 0, 0);
				anel(world, ParticleTypes.SNOWFLAKE, 5, 0.1, 3);
			}
			case NATUREZA -> {   // esporos e folhas caindo na área das vinhas
				for (int i = 0; i < 2; i++) {
					world.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x + (random.nextDouble() - 0.5) * 7, y + 0.3 + random.nextDouble(), z + (random.nextDouble() - 0.5) * 7, 0, 0, 0);
				}
				world.addImportantParticle(ParticleTypes.CHERRY_LEAVES, x + (random.nextDouble() - 0.5) * 6, y + 2.5, z + (random.nextDouble() - 0.5) * 6, 0, 0, 0);
				world.addImportantParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x + (random.nextDouble() - 0.5) * 2, y + 1.8, z + (random.nextDouble() - 0.5) * 2, 0, 0, 0);
				if (age % 3 == 0) world.addParticle(ParticleTypes.FALLING_SPORE_BLOSSOM, x + (random.nextDouble() - 0.5) * 1.4, y + 1.8, z + (random.nextDouble() - 0.5) * 1.4, 0, 0, 0);
				anel(world, ParticleTypes.HAPPY_VILLAGER, 3.5, 0.2, 3);
			}
			case LUZ -> {   // pilar de luz: brilho subindo pelo feixe, halo e raios saindo da base
				for (int i = 0; i < 4; i++) {
					world.addImportantParticle(ParticleTypes.END_ROD, x + (random.nextDouble() - 0.5) * 0.8, y + random.nextDouble() * 24, z + (random.nextDouble() - 0.5) * 0.8, 0, 0.15, 0);
				}
				for (int i = 0; i < 3; i++) {
					double a = age * 0.15 + i * Math.PI * 2 / 3;
					world.addImportantParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 1.6, y + 0.3 + (age % 40) * 0.05, z + Math.sin(a) * 1.6, 0, 0, 0);
				}
				double a = random.nextDouble() * Math.PI * 2;
				world.addImportantParticle(ParticleTypes.GLOW, x, y + 0.3, z, Math.cos(a) * 0.5, 0.02, Math.sin(a) * 0.5);
				anel(world, ParticleTypes.WAX_OFF, 7, 0.2, 4);
			}
			case VAZIO -> {   // disco de matéria girando em volta do buraco negro e tudo sendo sugado
				double cy = y + 1.6;
				for (int i = 0; i < 8; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = 1.3 + random.nextDouble() * 2.4;
					double vel = 0.35 / r;
					world.addImportantParticle(i % 2 == 0 ? ParticleTypes.WITCH : ParticleTypes.DRAGON_BREATH,
							x + Math.cos(a) * r, cy + (random.nextDouble() - 0.5) * 0.15, z + Math.sin(a) * r,
							-Math.sin(a) * vel * 3 - Math.cos(a) * 0.05, 0, Math.cos(a) * vel * 3 - Math.sin(a) * 0.05);
				}
				for (int i = 0; i < 5; i++) {
					double a = random.nextDouble() * Math.PI * 2, r = 3 + random.nextDouble() * 5;
					world.addImportantParticle(ParticleTypes.REVERSE_PORTAL, x + Math.cos(a) * r, y + random.nextDouble() * 3.5, z + Math.sin(a) * r, 0, 0, 0);
				}
				if (age % 2 == 0) world.addImportantParticle(ParticleTypes.SQUID_INK, x, cy, z, (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1);
				anel(world, ParticleTypes.WITCH, 8, 0.1, 4);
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
