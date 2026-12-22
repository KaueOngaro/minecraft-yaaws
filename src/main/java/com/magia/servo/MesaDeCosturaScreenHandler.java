package com.magia.servo;

import com.magia.bloco.ModBlocks;
import com.magia.servo.Material.Encaixe;
import com.magia.tela.ModTelas;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;

import java.util.Locale;
import java.util.function.Predicate;

import static com.magia.servo.MesaDeCosturaBlockEntity.*;

/**
 * A tela da Mesa de Costura: 4 encaixes de partes (em forma de corpo) e 3 potes de combustível.
 * A mesa trabalha sozinha; a tela só mostra o andamento.
 */
public class MesaDeCosturaScreenHandler extends ScreenHandler {
	private static final int INVENTARIO_INICIO = TAMANHO, INVENTARIO_FIM = TAMANHO + 36, BARRA_INICIO = TAMANHO + 27;

	public enum Situacao {
		CONSTRUINDO, OCUPADA, PRONTA, SEM_COMBUSTIVEL, FALTA_PARTE, POUCO_MATERIAL;

		public String chave() {
			return "costura.magia.situacao." + name().toLowerCase(Locale.ROOT);
		}
	}

	private final Inventory inventario;
	private final PropertyDelegate propriedades;
	private final ScreenHandlerContext contexto;

	public MesaDeCosturaScreenHandler(int syncId, PlayerInventory jogador) {
		this(syncId, jogador, new SimpleInventory(TAMANHO), new ArrayPropertyDelegate(N_PROPRIEDADES), ScreenHandlerContext.EMPTY);
	}

	public MesaDeCosturaScreenHandler(int syncId, PlayerInventory jogador, Inventory inventario, PropertyDelegate propriedades,
			ScreenHandlerContext contexto) {
		super(ModTelas.MESA_DE_COSTURA, syncId);
		this.inventario = inventario;
		this.propriedades = propriedades;
		this.contexto = contexto;
		addProperties(propriedades);

		Predicate<ItemStack> parte = s -> Material.de(s) != null;
		addSlot(new SlotFiltrado(inventario, Encaixe.CABECA.ordinal(), 39, 9, parte));
		addSlot(new SlotFiltrado(inventario, Encaixe.TRONCO.ordinal(), 39, 31, parte));
		addSlot(new SlotFiltrado(inventario, Encaixe.BRACOS.ordinal(), 17, 31, parte));
		addSlot(new SlotFiltrado(inventario, Encaixe.PERNAS.ordinal(), 39, 53, parte));
		addSlot(new SlotFiltrado(inventario, POTE_CARNE, 98, 40, s -> s.isOf(Items.ROTTEN_FLESH)));
		addSlot(new SlotFiltrado(inventario, POTE_OSSO, 122, 40, s -> s.isOf(Items.BONE)));
		addSlot(new SlotFiltrado(inventario, POTE_LINHA, 146, 40, s -> s.isOf(Items.STRING)));
		addSlot(new SlotFiltrado(inventario, ENCANTO, 17, 9, s -> Encanto.de(s) != null));

		for (int linha = 0; linha < 3; linha++) {
			for (int coluna = 0; coluna < 9; coluna++) {
				addSlot(new Slot(jogador, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18));
			}
		}
		for (int coluna = 0; coluna < 9; coluna++) {
			addSlot(new Slot(jogador, coluna, 8 + coluna * 18, 142));
		}
	}

	/** Material colocado no encaixe (null se vazio). */
	public Material colocada(Encaixe e) {
		return Material.de(inventario.getStack(e.ordinal()));
	}

	/** Material da parte já construída (null se ainda não). */
	public Material pronta(Encaixe e) {
		int v = propriedades.get(P_PRONTA + e.ordinal());
		return v <= 0 || v > Material.values().length ? null : Material.values()[v - 1];
	}

	/** O que vai sair nesse encaixe: a parte pronta ou, se não, a que foi colocada. */
	public Material previsto(Encaixe e) {
		Material p = pronta(e);
		return p != null ? p : colocada(e);
	}

	public Encanto encanto() {
		return Encanto.de(inventario.getStack(ENCANTO));
	}

	public int atual() {
		return propriedades.get(P_ATUAL);
	}

	public float fracao() {
		return propriedades.get(P_PROGRESSO) / (float) TEMPO;
	}

	public Situacao avaliar() {
		if (atual() >= 0) return Situacao.CONSTRUINDO;
		if (propriedades.get(P_OCUPADA) == 1) return Situacao.OCUPADA;
		boolean todas = true;
		for (Encaixe e : Encaixe.values()) if (pronta(e) == null) todas = false;
		if (todas) return Situacao.PRONTA;
		boolean algumaColocada = false;
		for (Encaixe e : Encaixe.values()) {
			if (pronta(e) != null) continue;
			Material m = colocada(e);
			if (m == null) continue;
			algumaColocada = true;
			if (inventario.getStack(e.ordinal()).getCount() >= m.quantidade) {
				return temCombustivel() ? Situacao.CONSTRUINDO : Situacao.SEM_COMBUSTIVEL;
			}
		}
		return algumaColocada ? Situacao.POUCO_MATERIAL : Situacao.FALTA_PARTE;
	}

	private boolean temCombustivel() {
		return conta(POTE_CARNE, Items.ROTTEN_FLESH) >= GASTO_CARNE && conta(POTE_OSSO, Items.BONE) >= GASTO_OSSO
				&& conta(POTE_LINHA, Items.STRING) >= GASTO_LINHA;
	}

	private int conta(int slot, Item item) {
		ItemStack s = inventario.getStack(slot);
		return s.isOf(item) ? s.getCount() : 0;
	}

	@Override
	public ItemStack quickMove(PlayerEntity jogador, int indice) {
		Slot slot = slots.get(indice);
		if (!slot.hasStack()) return ItemStack.EMPTY;
		ItemStack stack = slot.getStack();
		ItemStack copia = stack.copy();
		if (indice < INVENTARIO_INICIO) {
			if (!insertItem(stack, INVENTARIO_INICIO, INVENTARIO_FIM, true)) return ItemStack.EMPTY;
		} else {
			boolean moveu = false;
			// Primeiro os potes (carne podre e osso também servem como parte, mas o pote vem antes)
			if (stack.isOf(Items.ROTTEN_FLESH)) moveu = insertItem(stack, POTE_CARNE, POTE_CARNE + 1, false);
			else if (stack.isOf(Items.BONE)) moveu = insertItem(stack, POTE_OSSO, POTE_OSSO + 1, false);
			else if (stack.isOf(Items.STRING)) moveu = insertItem(stack, POTE_LINHA, POTE_LINHA + 1, false);
			else if (Encanto.de(stack) != null) moveu = insertItem(stack, ENCANTO, ENCANTO + 1, false);
			else if (Material.de(stack) != null) {
				for (int i = 0; i < 4 && !stack.isEmpty(); i++) {
					ItemStack ali = inventario.getStack(i);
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

	/** Botões 0..3: descosturar a parte pronta daquele encaixe. */
	@Override
	public boolean onButtonClick(PlayerEntity jogador, int id) {
		if (id < 0 || id >= Encaixe.values().length) return false;
		boolean[] feito = {false};
		contexto.run((mundo, pos) -> {
			if (mundo.getBlockEntity(pos) instanceof MesaDeCosturaBlockEntity mesa) {
				feito[0] = mesa.descosturar(Encaixe.values()[id], jogador);
			}
		});
		return feito[0];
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
