package com.magia.feitico;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * O que está escrito num grimório: a lista de feitiços e qual está selecionado.
 */
public record GrimorioData(List<Feitico> feiticos, int selecionado) {
	public static final int CAPACIDADE = 8;
	public static final GrimorioData VAZIO = new GrimorioData(List.of(), 0);

	public static final Codec<GrimorioData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Feitico.CODEC.listOf().fieldOf("feiticos").forGetter(GrimorioData::feiticos),
			Codec.INT.optionalFieldOf("selecionado", 0).forGetter(GrimorioData::selecionado)
	).apply(i, GrimorioData::new));

	public static final PacketCodec<ByteBuf, GrimorioData> PACKET_CODEC = PacketCodec.tuple(
			Feitico.PACKET_CODEC.collect(PacketCodecs.toList()), GrimorioData::feiticos,
			PacketCodecs.VAR_INT, GrimorioData::selecionado,
			GrimorioData::new);

	public GrimorioData {
		feiticos = List.copyOf(feiticos);
	}

	/** O feitiço selecionado agora (vazio se o grimório não tem nenhum). */
	public Optional<Feitico> atual() {
		if (feiticos.isEmpty()) return Optional.empty();
		return Optional.of(feiticos.get(Math.floorMod(selecionado, feiticos.size())));
	}

	public int indiceAtual() {
		return feiticos.isEmpty() ? 0 : Math.floorMod(selecionado, feiticos.size());
	}

	public boolean conhece(Feitico feitico) {
		return feiticos.contains(feitico);
	}

	public boolean cheio() {
		return feiticos.size() >= CAPACIDADE;
	}

	/** Escreve um feitiço novo (e já deixa ele selecionado). */
	public GrimorioData com(Feitico feitico) {
		List<Feitico> nova = new ArrayList<>(feiticos);
		nova.add(feitico);
		return new GrimorioData(nova, nova.size() - 1);
	}

	/** Passa para o próximo feitiço. */
	public GrimorioData proximo() {
		return feiticos.isEmpty() ? this : new GrimorioData(feiticos, (indiceAtual() + 1) % feiticos.size());
	}
}
