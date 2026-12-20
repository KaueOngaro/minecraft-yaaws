package com.magia.tela;

import com.magia.bloco.ModBlocks;
import com.magia.essencia.Essencias;
import com.magia.item.BastaoItem;
import com.magia.item.EssenciaItem;
import com.magia.item.ModComponents;
import com.magia.item.VarinhaItem;
import com.magia.varinha.Gema;
import com.magia.varinha.Madeira;
import com.magia.varinha.VarinhaData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import net.minecraft.util.Identifier;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A lógica da Bancada do Artífice.
 *
 * Entalhar:  Tronco → Bastões
 * Montar:    Gema + Ponta + Cabo (+ Núcleo opcional) → Varinha nova
 * Trocar:    Varinha pronta + peça(s) nova(s) → Varinha com as peças trocadas (as velhas voltam para você)
 * Desmontar: Varinha pronta + botão "Desmontar" → peças nos espaços
 */
public class BancadaScreenHandler extends ScreenHandler {
	// Números de cada espaço
	public static final int TRONCO = 0, GEMA = 1, PONTA = 2, CABO = 3, VARINHA = 4, NUCLEO = 5;
	public static final int RESULTADO_BASTAO = 6, RESULTADO_VARINHA = 7;
	private static final int INVENTARIO_INICIO = 8, INVENTARIO_FIM = 44, BARRA_INICIO = 35;

	public static final int BOTAO_DESMONTAR = 0;
	/** Na bancada, cada tronco rende 2 bastões (o dobro da mesa de trabalho). */
	public static final int BASTOES_POR_TRONCO = 2;

	private final ScreenHandlerContext contexto;
	private final SimpleInventory entradas = new SimpleInventory(6) {
		@Override
		public void markDirty() {
			super.markDirty();
			onContentChanged(this);
		}
	};
	private final CraftingResultInventory resultadoBastao = new CraftingResultInventory();
	private final CraftingResultInventory resultadoVarinha = new CraftingResultInventory();

	/** Usado no cliente (tela). */
	public BancadaScreenHandler(int syncId, PlayerInventory inventario) {
		this(syncId, inventario, ScreenHandlerContext.EMPTY);
	}

	/** Usado no servidor (sabe onde a bancada está). */
	public BancadaScreenHandler(int syncId, PlayerInventory inventario, ScreenHandlerContext contexto) {
		super(ModTelas.BANCADA, syncId);
		this.contexto = contexto;

		addSlot(new SlotFiltrado(entradas, TRONCO, 17, 22, s -> Madeira.doTronco(s) != null, 64));
		addSlot(new SlotFiltrado(entradas, GEMA, 104, 20, s -> Gema.doItem(s) != null, 64));
		addSlot(new SlotFiltrado(entradas, PONTA, 86, 38, s -> s.getItem() instanceof BastaoItem, 64));
		addSlot(new SlotFiltrado(entradas, CABO, 68, 56, s -> s.getItem() instanceof BastaoItem, 64));
		addSlot(new SlotFiltrado(entradas, VARINHA, 58, 20, s -> s.getItem() instanceof VarinhaItem, 1));
		addSlot(new SlotFiltrado(entradas, NUCLEO, 104, 56, s -> EssenciaItem.essencia(s).isPresent(), 64));
		addSlot(new SlotResultado(resultadoBastao, 17, 56, this::pegouBastao));
		addSlot(new SlotResultado(resultadoVarinha, 142, 38, this::pegouVarinha));

		// Inventário do jogador
		for (int linha = 0; linha < 3; linha++) {
			for (int coluna = 0; coluna < 9; coluna++) {
				addSlot(new Slot(inventario, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18));
			}
		}
		for (int coluna = 0; coluna < 9; coluna++) {
			addSlot(new Slot(inventario, coluna, 8 + coluna * 18, 142));
		}
	}

	// ---------- Calcular os resultados ----------

	@Override
	public void onContentChanged(Inventory inventario) {
		// Só o servidor calcula; o resultado é mandado para a tela automaticamente
		contexto.run((world, pos) -> calcular());
		super.onContentChanged(inventario);
	}

