package com.magia.servo;

import com.magia.feitico.ModEfeitos;
import com.magia.servo.Material.Encaixe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

/**
 * O Servo Costurado: um corpo montado na Mesa de Costura com partes de mobs.
 * Nasce "dormente" (deitado na mesa) e ganha vida quando um feitiço de Necromancia o atinge.
 * Cada parte dá status e um comportamento (veja Material).
 */
public class ServoCosturadoEntity extends TameableEntity {
	/** Quantos servos costurados acordados cada jogador pode ter. */
	public static final int LIMITE = 3;

	private static final TrackedData<Byte> CABECA = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Byte> TRONCO = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Byte> BRACOS = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Byte> PERNAS = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Boolean> DORMENTE = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Byte> ENCANTO = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Byte> ORDEM = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Boolean> BAU = DataTracker.registerData(ServoCosturadoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	/** O que o Tupilak está fazendo (dado pelo Cetro dos Mortos). */
	public enum Ordem {
		SEGUIR("seguir"), POSTO("posto"), TUNEL("tunel");

		public final String id;

		Ordem(String id) {
			this.id = id;
		}
	}

	private int recargaCabeca, recargaPernas;
	/** Baú nas costas: 27 espaços. */
	public final net.minecraft.inventory.SimpleInventory mochila = new net.minecraft.inventory.SimpleInventory(27);
	private final Trabalho trabalho = new Trabalho(this);

	public ServoCosturadoEntity(EntityType<? extends ServoCosturadoEntity> tipo, World mundo) {
		super(tipo, mundo);
		setPersistent();
		setEquipmentDropChance(net.minecraft.entity.EquipmentSlot.MAINHAND, 2f);   // a ferramenta sempre volta
	}

	public static DefaultAttributeContainer.Builder atributos() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 30)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
				.add(EntityAttributes.GENERIC_ARMOR, 2)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder construtor) {
		super.initDataTracker(construtor);
		construtor.add(CABECA, (byte) 0);
		construtor.add(TRONCO, (byte) 0);
		construtor.add(BRACOS, (byte) 0);
		construtor.add(PERNAS, (byte) 0);
		construtor.add(DORMENTE, true);
		construtor.add(ENCANTO, (byte) -1);
		construtor.add(ORDEM, (byte) 0);
		construtor.add(BAU, false);
	}

	// ---------- Partes ----------

	private static TrackedData<Byte> dado(Encaixe e) {
		return switch (e) {
			case CABECA -> CABECA;
			case TRONCO -> TRONCO;
			case BRACOS -> BRACOS;
			case PERNAS -> PERNAS;
		};
	}

	public Material parte(Encaixe e) {
		int i = dataTracker.get(dado(e));
		return Material.values()[Math.max(0, Math.min(Material.values().length - 1, i))];
	}

	public void montar(Material cabeca, Material tronco, Material bracos, Material pernas) {
		dataTracker.set(CABECA, (byte) cabeca.ordinal());
		dataTracker.set(TRONCO, (byte) tronco.ordinal());
		dataTracker.set(BRACOS, (byte) bracos.ordinal());
		dataTracker.set(PERNAS, (byte) pernas.ordinal());
		aplicarCorpo(true);
	}

	public boolean isDormente() {
		return dataTracker.get(DORMENTE);
	}

	public Encanto encanto() {
		int i = dataTracker.get(ENCANTO);
		return i < 0 || i >= Encanto.values().length ? null : Encanto.values()[i];
	}

	public void setEncanto(Encanto e) {
		dataTracker.set(ENCANTO, (byte) (e == null ? -1 : e.ordinal()));
		aplicarCorpo(true);
	}

	public Ordem ordem() {
		int i = dataTracker.get(ORDEM);
		return Ordem.values()[Math.max(0, Math.min(Ordem.values().length - 1, i))];
	}

	void setOrdem(Ordem o) {
		dataTracker.set(ORDEM, (byte) o.ordinal());
	}

	public boolean temBau() {
		return dataTracker.get(BAU);
	}

	/** Guarda no baú; o que não couber (ou sem baú) cai no chão. */
	void guardar(ItemStack stack) {
		ItemStack sobra = temBau() ? mochila.addStack(stack) : stack;
		if (!sobra.isEmpty()) dropStack(sobra);
	}

	// ---------- Ordens do Cetro ----------

	public void seguir() {
		trabalho.parar();
		setOrdem(Ordem.SEGUIR);
		clearPositionTarget();
		setSitting(false);
		setInSittingPose(false);
		setTarget(null);
	}

	public void irPara(net.minecraft.util.math.BlockPos lugar) {
		trabalho.parar();
		setOrdem(Ordem.POSTO);
		trabalho.posto = lugar;
		setPositionTarget(lugar, 8);
		setSitting(false);
		setInSittingPose(false);
		setTarget(null);
		getNavigation().startMovingTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, 1.0);
	}

	/** Começa um túnel 2x2 na parede. Só com picareta na mão; devolve false se não tem. */
	public boolean cavar(net.minecraft.util.math.BlockPos parede, net.minecraft.util.math.Direction face) {
		if (!getMainHandStack().isIn(net.minecraft.registry.tag.ItemTags.PICKAXES)) return false;
		irPara(parede.offset(face));
		setOrdem(Ordem.TUNEL);
		clearPositionTarget();
		trabalho.comecarTunel(parede, face.getOpposite(), parede.offset(face));
		return true;
	}

	public void atacar(LivingEntity alvo) {
		setSitting(false);
		setInSittingPose(false);
		setTarget(alvo);
	}

	private void base(RegistryEntry<EntityAttribute> atributo, double valor) {
		EntityAttributeInstance a = getAttributeInstance(atributo);
		if (a != null) a.setBaseValue(valor);
	}

	/** Coloca os status das partes nos atributos do corpo. */
	private void aplicarCorpo(boolean curar) {
		Material tronco = parte(Encaixe.TRONCO), pernas = parte(Encaixe.PERNAS);
		base(EntityAttributes.GENERIC_MAX_HEALTH, tronco.vida);
		base(EntityAttributes.GENERIC_ARMOR, tronco.armadura);
		base(EntityAttributes.GENERIC_ATTACK_DAMAGE, parte(Encaixe.BRACOS).dano);
		base(EntityAttributes.GENERIC_MOVEMENT_SPEED, pernas.velocidade);
		base(EntityAttributes.GENERIC_FOLLOW_RANGE, parte(Encaixe.CABECA) == Material.ARANHA ? 40 : 24);
		base(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, tronco == Material.FERRO ? 1 : pernas == Material.FERRO ? 0.5 : 0);
		Encanto en = encanto();
		if (en == Encanto.VIDA) base(EntityAttributes.GENERIC_MAX_HEALTH, tronco.vida + 20);
		if (en == Encanto.ARMADURA) base(EntityAttributes.GENERIC_ARMOR, tronco.armadura + 6);
		if (en == Encanto.FORCA) base(EntityAttributes.GENERIC_ATTACK_DAMAGE, parte(Encaixe.BRACOS).dano + 4);
		if (en == Encanto.VELOCIDADE) base(EntityAttributes.GENERIC_MOVEMENT_SPEED, pernas.velocidade * 1.3);
		if (curar) setHealth(getMaxHealth());
		else if (getHealth() > getMaxHealth()) setHealth(getMaxHealth());
	}

	// ---------- Dar vida ----------

	/**
	 * Chamado quando um feitiço de Necromancia atinge uma entidade.
	 * Devolve true se era um corpo dormente (o feitiço é "gasto" nele).
	 */
	public static boolean tentarDespertar(ServerWorld mundo, PlayerEntity jogador, Entity alvo) {
		if (!(alvo instanceof ServoCosturadoEntity servo) || !servo.isDormente()) return false;
		int acordados = 0;
		for (Entity e : mundo.iterateEntities()) {
			if (e instanceof ServoCosturadoEntity s && !s.isDormente() && jogador.getUuid().equals(s.getOwnerUuid())) acordados++;
		}
		if (acordados >= LIMITE) {
			jogador.sendMessage(Text.translatable("mensagem.magia.costurado.limite", LIMITE).formatted(Formatting.RED), true);
			return true;
		}
		servo.despertar(mundo, jogador);
		return true;
	}

	private void despertar(ServerWorld mundo, PlayerEntity jogador) {
		dataTracker.set(DORMENTE, false);
		setOwner(jogador);
		setTamed(true, true);
		aplicarCorpo(true);
		refreshPositionAndAngles(getX(), getY() + 0.2, getZ(), jogador.getYaw() + 180, 0);
		double x = getX(), y = getY(), z = getZ();
		mundo.spawnParticles(ParticleTypes.SOUL, x, y + 0.6, z, 30, 0.5, 0.4, 0.5, 0.05);
		mundo.spawnParticles(ParticleTypes.SCULK_SOUL, x, y + 1, z, 20, 0.4, 0.6, 0.4, 0.04);
		mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, x, y + 1, z, 40, 0.5, 0.8, 0.5, 0.3);
		mundo.playSound(null, x, y, z, SoundEvents.ENTITY_ZOMBIE_VILLAGER_CURE, SoundCategory.NEUTRAL, 0.8f, 0.7f);
		mundo.playSound(null, x, y, z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.NEUTRAL, 0.4f, 1.6f);
		jogador.sendMessage(Text.translatable("mensagem.magia.costurado.despertou").formatted(Formatting.DARK_GRAY), true);
	}

	/** Desfaz o corpo: as partes voltam como itens. */
	public void desmanchar() {
		if (!(getWorld() instanceof ServerWorld mundo)) return;
		for (Encaixe e : Encaixe.values()) {
			Material m = parte(e);
			dropStack(new ItemStack(m.item, Math.max(1, m.quantidade / 2)));
		}
		mundo.spawnParticles(ParticleTypes.POOF, getX(), getY() + 0.8, getZ(), 20, 0.4, 0.5, 0.4, 0.02);
		mundo.spawnParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 8, 0.3, 0.4, 0.3, 0.03);
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, SoundCategory.NEUTRAL, 0.5f, 1.4f);
		discard();
	}

	// ---------- IA ----------

	@Override
	protected void initGoals() {
		goalSelector.add(1, new SwimGoal(this));
		goalSelector.add(2, new SitGoal(this));
		goalSelector.add(3, new Ataque());
		goalSelector.add(5, new FollowOwnerGoal(this, 1.1, 8f, 3f) {
			@Override
			public boolean canStart() {
				return ordem() == Ordem.SEGUIR && !isLeashed() && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return ordem() == Ordem.SEGUIR && !isLeashed() && super.shouldContinue();
			}
		});
		goalSelector.add(7, new WanderAroundFarGoal(this, 0.8) {
			@Override
			public boolean canStart() {
				return !trabalho.ocupado() && ordem() != Ordem.TUNEL && super.canStart();
			}
		});
		goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
		goalSelector.add(9, new LookAroundGoal(this));
		targetSelector.add(1, new TrackOwnerAttackerGoal(this));
		targetSelector.add(2, new AttackWithOwnerGoal(this));
		targetSelector.add(3, new RevengeGoal(this).setGroupRevenge());
		targetSelector.add(4, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false,
				alvo -> !(alvo instanceof CreeperEntity) && !alvo.getCommandTags().contains(ModEfeitos.TAG_SERVO)));
	}

	/** Ataque corpo a corpo; braços de osso batem duas vezes mais rápido. */
	private class Ataque extends MeleeAttackGoal {
		Ataque() {
			super(ServoCosturadoEntity.this, 1.2, true);
		}

		@Override
		protected int getMaxCooldown() {
			return getTickCount(parte(Encaixe.BRACOS) == Material.OSSO ? 10 : 20);
		}
	}

	@Override
	public boolean isAiDisabled() {
		return isDormente() || super.isAiDisabled();
	}

	@Override
	public boolean isPushable() {
		return !isDormente() && super.isPushable();
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (!(getWorld() instanceof ServerWorld mundo)) return;
		if (recargaCabeca > 0) recargaCabeca--;
		if (recargaPernas > 0) recargaPernas--;
		Material cabeca = parte(Encaixe.CABECA), pernas = parte(Encaixe.PERNAS);

		if (parte(Encaixe.TRONCO) == Material.CARNE && age % 80 == 0) heal(1);
		if (encanto() == Encanto.REGENERACAO && age % 40 == 0) heal(1);
		if (encanto() == Encanto.AGUA) {   // respira e nada rápido embaixo d'água
			setAir(getMaxAir());
			if (isTouchingWater() && age % 20 == 0) addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 40, 0, false, false));
		}
		if (getTarget() == null && !isSitting()) trabalho.tick(mundo);
		if (cabeca == Material.FERRO && age % 40 == 0) provocar(mundo);
		if (pernas == Material.BLAZE && fallDistance > 2) {
			addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 30, 0, false, false));
		}

		LivingEntity alvo = getTarget();
		if (alvo == null || !alvo.isAlive()) return;
		double d = squaredDistanceTo(alvo);
		switch (cabeca) {
			case OSSO -> {
				if (recargaCabeca == 0 && d > 16 && canSee(alvo)) {
					atirarFlecha(mundo, alvo);
					recargaCabeca = 30;
				}
			}
			case BLAZE -> {
				if (recargaCabeca == 0 && d > 9 && canSee(alvo)) {
					bolaDeFogo(mundo, alvo);
					recargaCabeca = 50;
				}
			}
			case ENDER -> {
				if (recargaCabeca == 0 && d > 36) {
					teleportarPara(mundo, alvo.getX(), alvo.getY(), alvo.getZ(), 1.5);
					recargaCabeca = 60;
				}
			}
			case ARANHA -> {
				if (age % 20 == 0) alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false), this);
			}
			default -> {
			}
		}
		if (pernas == Material.POLVORA && recargaPernas == 0 && isOnGround() && d > 9 && d < 64) {
			Vec3d dir = alvo.getPos().subtract(getPos()).normalize();
			setVelocity(dir.x * 0.9, 0.5, dir.z * 0.9);
			velocityModified = true;
			mundo.spawnParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 12, 0.3, 0.1, 0.3, 0.05);
			mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.NEUTRAL, 0.5f, 1.6f);
			recargaPernas = 60;
		}
	}

	/** Cabeça de ferro: os monstros que miram no dono passam a mirar neste servo. */
	private void provocar(ServerWorld mundo) {
		LivingEntity dono = getOwner();
		if (dono == null) return;
		for (HostileEntity m : mundo.getEntitiesByClass(HostileEntity.class, getBoundingBox().expand(10), m -> m.getTarget() == dono)) {
			m.setTarget(this);
		}
	}

	private void atirarFlecha(ServerWorld mundo, LivingEntity alvo) {
		ArrowEntity flecha = new ArrowEntity(mundo, this, new ItemStack(Items.ARROW), null);
		double dx = alvo.getX() - getX(), dy = alvo.getBodyY(0.3333) - flecha.getY(), dz = alvo.getZ() - getZ();
		double h = Math.sqrt(dx * dx + dz * dz);
		flecha.setVelocity(dx, dy + h * 0.2, dz, 1.6f, 6);
		flecha.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
		mundo.spawnEntity(flecha);
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.NEUTRAL, 1f, 0.8f);
	}

	private void bolaDeFogo(ServerWorld mundo, LivingEntity alvo) {
		Vec3d dir = new Vec3d(alvo.getX() - getX(), alvo.getBodyY(0.5) - getBodyY(0.5), alvo.getZ() - getZ()).normalize();
		SmallFireballEntity bola = new SmallFireballEntity(mundo, this, dir);
		bola.setPosition(getX() + dir.x, getBodyY(0.5) + 0.5, getZ() + dir.z);
		mundo.spawnEntity(bola);
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.NEUTRAL, 1f, 1f);
	}

	private void teleportarPara(ServerWorld mundo, double x, double y, double z, double espalhar) {
		mundo.spawnParticles(ParticleTypes.PORTAL, getX(), getY() + 1, getZ(), 30, 0.3, 0.6, 0.3, 0.3);
		for (int i = 0; i < 8; i++) {
			double tx = x + (random.nextDouble() * 2 - 1) * espalhar, tz = z + (random.nextDouble() * 2 - 1) * espalhar;
			if (teleport(tx, y, tz, true)) break;
		}
		mundo.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.NEUTRAL, 0.8f, 1f);
	}

	private boolean aliado(Entity e) {
		return e == this || e == getOwner() || isTeammate(e)
				|| (e instanceof ServoCosturadoEntity s && getOwnerUuid() != null && getOwnerUuid().equals(s.getOwnerUuid()))
				|| e.getCommandTags().contains(ModEfeitos.TAG_SERVO);
	}

	/** Dano em volta de um ponto, sem quebrar blocos e sem ferir o dono nem os servos dele. */
	private void estouro(ServerWorld mundo, Vec3d centro, double raio, float dano, boolean grande) {
		mundo.spawnParticles(grande ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, centro.x, centro.y, centro.z, grande ? 1 : 3, 0.3, 0.3, 0.3, 0);
		mundo.playSound(null, centro.x, centro.y, centro.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.NEUTRAL, grande ? 1f : 0.5f, grande ? 1f : 1.4f);
		for (LivingEntity v : mundo.getEntitiesByClass(LivingEntity.class, new Box(centro, centro).expand(raio), v -> !aliado(v))) {
			v.damage(getDamageSources().mobAttack(this), dano);
		}
	}

	@Override
	public boolean tryAttack(Entity alvo) {
		boolean acertou = super.tryAttack(alvo);
		if (!acertou || !(alvo instanceof LivingEntity v) || !(getWorld() instanceof ServerWorld mundo)) return acertou;
		switch (parte(Encaixe.BRACOS)) {
			case CARNE -> v.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 120, 1), this);
			case ARANHA -> v.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0), this);
			case POLVORA -> estouro(mundo, v.getPos().add(0, 0.5, 0), 2.5, 4, false);
			case FERRO -> {
				v.addVelocity(0, 0.6, 0);
				v.velocityModified = true;
			}
			case BLAZE -> v.setOnFireFor(4);
			case ENDER -> {
				for (int i = 0; i < 8; i++) {
					if (v.teleport(v.getX() + random.nextInt(9) - 4, v.getY(), v.getZ() + random.nextInt(9) - 4, true)) break;
				}
			}
			default -> {
			}
		}
		if (parte(Encaixe.CABECA) == Material.CARNE) heal(2);
		return acertou;
	}

	// ---------- Defesas ----------

	@Override
	public boolean damage(DamageSource fonte, float quantidade) {
		if (isDormente()) {
			// Um corpo dormente desmancha quando um jogador bate nele
			// (feitiços não desmancham, só um golpe direto do jogador)
			if (!getWorld().isClient() && fonte.isOf(net.minecraft.entity.damage.DamageTypes.PLAYER_ATTACK)) desmanchar();
			return false;
		}
		if (parte(Encaixe.TRONCO) == Material.ENDER && fonte.isIn(DamageTypeTags.IS_PROJECTILE)
				&& getWorld() instanceof ServerWorld mundo && random.nextFloat() < 0.6f) {
			teleportarPara(mundo, getX(), getY(), getZ(), 5);
			return false;
		}
		return super.damage(fonte, quantidade);
	}

	@Override
	public void onDeath(DamageSource fonte) {
		super.onDeath(fonte);
		if (getWorld() instanceof ServerWorld mundo && parte(Encaixe.CABECA) == Material.POLVORA) {
			estouro(mundo, getPos().add(0, 1, 0), 4, 10, true);
		}
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance efeito) {
		if (parte(Encaixe.TRONCO) == Material.ARANHA && efeito.getEffectType() == StatusEffects.POISON) return false;
		if (dataTracker != null && encanto() == Encanto.VENENO
				&& (efeito.getEffectType() == StatusEffects.POISON || efeito.getEffectType() == StatusEffects.WITHER)) return false;
		return super.canHaveStatusEffect(efeito);
	}

	@Override
	public boolean isFireImmune() {
		return (dataTracker != null && (parte(Encaixe.TRONCO) == Material.BLAZE || encanto() == Encanto.FOGO)) || super.isFireImmune();
	}

	@Override
	public boolean isImmuneToExplosion(Explosion explosao) {
		return parte(Encaixe.TRONCO) == Material.POLVORA || super.isImmuneToExplosion(explosao);
	}

	@Override
	public boolean handleFallDamage(float distancia, float multiplicador, DamageSource fonte) {
		if (parte(Encaixe.PERNAS) == Material.BLAZE || encanto() == Encanto.VELOCIDADE) return false;
		return super.handleFallDamage(distancia, multiplicador, fonte);
	}

	@Override
	public boolean canBeLeashed() {
		return !isDormente() && super.canBeLeashed();
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		for (ItemStack s : mochila.clearToList()) dropStack(s);
		if (temBau()) dropStack(new ItemStack(Items.CHEST));
		dataTracker.set(BAU, false);
	}

	@Override
	public boolean isClimbing() {
		return (parte(Encaixe.PERNAS) == Material.ARANHA && horizontalCollision && !isDormente()) || super.isClimbing();
	}

	// ---------- Interação ----------

	@Override
	public ActionResult interactMob(PlayerEntity jogador, Hand mao) {
		if (isDormente() || !isOwner(jogador)) return ActionResult.PASS;
		ItemStack stack = jogador.getStackInHand(mao);
		if (stack.getItem() instanceof CetroItem) return ActionResult.PASS;   // o cetro cuida disso
		boolean cliente = getWorld().isClient();
		if (stack.isOf(Items.ROTTEN_FLESH) && getHealth() < getMaxHealth()) {
			if (!cliente) {
				heal(4);
				stack.decrementUnlessCreative(1, jogador);
				((ServerWorld) getWorld()).spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 6, 0.3, 0.4, 0.3, 0);
				playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.8f, 0.7f);
			}
			return ActionResult.success(cliente);
		}
		// Shift + tesoura: descostura (devolve partes, ferramenta e o baú com tudo)
		if (stack.isOf(Items.SHEARS) && jogador.isSneaking()) {
			if (!cliente) {
				dropInventory();
				ItemStack ferramenta = getMainHandStack();
				if (!ferramenta.isEmpty()) dropStack(ferramenta.copy());
				equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
				desmanchar();
				jogador.sendMessage(Text.translatable("mensagem.magia.costurado.desmanchado").formatted(Formatting.GRAY), true);
			}
			return ActionResult.success(cliente);
		}
		// Baú: vira a mochila nas costas
		if (stack.isOf(Items.CHEST) && !temBau()) {
			if (!cliente) {
				dataTracker.set(BAU, true);
				stack.decrementUnlessCreative(1, jogador);
				playSound(SoundEvents.ENTITY_DONKEY_CHEST, 1f, 0.8f);
				jogador.sendMessage(Text.translatable("mensagem.magia.costurado.bau").formatted(Formatting.GRAY), true);
			}
			return ActionResult.success(cliente);
		}
		// Ferramentas e espadas: troca com a que ele está segurando
		if (ferramenta(stack)) {
			if (!cliente) {
				ItemStack antiga = getMainHandStack().copy();
				equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, stack.copyWithCount(1));
				stack.decrementUnlessCreative(1, jogador);
				if (!antiga.isEmpty() && !jogador.giveItemStack(antiga)) dropStack(antiga);
				playSound(SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), 1f, 0.9f);
			}
			return ActionResult.success(cliente);
		}
		if (stack.isEmpty()) {
			if (!cliente) {
				if (jogador.isSneaking() && temBau()) {
					jogador.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory(
							(id, inv, j) -> net.minecraft.screen.GenericContainerScreenHandler.createGeneric9x3(id, inv, mochila),
							Text.translatable("tela.magia.mochila", getDisplayName())));
				} else if (!getMainHandStack().isEmpty()) {
					// mão vazia: pega a ferramenta de volta
					jogador.setStackInHand(mao, getMainHandStack().copy());
					equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					trabalho.parar();
				} else {
					boolean ficar = !isSitting();
					setSitting(ficar);
					setInSittingPose(ficar);
					getNavigation().stop();
					setTarget(null);
					jogador.sendMessage(Text.translatable(ficar ? "mensagem.magia.costurado.ficar" : "mensagem.magia.costurado.seguir")
							.formatted(Formatting.GRAY), true);
				}
			}
			return ActionResult.success(cliente);
		}
		return ActionResult.PASS;
	}

	public static boolean ferramenta(ItemStack s) {
		return s.isIn(net.minecraft.registry.tag.ItemTags.PICKAXES) || s.isIn(net.minecraft.registry.tag.ItemTags.HOES)
				|| s.isIn(net.minecraft.registry.tag.ItemTags.SWORDS) || s.isIn(net.minecraft.registry.tag.ItemTags.AXES);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Override
	public PassiveEntity createChild(ServerWorld mundo, PassiveEntity outro) {
		return null;
	}

	// ---------- Sons ----------

	@Override
	protected SoundEvent getAmbientSound() {
		return isDormente() ? null : SoundEvents.ENTITY_ZOMBIE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return SoundEvents.ENTITY_ZOMBIE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ZOMBIE_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.75f;
	}

	// ---------- Salvar ----------

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		for (Encaixe e : Encaixe.values()) nbt.putString("Parte_" + e.id, parte(e).id);
		nbt.putBoolean("Dormente", isDormente());
		if (encanto() != null) nbt.putString("Encanto", encanto().id);
		nbt.putString("Ordem", ordem().id);
		nbt.putBoolean("Bau", temBau());
		nbt.put("Mochila", mochila.toNbtList(getRegistryManager()));
		trabalho.salvar(nbt);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		for (Encaixe e : Encaixe.values()) {
			String id = nbt.getString("Parte_" + e.id);
			for (Material m : Material.values()) if (m.id.equals(id)) dataTracker.set(dado(e), (byte) m.ordinal());
		}
		dataTracker.set(DORMENTE, nbt.getBoolean("Dormente"));
		for (Encanto e : Encanto.values()) if (e.id.equals(nbt.getString("Encanto"))) dataTracker.set(ENCANTO, (byte) e.ordinal());
		for (Ordem o : Ordem.values()) if (o.id.equals(nbt.getString("Ordem"))) setOrdem(o);
		dataTracker.set(BAU, nbt.getBoolean("Bau"));
		mochila.readNbtList(nbt.getList("Mochila", net.minecraft.nbt.NbtElement.COMPOUND_TYPE), getRegistryManager());
		trabalho.carregar(nbt);
		if (ordem() == Ordem.POSTO && trabalho.posto != null) setPositionTarget(trabalho.posto, 8);
		aplicarCorpo(false);
	}
}
