package com.magia.vassoura;

import com.magia.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * A vassoura em voo, com o jogador montado. Voa com a mesma física do modo criativo
 * (espaço sobe, shift desce, correr dobra a velocidade) enquanto tiver carga.
 * Como nos barcos, quem calcula o movimento é o computador de quem pilota.
 */
public class VassouraEntity extends Entity {
	private static final TrackedData<Integer> CARGA = DataTracker.registerData(VassouraEntity.class, TrackedDataHandlerRegistry.INTEGER);
	/** Deslocamento por tick a partir do qual conta como voo rápido (gasta o dobro). */
	private static final double RAPIDO = 0.7;
	/** Altura do cabo em relação aos pés da vassoura. */
	public static final double ALTURA_DO_CABO = 0.74;

	private ItemStack item = ItemStack.EMPTY;
	private int espaco = -1;      // de onde o item saiu no inventário
	private UUID dono;
	private Vec3d ultimaPos;

	// O que o piloto está apertando (só existe no computador dele)
	private float frente, lado;
	private boolean sobe, desce, correndo;

	// Suavização para quem vê de fora
	private int passos;
	private double alvoX, alvoY, alvoZ, alvoGiro;

	// Animação (só na tela)
	public float rolar, rolarAntes, empinar, empinarAntes;
	/** Por onde a cauda passou, para o rastro de luz. */
	public final Deque<Vec3d> rastro = new ArrayDeque<>();

	public VassouraEntity(EntityType<? extends VassouraEntity> tipo, World mundo) {
		super(tipo, mundo);
		setNoGravity(true);
	}

	public void guardarItem(ItemStack stack, int espaco) {
		item = stack;
		this.espaco = espaco;
		dataTracker.set(CARGA, VassouraItem.carga(stack));
	}

	public int carga() {
		return dataTracker.get(CARGA);
	}

	public void comandos(float frente, float lado, boolean sobe, boolean desce, boolean correndo) {
		this.frente = frente;
		this.lado = lado;
		this.sobe = sobe;
		this.desce = desce;
		this.correndo = correndo;
	}

	/** Shift só desmonta encostado no chão (ou na água); no ar ele serve para descer. */
	public boolean podeDesmontar() {
		return age > 10 && (pertoDoChao() || isTouchingWater());
	}

	private boolean pertoDoChao() {
		Box b = getBoundingBox();
		return !getWorld().isSpaceEmpty(this, new Box(b.minX, b.minY - 0.15, b.minZ, b.maxX, b.minY, b.maxZ));
	}

	@Override
	public void tick() {
		super.tick();
		if (isLogicalSideForUpdatingMovement()) {
			passos = 0;
			updateTrackedPosition(getX(), getY(), getZ());
			if (getWorld().isClient() && getControllingPassenger() instanceof PlayerEntity piloto) voar(piloto);
		} else if (passos > 0) {
			lerpPosAndRotation(passos, alvoX, alvoY, alvoZ, alvoGiro, 0);
			passos--;
		}
		if (getWorld().isClient()) animar();
		else servidor();
	}

	/** A mesma conta do voo do modo criativo. */
	private void voar(PlayerEntity piloto) {
		setYaw(piloto.getYaw());
		boolean vazia = carga() <= 0 && !piloto.isCreative();
		double forca = vazia ? 0.025 : correndo ? 0.1 : 0.05;
		Vec3d v = getVelocity();
		double x = lado, z = frente, n = Math.sqrt(x * x + z * z);
		if (n > 1) {
			x /= n;
			z /= n;
		}
		double sen = Math.sin(Math.toRadians(getYaw())), cos = Math.cos(Math.toRadians(getYaw()));
		double vy = vazia ? -0.12 : v.y + (sobe ? 0.15 : 0) - (desce ? 0.15 : 0);   // sem carga ela plana até o chão
		setVelocity(v.x + (x * cos - z * sen) * forca * 0.98, vy, v.z + (z * cos + x * sen) * forca * 0.98);
		move(MovementType.SELF, getVelocity());
		v = getVelocity();
		setVelocity(v.x * 0.91, v.y * 0.6, v.z * 0.91);
	}

