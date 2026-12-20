package com.magia.item;

import com.magia.Elemento;
import com.magia.entity.BolaDeFogoEntity;
import com.magia.essencia.Efeito;
import com.magia.essencia.Essencias;
import com.magia.feitico.Feitico;
import com.magia.mana.Mana;
import com.magia.varinha.Atributos;
import com.magia.varinha.Gema;
import com.magia.varinha.VarinhaData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * A varinha. Cada uma é feita de cabo + ponta + gema, que definem os atributos.
 * Ela lança o feitiço selecionado no grimório que o jogador carrega.
 */
public class VarinhaItem extends Item {
	// Valores base da bola de fogo (antes dos bônus da varinha)
	private static final int RECARGA = 15;            // ticks (20 = 1 segundo)
	private static final int RECARGA_FALHA = 10;
	private static final float VELOCIDADE = 1.6f;
	private static final float CUSTO_MANA = 15f;
	private static final float DANO = 6f;             // 3 corações
	private static final float SEGUNDOS_QUEIMANDO = 5f;

	public VarinhaItem(Settings settings) {
		super(settings);
	}

	public static VarinhaData dados(ItemStack stack) {
		return stack.getOrDefault(ModComponents.VARINHA, VarinhaData.PADRAO);
	}

	public static ItemStack criar(VarinhaData dados) {
		ItemStack stack = new ItemStack(ModItems.VARINHA);
		stack.set(ModComponents.VARINHA, dados);
		return stack;
	}

	/** A varinha que o jogador está segurando (mão principal primeiro). */
	public static Optional<VarinhaData> naMao(PlayerEntity jogador) {
		for (Hand mao : Hand.values()) {
			ItemStack stack = jogador.getStackInHand(mao);
			if (stack.getItem() instanceof VarinhaItem) {
				return Optional.of(dados(stack));
			}
		}
		return Optional.empty();
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity jogador, Hand mao) {
		ItemStack varinha = jogador.getStackInHand(mao);

		// Quem decide se o feitiço sai é o servidor (é ele que sabe a mana de verdade)
		if (jogador instanceof ServerPlayerEntity servidorJogador) {
			// A varinha lança o feitiço selecionado no grimório que o jogador carrega
			ItemStack grimorio = GrimorioItem.encontrar(jogador);
			if (grimorio.isEmpty()) {
				return avisar(servidorJogador, varinha, Text.translatable("mensagem.magia.sem_grimorio"));
			}
			Optional<Feitico> feitico = GrimorioItem.dados(grimorio).atual();
			if (feitico.isEmpty()) {
				return avisar(servidorJogador, varinha, Text.translatable("mensagem.magia.grimorio_vazio"));
			}
			if (!feitico.get().desvendado()) {
				return avisar(servidorJogador, varinha,
						Text.translatable("mensagem.magia.nao_desvendado", feitico.get().nome()));
			}

			VarinhaData d = dados(varinha);
			Atributos a = d.atributos();
			Efeito efeito = d.essencia().map(Essencias.Essencia::efeito).filter(e -> e.desperto).orElse(null);

			float custo = Math.max(CUSTO_MANA * 0.25f, CUSTO_MANA * (1 + a.custo));
			boolean gratis = jogador.getRandom().nextFloat() < a.chanceGratis;
			if (!Mana.gastar(servidorJogador, gratis ? 0f : custo)) {
				falhar(world, servidorJogador);
				return TypedActionResult.fail(varinha);
			}

			world.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(),
					SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.8f, 1.2f);
			if (gratis) {
				world.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(),
						SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 1.5f);
			}

			// Fogo × Projétil: Bola de Fogo (os outros feitiços chegam na próxima etapa)
			float dano = DANO * a.poder * Math.max(0.1f, 1 + a.dano) * a.multiplicador(Elemento.FOGO);
			float queimando = SEGUNDOS_QUEIMANDO * (1 + a.duracao);
			float explosao = 1.0f + 0.2f * a.poder;

			BolaDeFogoEntity bola = new BolaDeFogoEntity(world, jogador);
			bola.configurar(dano, queimando, explosao, efeito);
			bola.setVelocity(jogador, jogador.getPitch(), jogador.getYaw(), 0.0f,
					VELOCIDADE * (1 + a.velocidade), 0.0f);
			world.spawnEntity(bola);

