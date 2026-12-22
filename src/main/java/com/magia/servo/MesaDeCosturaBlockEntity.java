package com.magia.servo;

import com.magia.bloco.ModBlocks;
import com.magia.entity.ModEntities;
import com.magia.servo.Material.Encaixe;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * O "forno" da Mesa de Costura, na cabeceira.
 * Encaixes: cabeça, tronco, braços e pernas (o material de cada parte).
 * Potes: carne podre, ossos e linha, gastos a cada parte construída, como carvão.
 * Uma parte por vez é construída e aparece deitada na mesa; com as 4 prontas, o corpo fica
 * esperando um feitiço de Necromancia.
 */
public class MesaDeCosturaBlockEntity extends BlockEntity implements NamedScreenHandlerFactory {
	public static final int POTE_CARNE = 4, POTE_OSSO = 5, POTE_LINHA = 6, ENCANTO = 7, TAMANHO = 8;
	/** Quanto cada parte gasta dos potes. */
	public static final int GASTO_CARNE = 2, GASTO_OSSO = 2, GASTO_LINHA = 1;
	/** Quanto tempo leva para construir uma parte (em ticks; 20 = 1 segundo). */
	public static final int TEMPO = 100;
	/** Propriedades sincronizadas com a tela: progresso, parte em construção, 4 partes prontas, mesa ocupada. */
	public static final int P_PROGRESSO = 0, P_ATUAL = 1, P_PRONTA = 2, P_OCUPADA = 6, N_PROPRIEDADES = 7;

	public final SimpleInventory inventario = new SimpleInventory(TAMANHO) {
		@Override
		public void markDirty() {
			super.markDirty();
			sincronizar();
		}
	};
	private int progresso = 0;
	/** Encaixe sendo construído (-1 = nenhum) e de que material. */
	private int atual = -1, materialAtual = 0;
	/** Material de cada parte pronta (ordinal + 1; 0 = ainda não). */
	private final int[] prontas = new int[4];
	private boolean ocupada = false;

	private final PropertyDelegate propriedades = new PropertyDelegate() {
		@Override
		public int get(int i) {
			return switch (i) {
				case P_PROGRESSO -> progresso;
				case P_ATUAL -> atual;
				case P_OCUPADA -> ocupada ? 1 : 0;
				default -> i >= P_PRONTA && i < P_PRONTA + 4 ? prontas[i - P_PRONTA] : 0;
			};
		}

		@Override
		public void set(int i, int valor) {
		}

		@Override
		public int size() {
			return N_PROPRIEDADES;
		}
	};

	public MesaDeCosturaBlockEntity(BlockPos pos, BlockState estado) {
		super(ModBlocks.MESA_DE_COSTURA_ENTIDADE, pos, estado);
	}

	// ---------- Para o desenho ----------

	/** Material da parte pronta (null se ainda não foi feita). */
	public Material pronta(Encaixe e) {
		int v = prontas[e.ordinal()];
		return v == 0 ? null : Material.values()[v - 1];
	}

	public int atual() {
		return atual;
	}

	public Material materialAtual() {
		return Material.values()[materialAtual];
	}

	public float fracao() {
		return progresso / (float) TEMPO;
	}

	/** Ponto do meio da mesa (entre as duas metades), em coordenadas do mundo. */
	public Vec3d meio() {
		Direction paraOPe = getCachedState().get(MesaDeCosturaBlock.FACING).getOpposite();
		return Vec3d.ofBottomCenter(pos).add(paraOPe.getOffsetX() * 0.5, MesaDeCosturaBlock.ALTURA, paraOPe.getOffsetZ() * 0.5);
	}

	/** Giro do corpo deitado: os pés apontam para o pé da mesa. */
	public float giro() {
		return getCachedState().get(MesaDeCosturaBlock.FACING).getOpposite().asRotation();
	}

	// ---------- Lógica ----------