	private void servidor() {
		if (!(getFirstPassenger() instanceof ServerPlayerEntity piloto)) {
			if (age > 2) devolver();
			return;
		}
		dono = piloto.getUuid();
		if (age == 5) piloto.sendMessage(Text.translatable("mensagem.magia.vassoura.controles"), true);
		Vec3d antes = ultimaPos == null ? getPos() : ultimaPos;
		ultimaPos = getPos();
		if (piloto.isCreative() || carga() <= 0 || pertoDoChao()) return;
		int antiga = carga(), nova = Math.max(0, antiga - (getPos().subtract(antes).horizontalLength() > RAPIDO ? 2 : 1));
		dataTracker.set(CARGA, nova);
		int aviso = 30 * 20;
		if (antiga > aviso && nova <= aviso) {
			piloto.sendMessage(Text.translatable("mensagem.magia.vassoura.acabando").formatted(Formatting.GOLD), true);
			getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1f, 0.6f);
		} else if (nova == 0) {
			piloto.sendMessage(Text.translatable("mensagem.magia.vassoura.acabou").formatted(Formatting.RED), true);
			getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.4f);
		}
	}

	/** Volta para o inventário de quem voava (ou cai no chão, se não der). */
	private void devolver() {
		if (isRemoved()) return;
		ItemStack stack = item.isEmpty() ? new ItemStack(ModItems.VASSOURA) : item.copy();
		VassouraItem.carga(stack, carga());
		item = ItemStack.EMPTY;
		ServerPlayerEntity j = dono == null || getServer() == null ? null : getServer().getPlayerManager().getPlayer(dono);
		if (j == null || !j.isAlive() || j.isSpectator()) {
			dropStack(stack);
		} else if (espaco >= 0 && espaco < j.getInventory().size() && j.getInventory().getStack(espaco).isEmpty()) {
			j.getInventory().setStack(espaco, stack);
		} else {
			j.getInventory().offerOrDrop(stack);
		}
		discard();
	}

	@Override
	public void kill() {
		if (!getWorld().isClient()) {
			removeAllPassengers();
			devolver();
		}
	}

	private void animar() {
		rolarAntes = rolar;
		empinarAntes = empinar;
		double dx = getX() - prevX, dy = getY() - prevY, dz = getZ() - prevZ;
		double vel = Math.sqrt(dx * dx + dz * dz);
		rolar += (MathHelper.clamp(MathHelper.wrapDegrees(getYaw() - prevYaw) * 1.6f, -16, 16) - rolar) * 0.2f;
		empinar += (MathHelper.clamp((float) (dy * 32), -14, 14) - empinar) * 0.25f;
		if (vel + Math.abs(dy) > 0.25) {
			double g = Math.toRadians(getYaw());
			rastro.addFirst(new Vec3d(getX() + Math.sin(g) * 1.05, getY() + ALTURA_DO_CABO, getZ() - Math.cos(g) * 1.05));
		} else if (!rastro.isEmpty()) {
			rastro.removeLast();
		}
		while (rastro.size() > 14) rastro.removeLast();
	}

	// ---------- montaria ----------

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof PlayerEntity p ? p : null;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return !hasPassengers() && e instanceof PlayerEntity;
	}

	@Override
	protected void updatePassengerPosition(Entity e, PositionUpdater ajuste) {
		super.updatePassengerPosition(e, ajuste);
		if (e instanceof LivingEntity vivo) vivo.setBodyYaw(getYaw());
	}

	@Override
	public Vec3d updatePassengerForDismount(LivingEntity e) {
		return getPos();
	}

	@Override
	public void updateTrackedPositionAndAngles(double x, double y, double z, float giro, float inclinacao, int passos) {
		alvoX = x;
		alvoY = y;
		alvoZ = z;
		alvoGiro = giro;
		this.passos = passos + 2;
	}

	@Override
	public double getLerpTargetX() {
		return passos > 0 ? alvoX : getX();
	}

	@Override
	public double getLerpTargetY() {
		return passos > 0 ? alvoY : getY();
	}

	@Override
	public double getLerpTargetZ() {
		return passos > 0 ? alvoZ : getZ();
	}

	@Override
	public float getLerpTargetYaw() {
		return passos > 0 ? (float) alvoGiro : getYaw();
	}

	@Override
	public float getStepHeight() {
		return 1f;
	}

	@Override
	protected MoveEffect getMoveEffect() {
		return MoveEffect.NONE;
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return getBoundingBox().expand(1.5);
	}

	@Override
	public ItemStack getPickBlockStack() {
		return new ItemStack(ModItems.VASSOURA);
	}

	// ---------- dados ----------

	@Override
	protected void initDataTracker(DataTracker.Builder construtor) {
		construtor.add(CARGA, VassouraItem.CARGA_MAXIMA);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		item = ItemStack.fromNbtOrEmpty(getRegistryManager(), nbt.getCompound("Item"));
		if (nbt.contains("Carga")) dataTracker.set(CARGA, nbt.getInt("Carga"));
		espaco = nbt.contains("Espaco") ? nbt.getInt("Espaco") : -1;
		if (nbt.containsUuid("Dono")) dono = nbt.getUuid("Dono");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		if (!item.isEmpty()) nbt.put("Item", item.encode(getRegistryManager()));
		nbt.putInt("Carga", carga());
		nbt.putInt("Espaco", espaco);
		if (dono != null) nbt.putUuid("Dono", dono);
	}
}
