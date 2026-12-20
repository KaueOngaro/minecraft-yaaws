package com.magia.feitico;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem da tela para o servidor: "o jogador apertou a tecla de trocar feitiço".
 */
public record TrocarFeiticoPayload() implements CustomPayload {
	public static final TrocarFeiticoPayload INSTANCIA = new TrocarFeiticoPayload();
	public static final CustomPayload.Id<TrocarFeiticoPayload> ID = new CustomPayload.Id<>(Magia.id("trocar_feitico"));
	public static final PacketCodec<RegistryByteBuf, TrocarFeiticoPayload> CODEC = PacketCodec.unit(INSTANCIA);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
