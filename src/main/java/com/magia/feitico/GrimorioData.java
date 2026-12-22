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
 * O que está escrito num grimório: a lista de feitiços (sem limite) e qual está selecionado.
 */
public record GrimorioData(List<Feitico> feiticos, int selecionado) {
	public static final GrimorioData VAZIO = new GrimorioData(List.of(), 0);

	/** Os feitiços básicos que todo grimório já tem. */
	public static final List<Feitico> BASICOS = List.of(
			new Feitico(com.magia.Elemento.ARCANO, Manifestacao.AREA),       // Light
			new Feitico(com.magia.Elemento.ARCANO, Manifestacao.PROJETIL),   // Mana Blast
			new Feitico(com.magia.Elemento.ARCANO, Manifestacao.PESSOAL));   // Refreshness

	/** Este grimório com os básicos que faltam (no fim da lista, para não mudar a seleção). */
	public GrimorioData comBasicos() {
		List<Feitico> nova = null;
		for (Feitico b : BASICOS) {
			if (conhece(b)) continue;
			if (nova == null) nova = new ArrayList<>(feiticos);
			nova.add(b);
		}
		return nova == null ? this : new GrimorioData(nova, selecionado);
	}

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

	/** Se o grimório já tem este Elemento × Manifestação (com ou sem modificadores). */
	public boolean conhece(Feitico feitico) {
		return versaoDe(feitico).isPresent();
	}

	/** A versão escrita neste grimório do mesmo Elemento × Manifestação. */
	public Optional<Feitico> versaoDe(Feitico feitico) {
		return feiticos.stream().filter(f -> f.mesmaBase(feitico)).findFirst();
	}

	/**
	 * Escreve um feitiço (e já deixa ele selecionado). Se já existe o mesmo Elemento × Manifestação,
	 * a versão nova substitui a antiga no mesmo lugar (é assim que os modificadores são adicionados).
	 */
	public GrimorioData com(Feitico feitico) {
		List<Feitico> nova = new ArrayList<>(feiticos);
		for (int i = 0; i < nova.size(); i++) {
			if (nova.get(i).mesmaBase(feitico)) {
				nova.set(i, feitico);
				return new GrimorioData(nova, i);
			}
		}
		nova.add(feitico);
		return new GrimorioData(nova, nova.size() - 1);
	}

	/** Deixa o feitiço número "indice" selecionado. */
	public GrimorioData selecionar(int indice) {
		return new GrimorioData(feiticos, indice);
	}
}
