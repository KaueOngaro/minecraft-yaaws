package com.magia.altar;

import com.magia.altar.ReceitasDoAltar.Resultado;
import com.magia.altar.ReceitasDoAltar.Situacao;
import com.magia.bloco.ModBlocks;
import com.magia.feitico.Feitico;
import com.magia.item.GrimorioItem;
import com.magia.item.ModComponents;
import com.magia.tela.ModTelas;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A lógica do Altar Arcano: grimório + reagentes + tinta → feitiço escrito no grimório.
 */
public class AltarScreenHandler extends ScreenHandler {
	public static final int GRIMORIO = 0, INGREDIENTE_1 = 1, INGREDIENTE_4 = 4, TINTA = 5;
	private static final int INVENTARIO_INICIO = 6, INVENTARIO_FIM = 42, BARRA_INICIO = 33;
	public static final int BOTAO_ESCREVER = 0;

	private final ScreenHandlerContext contexto;
	private final SimpleInventory entradas = new SimpleInventory(6) {
		@Override
		public void markDirty() {
			super.markDirty();
			onContentChanged(this);
		}
	};

	public AltarScreenHandler(int syncId, PlayerInventory inventario) {
		this(syncId, inventario, ScreenHandlerContext.EMPTY);
	}

	public AltarScreenHandler(int syncId, PlayerInventory inventario, ScreenHandlerContext contexto) {
		super(ModTelas.ALTAR, syncId);
		this.contexto = contexto;

		// Círculo ritual (centro em 78, 45): grimório no meio, reagentes em cima, direita, baixo e esquerda
		addSlot(new SlotFiltrado(entradas, GRIMORIO, 70, 37, s -> s.getItem() instanceof GrimorioItem, 1));
		addSlot(new SlotFiltrado(entradas, 1, 70, 14, s -> !(s.getItem() instanceof GrimorioItem), 64));
		addSlot(new SlotFiltrado(entradas, 2, 93, 37, s -> !(s.getItem() instanceof GrimorioItem), 64));
		addSlot(new SlotFiltrado(entradas, 3, 70, 60, s -> !(s.getItem() instanceof GrimorioItem), 64));
		addSlot(new SlotFiltrado(entradas, 4, 47, 37, s -> !(s.getItem() instanceof GrimorioItem), 64));
		// Tinteiro à direita
		addSlot(new SlotFiltrado(entradas, TINTA, 133, 26, s -> s.isOf(ReceitasDoAltar.TINTA), 64));

		for (int linha = 0; linha < 3; linha++) {
			for (int coluna = 0; coluna < 9; coluna++) {
				addSlot(new Slot(inventario, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18));
			}
		}
		for (int coluna = 0; coluna < 9; coluna++) {
			addSlot(new Slot(inventario, coluna, 8 + coluna * 18, 142));
		}
	}

	/** O que o altar acha do conteúdo atual (usado na prévia e ao escrever). */
	public Resultado avaliar() {
		List<ItemStack> ingredientes = new ArrayList<>();
		for (int i = INGREDIENTE_1; i <= INGREDIENTE_4; i++) ingredientes.add(entradas.getStack(i));
		return ReceitasDoAltar.avaliar(entradas.getStack(GRIMORIO), ingredientes, entradas.getStack(TINTA));
	}

	public ItemStack grimorio() {
		return entradas.getStack(GRIMORIO);
	}

	@Override
	public boolean onButtonClick(PlayerEntity jogador, int botao) {
		if (botao != BOTAO_ESCREVER) return false;
		Resultado r = avaliar();
		if (r.situacao() != Situacao.PRONTO) return false;
		Feitico feitico = r.feitico();

		// Gasta os reagentes e a tinta
		for (Map.Entry<Item, Integer> gasto : r.necessario().entrySet()) {
			int falta = gasto.getValue();
			for (int i = INGREDIENTE_1; i <= INGREDIENTE_4 && falta > 0; i++) {
				ItemStack stack = entradas.getStack(i);
				if (stack.isOf(gasto.getKey())) {
					int tira = Math.min(falta, stack.getCount());
					stack.decrement(tira);
					falta -= tira;
				}
			}
		}
		entradas.getStack(TINTA).decrement(ReceitasDoAltar.TINTA_POR_FEITICO);

		// Escreve no grimório
		ItemStack grimorio = entradas.getStack(GRIMORIO);
		grimorio.set(ModComponents.GRIMORIO, GrimorioItem.dados(grimorio).com(feitico));
		entradas.markDirty();

		jogador.sendMessage(Text.translatable("mensagem.magia.feitico_escrito", feitico.nome()).formatted(Formatting.GRAY), true);
		ritual();
		return true;
	}

	/** Efeitos do ritual no bloco do altar. */
	private void ritual() {
		contexto.run((world, pos) -> {
			if (!(world instanceof ServerWorld mundo)) return;
			double x = pos.getX() + 0.5, y = pos.getY() + 1.1, z = pos.getZ() + 0.5;
			mundo.spawnParticles(ParticleTypes.ENCHANT, x, y + 0.5, z, 120, 0.8, 0.6, 0.8, 0.6);
			mundo.spawnParticles(ParticleTypes.END_ROD, x, y, z, 25, 0.1, 0.4, 0.1, 0.08);
			mundo.spawnParticles(ParticleTypes.WITCH, x, y, z, 30, 0.5, 0.3, 0.5, 0.1);
			mundo.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1f, 0.8f);
			mundo.playSound(null, pos, SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.BLOCKS, 0.6f, 1.3f);
			mundo.playSound(null, pos, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1f, 1f);
		});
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
			boolean moveu;
			if (stack.getItem() instanceof GrimorioItem) moveu = insertItem(stack, GRIMORIO, GRIMORIO + 1, false);
			else if (stack.isOf(ReceitasDoAltar.TINTA)) moveu = insertItem(stack, TINTA, TINTA + 1, false);
			else moveu = insertItem(stack, INGREDIENTE_1, INGREDIENTE_4 + 1, false);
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
		return canUse(contexto, jogador, ModBlocks.ALTAR);
	}

	private static class SlotFiltrado extends Slot {
		private final Predicate<ItemStack> filtro;
		private final int maximo;

		SlotFiltrado(Inventory inventario, int indice, int x, int y, Predicate<ItemStack> filtro, int maximo) {
			super(inventario, indice, x, y);
			this.filtro = filtro;
			this.maximo = maximo;
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return filtro.test(stack);
		}

		@Override
		public int getMaxItemCount() {
			return maximo;
		}
	}
}
