package com.magia.mana;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Comando de teste:
 *   /mana encher          enche a mana
 *   /mana definir <valor>  coloca a mana num valor (até o máximo atual)
 */
public class ManaComando {
	public static void registrar() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registros, ambiente) -> dispatcher.register(
				CommandManager.literal("mana")
						.requires(fonte -> fonte.hasPermissionLevel(2))
						.then(CommandManager.literal("encher").executes(ctx -> {
							ServerPlayerEntity jogador = ctx.getSource().getPlayerOrThrow();
							Mana.definir(jogador, Mana.maximo(jogador));
							ctx.getSource().sendFeedback(() -> Text.translatable("comando.magia.mana.encher"), false);
							return 1;
						}))
						.then(CommandManager.literal("definir")
								.then(CommandManager.argument("valor", FloatArgumentType.floatArg(0))
										.executes(ctx -> {
											ServerPlayerEntity jogador = ctx.getSource().getPlayerOrThrow();
											float valor = FloatArgumentType.getFloat(ctx, "valor");
											Mana.definir(jogador, valor);
											ctx.getSource().sendFeedback(() -> Text.translatable(
													"comando.magia.mana.definir", (int) valor), false);
											return 1;
										})))));
	}
}
