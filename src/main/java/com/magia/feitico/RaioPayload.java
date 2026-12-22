package com.magia.feitico;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Servidor → telas por perto: "este jogador está soltando um raio deste elemento, com este comprimento".
 * "primeiro" e "segundo" são os alvos ligados pelo Ricochetear (-1 = não ricocheteou).
 */
public record RaioPayload(int conjurador, int elemento, float comprimento, int primeiro, int segundo) implements CustomPayload {
	public static final CustomPayload.Id<RaioPayload> ID = new CustomPayload.Id<>(Magia.id("raio"));
	public static final PacketCodec<RegistryByteBuf, RaioPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, RaioPayload::conjurador,
			PacketCodecs.VAR_INT, RaioPayload::elemento,
			PacketCodecs.FLOAT, RaioPayload::comprimento,
			PacketCodecs.INTEGER, RaioPayload::primeiro,
			PacketCodecs.INTEGER, RaioPayload::segundo,
			RaioPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
