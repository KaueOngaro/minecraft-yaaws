package com.magia.item;

import com.magia.Magia;
import com.magia.bloco.ModBlocks;
import com.magia.essencia.Essencias;
import com.magia.feitico.GrimorioData;
import com.magia.varinha.Gema;
import com.magia.varinha.Madeira;
import com.magia.varinha.VarinhaData;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.util.Rarity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Optional;

/**
 * Lista de todos os itens do mod.
 */
public class ModItems {
	public static final Item VARINHA = registrar("varinha", new VarinhaItem(new Item.Settings()
			.maxCount(1)
			.component(ModComponents.VARINHA, VarinhaData.PADRAO)));

	public static final Item BASTAO = registrar("bastao", new BastaoItem(new Item.Settings()
			.component(ModComponents.MADEIRA, Madeira.CARVALHO)));

	public static final Item ESSENCIA = registrar("essencia", new EssenciaItem(new Item.Settings()));

	public static final Item GRIMORIO = registrar("grimorio", new GrimorioItem(new Item.Settings()
			.maxCount(1)
			.component(ModComponents.GRIMORIO, GrimorioData.VAZIO)));

	/** Acessório vestido na cabeça: comanda e fortalece os servos. */
	public static final Item ELMO_DO_NECROMANTE = registrar("elmo_do_necromante",
			new com.magia.acessorio.ElmoDoNecromanteItem(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)));

	/** Roupas de mago: cada peça reduz a mana dos feitiços do seu elemento. */
	public static final Item TUNICA_DE_MAGO = registrar("tunica_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1)));
	public static final Item CALCA_DE_MAGO = registrar("calca_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.LEGGINGS, new Item.Settings().maxCount(1)));
	public static final Item BOTAS_DE_MAGO = registrar("botas_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.BOOTS, new Item.Settings().maxCount(1)));

	/** Item de debug: todos os feitiços. Sem receita, só pelo criativo. */
	public static final Item GRIMORIO_DO_MESTRE = registrar("grimorio_do_mestre", new GrimorioDoMestreItem(new Item.Settings()
			.maxCount(1)
			.rarity(Rarity.EPIC)
			.component(ModComponents.GRIMORIO, GrimorioData.VAZIO)));

	/** A aba do mod no modo criativo. */
	public static final ItemGroup ABA = Registry.register(Registries.ITEM_GROUP, Magia.id("magia"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(VARINHA))
					.displayName(Text.translatable("itemGroup.magia"))
					.entries((contexto, itens) -> {
						itens.add(ModBlocks.BANCADA);
						itens.add(ModBlocks.ALTAR);
						itens.add(ModBlocks.MESA_DE_RUNAS);
						itens.add(GRIMORIO);
						itens.add(GRIMORIO_DO_MESTRE);
						itens.add(ELMO_DO_NECROMANTE);
						for (Item veste : new Item[]{TUNICA_DE_MAGO, CALCA_DE_MAGO, BOTAS_DE_MAGO}) {
							for (com.magia.Elemento e : com.magia.Elemento.values()) {
								itens.add(com.magia.acessorio.VesteDeMagoItem.criar(veste, e));
							}
						}
						// Bastões de todas as madeiras
						for (Madeira madeira : Madeira.values()) {
							itens.add(BastaoItem.criar(madeira, 1));
						}
						// Varinhas puras de cada madeira, com Pederneira
						for (Madeira madeira : Madeira.values()) {
							itens.add(VarinhaItem.criar(new VarinhaData(madeira, madeira, Gema.PEDERNEIRA)));
						}
						// Carvalho com cada gema (a progressão)
						for (Gema gema : Gema.values()) {
							if (gema != Gema.PEDERNEIRA) {
								itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CARVALHO, Madeira.CARVALHO, gema)));
							}
						}
						// Essências de todos os mobs
						for (Essencias.Essencia essencia : Essencias.todas()) {
							itens.add(EssenciaItem.criar(essencia, 1));
						}
						// Alguns exemplos de varinhas híbridas
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.ACACIA, Madeira.BAMBU, Gema.DIAMANTE)));
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CARVALHO_ESCURO, Madeira.DISTORCIDA, Gema.ECO)));
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CEREJEIRA, Madeira.MANGUE, Gema.AMETISTA)));
						// Exemplo com núcleo: bombas que quicam
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.ACACIA, Madeira.ACACIA, Gema.ESMERALDA,
								Optional.of(Identifier.ofVanilla("slime")))));
					})
					.build());

	private static Item registrar(String nome, Item item) {
		return Registry.register(Registries.ITEM, Magia.id(nome), item);
	}

	public static void registrar() {
		// Só carregar esta classe já registra os itens e a aba acima
	}
}
