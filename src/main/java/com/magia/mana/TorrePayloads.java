package com.magia.mana;

import com.magia.Magia;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

/** As mensagens entre o servidor e a tela da torre. "afinidade" é a posição do elemento na lista (-1 = nenhuma). */
public final class TorrePayloads {
	private TorrePayloads() {
	}

	/** Servidor → tela: abra a tela desta torre. */
	public record Abrir(BlockPos cristal, int altura, int afinidade) implements CustomPayload {
		public static final CustomPayload.Id<Abrir> ID = new CustomPayload.Id<>(Magia.id("abrir_torre"));
		public static final PacketCodec<RegistryByteBuf, Abrir> CODEC = PacketCodec.tuple(
				BlockPos.PACKET_CODEC, Abrir::cristal,
				PacketCodecs.VAR_INT, Abrir::altura,
				PacketCodecs.VAR_INT, Abrir::afinidade,
				Abrir::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	/** Tela → servidor: o jogador escolheu esta afinidade. */
	public record Escolher(BlockPos cristal, int afinidade) implements CustomPayload {
		public static final CustomPayload.Id<Escolher> ID = new CustomPayload.Id<>(Magia.id("escolher_afinidade"));
		public static final PacketCodec<RegistryByteBuf, Escolher> CODEC = PacketCodec.tuple(
				BlockPos.PACKET_CODEC, Escolher::cristal,
				PacketCodecs.VAR_INT, Escolher::afinidade,
				Escolher::new);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}
}
