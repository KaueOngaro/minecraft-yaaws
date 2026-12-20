package com.magia.client;

import com.magia.mana.ManaPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * A cópia da mana que a tela do jogador conhece (recebida do servidor).
 */
public class ManaCliente {
	public static float mana = 100f;
	public static float maximo = 100f;

	public static void registrar() {
		ClientPlayNetworking.registerGlobalReceiver(ManaPayload.ID, (mensagem, contexto) -> {
			mana = mensagem.mana();
			maximo = mensagem.maximo();
		});
	}
}