	private void calcular() {
		Madeira madeira = Madeira.doTronco(entradas.getStack(TRONCO));
		resultadoBastao.setStack(0, madeira == null ? ItemStack.EMPTY : BastaoItem.criar(madeira, BASTOES_POR_TRONCO));
		resultadoVarinha.setStack(0, montar());
	}

	private Madeira madeiraNoEspaco(int espaco) {
		ItemStack stack = entradas.getStack(espaco);
		return stack.getItem() instanceof BastaoItem ? BastaoItem.madeira(stack) : null;
	}

	private ItemStack montar() {
		ItemStack base = entradas.getStack(VARINHA);
		Gema gema = Gema.doItem(entradas.getStack(GEMA));
		Madeira ponta = madeiraNoEspaco(PONTA);
		Madeira cabo = madeiraNoEspaco(CABO);
		Optional<Identifier> nucleo = EssenciaItem.essencia(entradas.getStack(NUCLEO)).map(Essencias.Essencia::id);

		if (base.isEmpty()) {
			// Montar uma varinha nova: precisa das 3 peças (núcleo é opcional)
			if (gema == null || ponta == null || cabo == null) return ItemStack.EMPTY;
			return VarinhaItem.criar(new VarinhaData(cabo, ponta, gema, nucleo));
		}

		// Trocar peças de uma varinha pronta
		if (gema == null && ponta == null && cabo == null && nucleo.isEmpty()) return ItemStack.EMPTY;
		VarinhaData antes = VarinhaItem.dados(base);
		VarinhaData depois = new VarinhaData(
				cabo != null ? cabo : antes.cabo(),
				ponta != null ? ponta : antes.ponta(),
				gema != null ? gema : antes.gema(),
				nucleo.isPresent() ? nucleo : antes.nucleo());
		if (depois.equals(antes)) return ItemStack.EMPTY;

		ItemStack resultado = base.copyWithCount(1);  // mantém nome da bigorna, encantamentos etc.
		resultado.set(ModComponents.VARINHA, depois);
		return resultado;
	}

	// ---------- Quando o jogador pega um resultado ----------

	private void pegouBastao(PlayerEntity jogador) {
		entradas.getStack(TRONCO).decrement(1);
		entradas.markDirty();
		tocar(SoundEvents.UI_STONECUTTER_TAKE_RESULT);
	}

	private void pegouVarinha(PlayerEntity jogador) {
		ItemStack base = entradas.getStack(VARINHA);
		if (!base.isEmpty()) {
			// Trocando peças: as peças velhas voltam para o jogador
			VarinhaData antes = VarinhaItem.dados(base);
			if (!entradas.getStack(GEMA).isEmpty()) devolver(jogador, new ItemStack(antes.gema().item));
			if (!entradas.getStack(PONTA).isEmpty()) devolver(jogador, BastaoItem.criar(antes.ponta(), 1));
			if (!entradas.getStack(CABO).isEmpty()) devolver(jogador, BastaoItem.criar(antes.cabo(), 1));
			if (!entradas.getStack(NUCLEO).isEmpty()) {
				antes.essencia().ifPresent(e -> devolver(jogador, EssenciaItem.criar(e, 1)));
			}
			base.decrement(1);
		}
		entradas.getStack(GEMA).decrement(1);
		entradas.getStack(PONTA).decrement(1);
		entradas.getStack(CABO).decrement(1);
		entradas.getStack(NUCLEO).decrement(1);
		entradas.markDirty();
		tocar(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE);
	}

	private void devolver(PlayerEntity jogador, ItemStack stack) {
		if (!jogador.getWorld().isClient()) {
			jogador.getInventory().offerOrDrop(stack);
		}
	}

	// ---------- Botão Desmontar ----------

	/** Dá para desmontar quando tem uma varinha e os espaços de peças estão vazios. */
	public boolean podeDesmontar() {
		return getSlot(VARINHA).hasStack()
				&& !getSlot(GEMA).hasStack() && !getSlot(PONTA).hasStack() && !getSlot(CABO).hasStack()
				&& !getSlot(NUCLEO).hasStack();
	}

