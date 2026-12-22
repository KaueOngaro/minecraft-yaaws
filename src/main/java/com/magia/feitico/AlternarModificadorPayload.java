package com.magia.feitico;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem da tela para o servidor: "liga/desliga o modificador M do feitiço número X do grimório".
 */
public record AlternarModificadorPayload(int indice, Modificador modificador) implements CustomPayload {
	public static final CustomPayload.Id<AlternarModificadorPayload> ID = new CustomPayload.Id<>(Magia.id("alternar_modificador"));
	public static final PacketCodec<RegistryByteBuf, AlternarModificadorPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT.cast(), AlternarModificadorPayload::indice,
			Modificador.PACKET_CODEC.cast(), AlternarModificadorPayload::modificador,
			AlternarModificadorPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
