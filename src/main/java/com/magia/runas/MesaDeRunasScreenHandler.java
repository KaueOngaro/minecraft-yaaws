package com.magia.runas;

import com.magia.altar.ReceitasDoAltar;
import com.magia.bloco.ModBlocks;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.Modificador;
import com.magia.item.GrimorioItem;
import com.magia.item.ModComponents;
import com.magia.tela.ModTelas;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.Property;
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
import java.util.Locale;
import java.util.function.Predicate;

/**
 * A lógica da Mesa de Runas: grimório + feitiço escolhido na lista + reagente de modificador + tinta
 * → o modificador fica gravado naquele feitiço.
 */
public class MesaDeRunasScreenHandler extends ScreenHandler {
	public static final int GRIMORIO = 0, MODIFICADOR = 1, TINTA = 2;
	private static final int INVENTARIO_INICIO = 3, INVENTARIO_FIM = 39, BARRA_INICIO = 30;
	/** Botão 0 grava; botão 1 + i escolhe o feitiço i do grimório. */
	public static final int BOTAO_GRAVAR = 0, BOTAO_ESCOLHER = 1;

	/** O que a mesa acha do que foi colocado nela. */
	public enum Situacao {
		SEM_GRIMORIO, GRIMORIO_VAZIO, ESCOLHA_FEITICO, SEM_MODIFICADOR, NAO_COMBINA, JA_TEM,
		FALTA_REAGENTE, SEM_TINTA, PRONTO;

		public String chave() {
			return "runas.magia.situacao." + name().toLowerCase(Locale.ROOT);
		}
	}

	public record Resultado(Situacao situacao, Feitico feitico, Modificador modificador) {
	}

	private final ScreenHandlerContext contexto;
	/** Qual feitiço do grimório vai receber o modificador (-1 = nenhum). Sincronizado com a tela. */
	private final Property escolhido = Property.create();
	private final SimpleInventory entradas = new SimpleInventory(3) {
		@Override
		public void markDirty() {
			super.markDirty();
			onContentChanged(this);
		}
	};

	public MesaDeRunasScreenHandler(int syncId, PlayerInventory inventario) {
		this(syncId, inventario, ScreenHandlerContext.EMPTY);
	}

	public MesaDeRunasScreenHandler(int syncId, PlayerInventory inventario, ScreenHandlerContext contexto) {
		super(ModTelas.MESA_DE_RUNAS, syncId);
		this.contexto = contexto;
		escolhido.set(-1);
		addProperty(escolhido);

		addSlot(new SlotFiltrado(entradas, GRIMORIO, 14, 24, s -> s.getItem() instanceof GrimorioItem, 1));
		addSlot(new SlotFiltrado(entradas, MODIFICADOR, 14, 50, s -> ReceitasDoAltar.modificadorDe(s) != null, 64));
		addSlot(new SlotFiltrado(entradas, TINTA, 36, 50, s -> s.isOf(ReceitasDoAltar.TINTA), 64));

		for (int linha = 0; linha < 3; linha++) {
			for (int coluna = 0; coluna < 9; coluna++) {
				addSlot(new Slot(inventario, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18));
			}
		}
		for (int coluna = 0; coluna < 9; coluna++) {
			addSlot(new Slot(inventario, coluna, 8 + coluna * 18, 142));
		}
	}

	public ItemStack grimorio() {
		return entradas.getStack(GRIMORIO);
	}

	public ItemStack reagente() {
		return entradas.getStack(MODIFICADOR);
	}

	public int escolhido() {
		return escolhido.get();
	}

	/** Os feitiços do grimório colocado (vazio se não há grimório). */
	public List<Feitico> feiticos() {
		ItemStack g = grimorio();
		return g.getItem() instanceof GrimorioItem ? GrimorioItem.dados(g).feiticos() : List.of();
	}

	/** O reagente que está na mesa serve para este feitiço? (para apagar na lista os que não servem) */
	public boolean serve(Feitico f) {
		Modificador mod = ReceitasDoAltar.modificadorDe(reagente());
		return mod == null || (!f.elemento().basico() && mod.serveEm(f.manifestacao()) && !f.tem(mod));
	}