			int recarga = Math.max(4, Math.round(RECARGA * (1 + a.recarga)));
			jogador.getItemCooldownManager().set(this, recarga);
			jogador.swingHand(mao, true);
		}

		return TypedActionResult.consume(varinha);
	}

	/** Não dá para conjurar: aviso na tela e uma recarga curta. */
	private TypedActionResult<ItemStack> avisar(ServerPlayerEntity jogador, ItemStack varinha, Text mensagem) {
		jogador.sendMessage(mensagem.copy().formatted(Formatting.GRAY), true);
		jogador.getItemCooldownManager().set(this, RECARGA_FALHA);
		return TypedActionResult.fail(varinha);
	}

	/** Sem mana: som de fumaça apagando e aviso na tela. */
	private void falhar(World world, ServerPlayerEntity jogador) {
		world.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(),
				SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.6f, 1.4f);
		jogador.sendMessage(Text.translatable("mensagem.magia.sem_mana").formatted(Formatting.AQUA), true);
		jogador.getItemCooldownManager().set(this, RECARGA_FALHA);
	}

	// ---------- Nome, brilho e ficha da varinha ----------

	@Override
	public Text getName(ItemStack stack) {
		VarinhaData d = dados(stack);
		if (d.pura()) {
			return Text.translatable("item.magia.varinha.pura", d.cabo().nome());
		}
		return Text.translatable("item.magia.varinha.hibrida", d.cabo().nome(), d.ponta().nome());
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return super.hasGlint(stack) || dados(stack).gema() == Gema.ESTRELA_DO_NETHER;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.addAll(ficha(dados(stack)));
	}

	/** As linhas da ficha (gema, bônus, afinidades). Usada no tooltip e na prévia da bancada. */
	public static List<Text> ficha(VarinhaData d) {
		List<Text> linhas = new java.util.ArrayList<>();
		Atributos a = d.atributos();

		linhas.add(Text.translatable("tooltip.magia.gema", d.gema().nome(), decimal(a.poder))
				.formatted(Formatting.GRAY));
		if (d.pura()) {
			linhas.add(Text.translatable("tooltip.magia.pura").formatted(Formatting.GOLD));
		}
		d.essencia().ifPresent(e -> {
			linhas.add(Text.translatable("tooltip.magia.nucleo",
					Text.translatable("item.magia.essencia.de", e.tipo().getName()).formatted(e.raridade().cor))
					.formatted(Formatting.GRAY));
			for (Text linha : EssenciaItem.descricaoDoEfeito(e)) {
				linhas.add(Text.literal(" ").append(linha));
			}
		});

		porcentagem(linhas, "dano", a.dano, true);
		porcentagem(linhas, "custo", a.custo, false);
		porcentagem(linhas, "recarga", a.recarga, false);
		porcentagem(linhas, "velocidade", a.velocidade, true);
		if (Math.round(a.manaMaxima) != 0) {
			linhas.add(Text.translatable("atributo.magia.mana_maxima", "+" + Math.round(a.manaMaxima))
					.formatted(Formatting.GREEN));
		}
		porcentagem(linhas, "regeneracao", a.regeneracao, true);
		porcentagem(linhas, "regeneracao_agua", a.regeneracaoAgua, true);
		porcentagem(linhas, "duracao", a.duracao, true);
		if (a.chanceGratis > 0) {
			linhas.add(Text.translatable("atributo.magia.chance_gratis", Math.round(a.chanceGratis * 100) + "%")
					.formatted(Formatting.GREEN));
		}

		MutableText afinidade = Text.translatable("tooltip.magia.afinidade").formatted(Formatting.GRAY);
		boolean primeiro = true;
		for (Map.Entry<Elemento, Integer> e : a.afinidade.entrySet()) {
			afinidade.append(Text.literal(primeiro ? " " : ", ").formatted(Formatting.GRAY));
			afinidade.append(e.getKey().nome().append(" " + romano(e.getValue())));
			primeiro = false;
		}
		linhas.add(afinidade);
		return linhas;
	}

	/** Adiciona uma linha tipo "+20% de dano" (verde se for bom, vermelho se for ruim). */
	private static void porcentagem(List<Text> linhas, String chave, float valor, boolean maiorEhMelhor) {
		int pct = Math.round(valor * 100);
		if (pct == 0) {
			return;
		}
		String texto = (pct > 0 ? "+" : "−") + Math.abs(pct) + "%";
		boolean bom = maiorEhMelhor ? pct > 0 : pct < 0;
		linhas.add(Text.translatable("atributo.magia." + chave, texto)
				.formatted(bom ? Formatting.GREEN : Formatting.RED));
	}

	private static String decimal(float valor) {
		return String.format(Locale.ROOT, "%.1f", valor).replace('.', ',');
	}

	private static final String[] ROMANOS = {"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

	private static String romano(int n) {
		return n >= 0 && n < ROMANOS.length ? ROMANOS[n] : String.valueOf(n);
	}
}
