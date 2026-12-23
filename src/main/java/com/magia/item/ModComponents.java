package com.magia.item;

import com.magia.Magia;
import com.magia.feitico.GrimorioData;
import com.magia.varinha.Madeira;
import com.magia.varinha.VarinhaData;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Informações extras guardadas dentro dos itens.
 */
public class ModComponents {
	/** Do que a varinha é feita (cabo, ponta, gema). */
	public static final ComponentType<VarinhaData> VARINHA = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("varinha"),
			ComponentType.<VarinhaData>builder().codec(VarinhaData.CODEC).packetCodec(VarinhaData.PACKET_CODEC).build());

	/** De qual madeira é um bastão. */
	public static final ComponentType<Madeira> MADEIRA = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("madeira"),
			ComponentType.<Madeira>builder().codec(Madeira.CODEC).packetCodec(Madeira.PACKET_CODEC).build());

	/** De qual mob é uma essência (o id do mob, ex.: minecraft:blaze). */
	public static final ComponentType<Identifier> ESSENCIA = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("essencia"),
			ComponentType.<Identifier>builder().codec(Identifier.CODEC).packetCodec(Identifier.PACKET_CODEC).build());

	/** Os feitiços escritos num grimório. */
	public static final ComponentType<GrimorioData> GRIMORIO = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("grimorio"),
			ComponentType.<GrimorioData>builder().codec(GrimorioData.CODEC).packetCodec(GrimorioData.PACKET_CODEC).build());

	/** De qual elemento é uma peça de roupa de mago. */
	public static final ComponentType<com.magia.Elemento> ELEMENTO = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("elemento"),
			ComponentType.<com.magia.Elemento>builder().codec(com.magia.Elemento.CODEC).packetCodec(com.magia.Elemento.PACKET_CODEC.cast()).build());

	/** Quanto de voo resta numa vassoura, em ticks. */
	public static final ComponentType<Integer> CARGA = Registry.register(
			Registries.DATA_COMPONENT_TYPE, Magia.id("carga"),
			ComponentType.<Integer>builder().codec(com.mojang.serialization.Codec.INT).packetCodec(net.minecraft.network.codec.PacketCodecs.VAR_INT).build());

	public static void registrar() {
		// Só carregar esta classe já registra os componentes acima
	}
}
