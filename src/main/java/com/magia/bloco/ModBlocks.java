package com.magia.bloco;

import com.magia.Magia;
import com.magia.altar.AltarBlock;
import com.magia.runas.MesaDeRunasBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Lista de todos os blocos do mod.
 */
public class ModBlocks {
	public static final Block BANCADA = registrar("bancada_do_artifice",
			new BancadaBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE).nonOpaque()));

	public static final Block ALTAR = registrar("altar_arcano",
			new AltarBlock(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_BRICKS).luminance(estado -> 7).nonOpaque()));

	public static final Block MESA_DE_RUNAS = registrar("mesa_de_runas",
			new MesaDeRunasBlock(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_BRICKS).luminance(estado -> 5).nonOpaque()));

	public static final Block MESA_DE_COSTURA = registrar("mesa_de_costura",
			new com.magia.servo.MesaDeCosturaBlock(AbstractBlock.Settings.copy(Blocks.POLISHED_DEEPSLATE).nonOpaque()));

	public static final net.minecraft.block.entity.BlockEntityType<com.magia.servo.MesaDeCosturaBlockEntity> MESA_DE_COSTURA_ENTIDADE =
			Registry.register(Registries.BLOCK_ENTITY_TYPE, Magia.id("mesa_de_costura"),
					net.minecraft.block.entity.BlockEntityType.Builder.create(com.magia.servo.MesaDeCosturaBlockEntity::new, MESA_DE_COSTURA).build(null));

	/** O pilar da torre de mago. */
	public static final Block PEDRA_DE_MANA = registrar("pedra_de_mana",
			new Block(AbstractBlock.Settings.copy(Blocks.STONE_BRICKS).luminance(estado -> 5)) {
				@Override
				public void appendTooltip(net.minecraft.item.ItemStack stack, Item.TooltipContext contexto,
						java.util.List<net.minecraft.text.Text> linhas, net.minecraft.item.tooltip.TooltipType tipo) {
					linhas.add(net.minecraft.text.Text.translatable("tooltip.magia.pedra_de_mana").formatted(net.minecraft.util.Formatting.GRAY));
				}
			});

	public static final Block CRISTAL_DE_MANA = registrar("cristal_de_mana",
			new com.magia.mana.CristalDeManaBlock(AbstractBlock.Settings.copy(Blocks.STONE_BRICKS).luminance(estado -> 14).nonOpaque()));

	public static final net.minecraft.block.entity.BlockEntityType<com.magia.mana.CristalDeManaBlockEntity> CRISTAL_DE_MANA_ENTIDADE =
			Registry.register(Registries.BLOCK_ENTITY_TYPE, Magia.id("cristal_de_mana"),
					net.minecraft.block.entity.BlockEntityType.Builder.create(com.magia.mana.CristalDeManaBlockEntity::new, CRISTAL_DE_MANA).build(null));

	private static Block registrar(String nome, Block bloco) {
		Registry.register(Registries.ITEM, Magia.id(nome), new BlockItem(bloco, new Item.Settings()));
		return Registry.register(Registries.BLOCK, Magia.id(nome), bloco);
	}

	public static void registrar() {
		// Só carregar esta classe já registra os blocos acima
	}
}
