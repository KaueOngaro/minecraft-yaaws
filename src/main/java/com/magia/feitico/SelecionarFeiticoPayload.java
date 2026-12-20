package com.magia.feitico;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Mensagem da tela para o servidor: "o jogador escolheu o feitiço número X do grimório".
 */
public record SelecionarFeiticoPayload(int indice) implements CustomPayload {
	public static final CustomPayload.Id<SelecionarFeiticoPayload> ID = new CustomPayload.Id<>(Magia.id("selecionar_feitico"));
	public static final PacketCodec<RegistryByteBuf, SelecionarFeiticoPayload> CODEC =
			PacketCodecs.VAR_INT.<RegistryByteBuf>cast().xmap(SelecionarFeiticoPayload::new, SelecionarFeiticoPayload::indice);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