	@Override
	public boolean onButtonClick(PlayerEntity jogador, int botao) {
		if (botao != BOTAO_DESMONTAR || !podeDesmontar()) return false;
		VarinhaData d = VarinhaItem.dados(entradas.getStack(VARINHA));
		entradas.setStack(GEMA, new ItemStack(d.gema().item));
		entradas.setStack(PONTA, BastaoItem.criar(d.ponta(), 1));
		entradas.setStack(CABO, BastaoItem.criar(d.cabo(), 1));
		d.essencia().ifPresent(e -> entradas.setStack(NUCLEO, EssenciaItem.criar(e, 1)));
		entradas.setStack(VARINHA, ItemStack.EMPTY);
		tocar(SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM);
		return true;
	}

	// ---------- Shift + clique ----------

	@Override
	public ItemStack quickMove(PlayerEntity jogador, int indice) {
		Slot slot = slots.get(indice);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack stack = slot.getStack();
		ItemStack copia = stack.copy();

		if (indice == RESULTADO_BASTAO || indice == RESULTADO_VARINHA) {
			if (!insertItem(stack, INVENTARIO_INICIO, INVENTARIO_FIM, true)) return ItemStack.EMPTY;
			slot.onQuickTransfer(stack, copia);
		} else if (indice < INVENTARIO_INICIO) {
			if (!insertItem(stack, INVENTARIO_INICIO, INVENTARIO_FIM, false)) return ItemStack.EMPTY;
		} else {
			int destino = destino(stack);
			boolean moveu = destino >= 0 && insertItem(stack, destino, destino + 1, false);
			if (!moveu) {
				// Sem espaço certo: troca entre inventário e barra de itens
				if (indice < BARRA_INICIO) {
					if (!insertItem(stack, BARRA_INICIO, INVENTARIO_FIM, false)) return ItemStack.EMPTY;
				} else if (!insertItem(stack, INVENTARIO_INICIO, BARRA_INICIO, false)) {
					return ItemStack.EMPTY;
				}
			}
		}

		if (stack.isEmpty()) {
			slot.setStack(ItemStack.EMPTY);
		} else {
			slot.markDirty();
		}
		if (stack.getCount() == copia.getCount()) return ItemStack.EMPTY;
		slot.onTakeItem(jogador, stack);
		return copia;
	}

	/** Para qual espaço da bancada um item vai com shift + clique. */
	private int destino(ItemStack stack) {
		if (Madeira.doTronco(stack) != null) return TRONCO;
		if (Gema.doItem(stack) != null) return GEMA;
		if (stack.getItem() instanceof VarinhaItem) return VARINHA;
		if (stack.getItem() instanceof EssenciaItem) return NUCLEO;
		if (stack.getItem() instanceof BastaoItem) return getSlot(CABO).hasStack() ? PONTA : CABO;
		return -1;
	}

	// ---------- Fechar a tela ----------

	@Override
	public void onClosed(PlayerEntity jogador) {
		super.onClosed(jogador);
		contexto.run((world, pos) -> dropInventory(jogador, entradas));
	}

	@Override
	public boolean canUse(PlayerEntity jogador) {
		return canUse(contexto, jogador, ModBlocks.BANCADA);
	}

	private void tocar(SoundEvent som) {
		contexto.run((world, pos) -> world.playSound(null, pos, som, SoundCategory.BLOCKS, 0.8f, 1.0f));
	}

	// ---------- Tipos de espaço ----------

	/** Espaço que só aceita certos itens. */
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

	/** Espaço de resultado: só dá para tirar, e tirar gasta os ingredientes. */
	private static class SlotResultado extends Slot {
		private final Consumer<PlayerEntity> aoPegar;

		SlotResultado(Inventory inventario, int x, int y, Consumer<PlayerEntity> aoPegar) {
			super(inventario, 0, x, y);
			this.aoPegar = aoPegar;
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return false;
		}

		@Override
		public void onTakeItem(PlayerEntity jogador, ItemStack stack) {
			aoPegar.accept(jogador);
			super.onTakeItem(jogador, stack);
		}
	}
}
