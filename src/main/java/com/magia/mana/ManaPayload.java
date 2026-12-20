package com.magia.mana;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem que o servidor manda para o jogador dizendo quanta mana ele tem.
 * (Mesmo jogando sozinho, o Minecraft separa "servidor" e "tela".)
 */
public record ManaPayload(float mana, float maximo) implements CustomPayload {
	public static final CustomPayload.Id<ManaPayload> ID = new CustomPayload.Id<>(Magia.id("mana"));
	public static final PacketCodec<RegistryByteBuf, ManaPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.FLOAT, ManaPayload::mana,
			PacketCodecs.FLOAT, ManaPayload::maximo,
			ManaPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