	public Resultado avaliar() {
		List<Feitico> lista = feiticos();
		Modificador mod = ReceitasDoAltar.modificadorDe(reagente());
		int i = escolhido.get();
		Feitico f = i >= 0 && i < lista.size() ? lista.get(i) : null;
		Situacao s;
		if (!(grimorio().getItem() instanceof GrimorioItem)) s = Situacao.SEM_GRIMORIO;
		else if (lista.isEmpty()) s = Situacao.GRIMORIO_VAZIO;
		else if (f == null) s = Situacao.ESCOLHA_FEITICO;
		else if (mod == null) s = Situacao.SEM_MODIFICADOR;
		else if (f.elemento().basico() || !mod.serveEm(f.manifestacao())) s = Situacao.NAO_COMBINA;
		else if (f.tem(mod)) s = Situacao.JA_TEM;
		else if (reagente().getCount() < ReceitasDoAltar.MODIFICADORES.get(mod).quantidade()) s = Situacao.FALTA_REAGENTE;
		else if (!entradas.getStack(TINTA).isOf(ReceitasDoAltar.TINTA)
				|| entradas.getStack(TINTA).getCount() < ReceitasDoAltar.TINTA_POR_FEITICO) s = Situacao.SEM_TINTA;
		else s = Situacao.PRONTO;
		return new Resultado(s, f, mod);
	}

	@Override
	public void onContentChanged(Inventory inventario) {
		super.onContentChanged(inventario);
		if (escolhido.get() >= feiticos().size()) escolhido.set(-1);   // tirou o grimório (ou trocou por um menor)
	}

	@Override
	public boolean onButtonClick(PlayerEntity jogador, int botao) {
		if (botao >= BOTAO_ESCOLHER) {
			int i = botao - BOTAO_ESCOLHER;
			if (i >= feiticos().size()) return false;
			escolhido.set(i);
			return true;
		}
		if (botao != BOTAO_GRAVAR) return false;
		Resultado r = avaliar();
		if (r.situacao() != Situacao.PRONTO) return false;
		if (jogador.getWorld().isClient()) return true;

		reagente().decrement(ReceitasDoAltar.MODIFICADORES.get(r.modificador()).quantidade());
		entradas.getStack(TINTA).decrement(ReceitasDoAltar.TINTA_POR_FEITICO);

		// Grava no lugar, sem mudar qual feitiço está preparado
		ItemStack grimorio = grimorio();
		GrimorioData dados = GrimorioItem.dados(grimorio);
		List<Feitico> lista = new ArrayList<>(dados.feiticos());
		Feitico novo = r.feitico().com(r.modificador());
		lista.set(escolhido.get(), novo);
		grimorio.set(ModComponents.GRIMORIO, new GrimorioData(lista, dados.selecionado()));
		entradas.markDirty();

		jogador.sendMessage(Text.translatable("mensagem.magia.runa_gravada", r.modificador().nome(), novo.nome())
				.formatted(Formatting.GRAY), true);
		ritual();
		return true;
	}

	private void ritual() {
		contexto.run((world, pos) -> {
			if (!(world instanceof ServerWorld mundo)) return;
			double x = pos.getX() + 0.5, y = pos.getY() + 0.9, z = pos.getZ() + 0.5;
			mundo.spawnParticles(ParticleTypes.PORTAL, x, y + 0.3, z, 80, 0.4, 0.3, 0.4, 0.5);
			mundo.spawnParticles(ParticleTypes.WITCH, x, y + 0.2, z, 25, 0.3, 0.2, 0.3, 0.05);
			mundo.spawnParticles(ParticleTypes.ENCHANT, x, y + 0.8, z, 60, 0.5, 0.4, 0.5, 0.6);
			mundo.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 1f, 1.1f);
			mundo.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 0.8f, 1.3f);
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
			else if (ReceitasDoAltar.modificadorDe(stack) != null) moveu = insertItem(stack, MODIFICADOR, MODIFICADOR + 1, false);
			else moveu = false;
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
		return canUse(contexto, jogador, ModBlocks.MESA_DE_RUNAS);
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
