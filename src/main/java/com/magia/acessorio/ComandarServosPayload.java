package com.magia.acessorio;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem da tecla G para o servidor. chamar = true (com Shift): chama os servos de volta.
 * Sem Shift: ataca o que o jogador está olhando, ou alterna entre ficar e seguir.
 */
public record ComandarServosPayload(boolean chamar) implements CustomPayload {
	public static final CustomPayload.Id<ComandarServosPayload> ID = new CustomPayload.Id<>(Magia.id("comandar_servos"));
	public static final PacketCodec<RegistryByteBuf, ComandarServosPayload> CODEC =
			PacketCodecs.BOOL.<RegistryByteBuf>cast().xmap(ComandarServosPayload::new, ComandarServosPayload::chamar);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
