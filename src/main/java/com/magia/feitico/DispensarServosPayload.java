package com.magia.feitico;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem da tela para o servidor: "desfaz todos os meus servos".
 */
public record DispensarServosPayload() implements CustomPayload {
	public static final CustomPayload.Id<DispensarServosPayload> ID = new CustomPayload.Id<>(Magia.id("dispensar_servos"));
	public static final PacketCodec<RegistryByteBuf, DispensarServosPayload> CODEC = PacketCodec.unit(new DispensarServosPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