	public void tick(World mundo, BlockPos pos, BlockState estado) {
		if (!(mundo instanceof ServerWorld sw)) return;
		if (atual >= 0) {
			progresso++;
			if (progresso % 20 == 0) {
				Vec3d m = meio();
				sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y + 0.2, m.z, 6, 0.3, 0.05, 0.6, 0.1);
				sw.playSound(null, pos, SoundEvents.BLOCK_WOOL_HIT, SoundCategory.BLOCKS, 0.5f, 0.6f + sw.random.nextFloat() * 0.4f);
			}
			if (progresso >= TEMPO) {
				prontas[atual] = materialAtual + 1;
				atual = -1;
				progresso = 0;
				sw.playSound(null, pos, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.BLOCKS, 0.6f, 0.9f);
				sincronizar();
			}
			return;
		}
		if (mundo.getTime() % 10 != 0) return;
		boolean temCorpo = corpoNaMesa(sw);
		if (temCorpo != ocupada) {
			ocupada = temCorpo;
			sincronizar();
		}
		if (ocupada) return;
		if (todasProntas()) {
			completar(sw);
			return;
		}
		// Começa a próxima parte que tem material e combustível
		for (Encaixe e : Encaixe.values()) {
			if (prontas[e.ordinal()] != 0) continue;
			ItemStack s = inventario.getStack(e.ordinal());
			Material m = Material.de(s);
			if (m == null || s.getCount() < m.quantidade || !temCombustivel()) continue;
			s.decrement(m.quantidade);
			inventario.getStack(POTE_CARNE).decrement(GASTO_CARNE);
			inventario.getStack(POTE_OSSO).decrement(GASTO_OSSO);
			inventario.getStack(POTE_LINHA).decrement(GASTO_LINHA);
			atual = e.ordinal();
			materialAtual = m.ordinal();
			progresso = 0;
			sw.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.6f, 0.7f);
			inventario.markDirty();
			return;
		}
	}

	/**
	 * Descostura uma parte pronta (ou a que está sendo feita): o material volta para o jogador.
	 * O combustível dos potes já gasto não volta.
	 */
	public boolean descosturar(Encaixe e, PlayerEntity jogador) {
		Material m;
		if (atual == e.ordinal()) {
			m = materialAtual();
			atual = -1;
			progresso = 0;
		} else {
			m = pronta(e);
			if (m == null) return false;
			prontas[e.ordinal()] = 0;
		}
		ItemStack volta = new ItemStack(m.item, m.quantidade);
		if (!jogador.giveItemStack(volta)) jogador.dropItem(volta, false);
		if (world instanceof ServerWorld sw) {
			Vec3d c = meio();
			sw.spawnParticles(ParticleTypes.POOF, c.x, c.y + 0.3, c.z, 12, 0.3, 0.1, 0.6, 0.02);
			sw.playSound(null, pos, SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.BLOCKS, 1f, 0.8f);
		}
		sincronizar();
		return true;
	}

	public boolean temCombustivel() {
		return inventario.getStack(POTE_CARNE).isOf(Items.ROTTEN_FLESH) && inventario.getStack(POTE_CARNE).getCount() >= GASTO_CARNE
				&& inventario.getStack(POTE_OSSO).isOf(Items.BONE) && inventario.getStack(POTE_OSSO).getCount() >= GASTO_OSSO
				&& inventario.getStack(POTE_LINHA).isOf(Items.STRING) && inventario.getStack(POTE_LINHA).getCount() >= GASTO_LINHA;
	}

	private boolean todasProntas() {
		for (int p : prontas) if (p == 0) return false;
		return true;
	}

	private boolean corpoNaMesa(ServerWorld mundo) {
		Vec3d m = meio();
		return !mundo.getEntitiesByClass(ServoCosturadoEntity.class, new Box(m, m).expand(1.0, 0.6, 1.0), ServoCosturadoEntity::isDormente).isEmpty();
	}

	/** As 4 partes prontas viram um corpo deitado, esperando o feitiço. */
	private void completar(ServerWorld mundo) {
		ServoCosturadoEntity corpo = ModEntities.SERVO_COSTURADO.create(mundo);
		if (corpo == null) return;
		corpo.montar(pronta(Encaixe.CABECA), pronta(Encaixe.TRONCO), pronta(Encaixe.BRACOS), pronta(Encaixe.PERNAS));
		// modificador opcional: gasto quando o corpo fica pronto
		Encanto encanto = Encanto.de(inventario.getStack(ENCANTO));
		if (encanto != null) {
			inventario.getStack(ENCANTO).decrement(1);
			corpo.setEncanto(encanto);
			mundo.spawnParticles(ParticleTypes.ENCHANT, meio().x, meio().y + 0.5, meio().z, 40, 0.4, 0.3, 0.8, 0.5);
		}
		Vec3d m = meio();
		corpo.refreshPositionAndAngles(m.x, m.y, m.z, giro(), 0);
		corpo.setBodyYaw(giro());
		corpo.setHeadYaw(giro());
		mundo.spawnEntity(corpo);
		java.util.Arrays.fill(prontas, 0);
		ocupada = true;
		mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y + 0.2, m.z, 40, 0.4, 0.1, 0.8, 0.2);
		mundo.spawnParticles(ParticleTypes.SMOKE, m.x, m.y + 0.2, m.z, 15, 0.3, 0.1, 0.7, 0.01);
		mundo.playSound(null, pos, SoundEvents.ENTITY_ZOMBIE_VILLAGER_CONVERTED, SoundCategory.BLOCKS, 0.7f, 0.8f);
		sincronizar();
	}

	public void sincronizar() {
		markDirty();
		if (world != null && !world.isClient()) world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
	}

	// ---------- Tela ----------

	@Override
	public Text getDisplayName() {
		return Text.translatable("block.magia.mesa_de_costura");
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inventarioDoJogador, PlayerEntity jogador) {
		return new MesaDeCosturaScreenHandler(syncId, inventarioDoJogador, inventario, propriedades, ScreenHandlerContext.create(world, pos));
	}

	// ---------- Salvar e mandar para o cliente ----------

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.writeNbt(nbt, registros);
		Inventories.writeNbt(nbt, inventario.getHeldStacks(), registros);
		nbt.putInt("Progresso", progresso);
		nbt.putInt("Atual", atual);
		nbt.putInt("MaterialAtual", materialAtual);
		nbt.putIntArray("Prontas", prontas);
		nbt.putBoolean("Ocupada", ocupada);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.readNbt(nbt, registros);
		inventario.getHeldStacks().clear();
		Inventories.readNbt(nbt, inventario.getHeldStacks(), registros);
		progresso = nbt.getInt("Progresso");
		atual = nbt.contains("Atual") ? nbt.getInt("Atual") : -1;
		materialAtual = nbt.getInt("MaterialAtual");
		int[] p = nbt.getIntArray("Prontas");
		for (int i = 0; i < 4; i++) prontas[i] = i < p.length ? p[i] : 0;
		ocupada = nbt.getBoolean("Ocupada");
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	@Override
	public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registros) {
		return createNbt(registros);
	}
}
