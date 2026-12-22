package com.magia.servo;

import com.magia.bloco.ModBlocks;
import com.magia.entity.ModEntities;
import com.magia.servo.Material.Encaixe;
import com.magia.tela.ModTelas;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;

import java.util.Locale;
import java.util.function.Predicate;

/**
 * A lógica da Mesa de Costura: cabeça + tronco + braços + pernas (drops de mobs) + linha
 * → um corpo costurado deitado em cima da mesa.
 */
public class MesaDeCosturaScreenHandler extends ScreenHandler {
	public static final int CABECA = 0, TRONCO = 1, BRACOS = 2, PERNAS = 3, LINHA = 4;
	public static final int LINHA_POR_CORPO = 4;
	private static final int INVENTARIO_INICIO = 5, INVENTARIO_FIM = 41, BARRA_INICIO = 32;
	public static final int BOTAO_COSTURAR = 0;

	public enum Situacao {
		FALTA_PARTE, POUCO_MATERIAL, SEM_LINHA, PRONTO;

		public String chave() {
			return "costura.magia.situacao." + name().toLowerCase(Locale.ROOT);
		}
	}

	private final ScreenHandlerContext contexto;
	private final SimpleInventory entradas = new SimpleInventory(5) {
		@Override
		public void markDirty() {
			super.markDirty();
			onContentChanged(this);
		}
	};

	public MesaDeCosturaScreenHandler(int syncId, PlayerInventory inventario) {
		this(syncId, inventario, ScreenHandlerContext.EMPTY);
	}

	public MesaDeCosturaScreenHandler(int syncId, PlayerInventory inventario, ScreenHandlerContext contexto) {
		super(ModTelas.MESA_DE_COSTURA, syncId);
		this.contexto = contexto;
		Predicate<ItemStack> parte = s -> Material.de(s) != null;
		addSlot(new SlotFiltrado(entradas, CABECA, 39, 9, parte));
		addSlot(new SlotFiltrado(entradas, TRONCO, 39, 31, parte));
		addSlot(new SlotFiltrado(entradas, BRACOS, 17, 31, parte));
		addSlot(new SlotFiltrado(entradas, PERNAS, 39, 53, parte));
		addSlot(new SlotFiltrado(entradas, LINHA, 72, 53, s -> s.isOf(Items.STRING)));

		for (int linha = 0; linha < 3; linha++) {
			for (int coluna = 0; coluna < 9; coluna++) {
				addSlot(new Slot(inventario, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18));
			}
		}
		for (int coluna = 0; coluna < 9; coluna++) {
			addSlot(new Slot(inventario, coluna, 8 + coluna * 18, 142));
		}
	}

	public static int slotDe(Encaixe e) {
		return e.ordinal();
	}

	/** O material colocado num encaixe (null se vazio). */
	public Material parte(Encaixe e) {
		return Material.de(entradas.getStack(slotDe(e)));
	}

	public Situacao avaliar() {
		for (Encaixe e : Encaixe.values()) {
			if (parte(e) == null) return Situacao.FALTA_PARTE;
		}
		for (Encaixe e : Encaixe.values()) {
			if (entradas.getStack(slotDe(e)).getCount() < parte(e).quantidade) return Situacao.POUCO_MATERIAL;
		}
		if (entradas.getStack(LINHA).getCount() < LINHA_POR_CORPO) return Situacao.SEM_LINHA;
		return Situacao.PRONTO;
	}

	@Override
	public boolean onButtonClick(PlayerEntity jogador, int botao) {
		if (botao != BOTAO_COSTURAR || avaliar() != Situacao.PRONTO) return false;
		if (jogador.getWorld().isClient()) return true;
		final boolean[] feito = {false};
		contexto.run((world, pos) -> {
			if (!(world instanceof ServerWorld mundo)) return;
			Box emCima = new Box(pos.up()).expand(0.2, 0.5, 0.2);
			if (!mundo.getEntitiesByClass(ServoCosturadoEntity.class, emCima, ServoCosturadoEntity::isDormente).isEmpty()) {
				jogador.sendMessage(Text.translatable("costura.magia.ocupada").formatted(Formatting.RED), true);
				return;
			}
			ServoCosturadoEntity corpo = ModEntities.SERVO_COSTURADO.create(mundo);
			if (corpo == null) return;
			Material[] m = new Material[4];
			for (Encaixe e : Encaixe.values()) {
				m[e.ordinal()] = parte(e);
				entradas.getStack(slotDe(e)).decrement(parte(e).quantidade);
			}
			entradas.getStack(LINHA).decrement(LINHA_POR_CORPO);
			corpo.montar(m[0], m[1], m[2], m[3]);
			float giro = world.getBlockState(pos).getOrEmpty(MesaDeCosturaBlock.FACING)
					.map(d -> d.rotateYClockwise().asRotation()).orElse(0f);
			corpo.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, giro, 0);
			corpo.setBodyYaw(giro);
			corpo.setHeadYaw(giro);
			mundo.spawnEntity(corpo);
			mundo.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.5, 0.2, 0.5, 0.2);
			mundo.spawnParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 15, 0.4, 0.1, 0.4, 0.01);
			mundo.playSound(null, pos, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 1f, 0.6f);
			mundo.playSound(null, pos, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.BLOCKS, 0.6f, 0.8f);
			jogador.sendMessage(Text.translatable("costura.magia.costurado").formatted(Formatting.DARK_GRAY), true);
			feito[0] = true;
		});
		if (feito[0]) entradas.markDirty();
		return feito[0];
	}

	@Override
	public ItemStack quickMove(PlayerEntity jogador, int indice) {
		Slot slot = slots.get(indice);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack stack = slot.getStack();
		ItemStack copia = stack.copy();
		if (indice < INVENTARIO_INICIO) {
			if (!insertItem(stack, INVENTARIO_INICIO, INVENTARIO_FIM, false)) return ItemStack.EMPTY;
		} else {
			boolean moveu = false;
			if (stack.isOf(Items.STRING)) moveu = insertItem(stack, LINHA, LINHA + 1, false);
			else if (Material.de(stack) != null) {
				// vai para o primeiro encaixe vazio (ou que já tenha o mesmo material)
				for (int i = CABECA; i <= PERNAS && !stack.isEmpty(); i++) {
					ItemStack ali = entradas.getStack(i);
					if (ali.isEmpty() || ItemStack.areItemsEqual(ali, stack)) moveu |= insertItem(stack, i, i + 1, false);
				}
			}
			if (!moveu) {
				if (indice < BARRA_INICIO) {
					if (!insertItem(stack, BARRA_INICIO, INVENTARIO_FIM, false)) return ItemStack.EMPTY;
				} else if (!insertItem(stack, INVENTARIO_INICIO, BARRA_INICIO, false)) {
					return ItemStack.EMPTY;
				}
			}
		}
		if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
		else slot.markDirty();
		if (stack.getCount() == copia.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(jogador, stack);
		return copia;
	}

	@Override
	public void onClosed(PlayerEntity jogador) {
		super.onClosed(jogador);
		contexto.run((world, pos) -> dropInventory(jogador, entradas));
	}

	@Override
	public boolean canUse(PlayerEntity jogador) {
		return canUse(contexto, jogador, ModBlocks.MESA_DE_COSTURA);
	}

	private static class SlotFiltrado extends Slot {
		private final Predicate<ItemStack> filtro;

		SlotFiltrado(Inventory inventario, int indice, int x, int y, Predicate<ItemStack> filtro) {
			super(inventario, indice, x, y);
			this.filtro = filtro;
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return filtro.test(stack);
		}
	}
}
