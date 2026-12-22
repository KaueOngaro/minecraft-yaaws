package com.magia.item;

import com.magia.Elemento;
import com.magia.essencia.Efeito;
import com.magia.essencia.Essencias;
import com.magia.feitico.Conjuracao;
import com.magia.feitico.Feitico;
import com.magia.feitico.Manifestacao;
import com.magia.mana.Mana;
import com.magia.varinha.Atributos;
import com.magia.varinha.Gema;
import com.magia.varinha.VarinhaData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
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
	// Custos, recargas e danos de cada feitiço ficam em Manifestacao e Conjuracao
	private static final int RECARGA_FALHA = 10;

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
		ServerPlayerEntity servidor = jogador instanceof ServerPlayerEntity s ? s : null;

		// A varinha lança o feitiço selecionado no grimório que o jogador carrega
		ItemStack grimorio = GrimorioItem.encontrar(jogador);
		if (grimorio.isEmpty()) {
			return servidor == null ? TypedActionResult.fail(varinha)
					: avisar(servidor, varinha, Text.translatable("mensagem.magia.sem_grimorio"));
		}
		Optional<Feitico> escolhido = GrimorioItem.dados(grimorio).atual();
		if (escolhido.isEmpty()) {
			return servidor == null ? TypedActionResult.fail(varinha)
					: avisar(servidor, varinha, Text.translatable("mensagem.magia.grimorio_vazio"));
		}
		Feitico feitico = escolhido.get();
		if (!feitico.desvendado()) {
			return servidor == null ? TypedActionResult.fail(varinha)
					: avisar(servidor, varinha, Text.translatable("mensagem.magia.nao_desvendado", feitico.nome()));
		}

		// Raio: contínuo, segura o clique (o gasto de mana acontece em usageTick)
		if (feitico.manifestacao().continuo()) {
			if (servidor != null && Mana.obter(servidor) < feitico.custoMana() / 5f) {
				falhar(world, servidor);
				return TypedActionResult.fail(varinha);
			}
			jogador.setCurrentHand(mao);
			if (servidor != null) Conjuracao.somDeConjurar(servidor.getServerWorld(), servidor, feitico.elemento());
			return TypedActionResult.consume(varinha);
		}

		// Quem decide se o feitiço sai é o servidor (é ele que sabe a mana de verdade)
		if (servidor == null) return TypedActionResult.consume(varinha);
		ServerWorld mundo = servidor.getServerWorld();
		VarinhaData d = dados(varinha);
		Atributos a = d.atributos();
		feitico.ativos().forEach(mod -> mod.aplicar(a));   // Amplificar, Prolongar, Acelerar
		if (com.magia.mana.Torre.afim(jogador, feitico.elemento())) a.somarAfinidade(feitico.elemento(), com.magia.mana.Torre.PONTOS_DE_AFINIDADE);
		if (feitico.elemento() == com.magia.Elemento.FOGO && com.magia.acessorio.ItemDeCabecaItem.usando(jogador, com.magia.Elemento.FOGO)) a.duracao += 0.5f;
		Efeito nucleo = d.essencia().map(Essencias.Essencia::efeito).filter(e -> e.desperto).orElse(null);
		Manifestacao m = feitico.manifestacao();

		LivingEntity alvo = null;
		if (m == Manifestacao.MARCA) {
			// Agachado (Shift): lança a marca em você mesmo
			alvo = jogador.isSneaking() ? jogador : Conjuracao.mirar(jogador, 24);
			if (alvo == null) return avisar(servidor, varinha, Text.translatable("mensagem.magia.sem_alvo"));
		}

		// Requisitos: itens gastos a cada conjuração (no criativo, de graça)
		var requisito = feitico.requisito();
		boolean pagaRequisito = requisito != null && !jogador.isCreative();
		if (pagaRequisito && jogador.getInventory().count(requisito.item()) < requisito.quantidade()) {
			return avisar(servidor, varinha, Text.translatable("mensagem.magia.falta_requisito",
					requisito.quantidade(), requisito.item().getName()));
		}
		if (feitico.elemento() == com.magia.Elemento.NECROMANCIA && m == Manifestacao.INVOCACAO
				&& com.magia.feitico.Servos.servosDe(mundo, jogador.getUuid()).size()
						+ (feitico.usa(com.magia.feitico.Modificador.DIVIDIR) ? 4 : 2) > com.magia.feitico.Servos.MAXIMO) {
			return avisar(servidor, varinha, Text.translatable("mensagem.magia.servos_demais", com.magia.feitico.Servos.MAXIMO));
		}

		// Chapéu do Necromante: efeitos de Necromancia duram 50% a mais
		if (feitico.elemento() == com.magia.Elemento.NECROMANCIA
				&& com.magia.acessorio.ItemDeCabecaItem.usando(jogador, com.magia.Elemento.NECROMANCIA)) a.duracao += 0.5f;
		boolean gratis = jogador.getRandom().nextFloat() < a.chanceGratis;
		// Refreshness: gasta toda a mana (precisa ter pelo menos um pouco)
		boolean refresh = feitico.elemento() == com.magia.Elemento.ARCANO && m == Manifestacao.PESSOAL;
		if (refresh && Mana.obter(servidor) < com.magia.feitico.Basicos.MANA_MINIMA_REFRESH) {
			falhar(world, servidor);
			return avisar(servidor, varinha, Text.translatable("mensagem.magia.refresh.pouca_mana",
					Math.round(com.magia.feitico.Basicos.MANA_MINIMA_REFRESH)));
		}
		float gasto = refresh ? com.magia.feitico.Basicos.custoRefresh(servidor)
				: gratis ? 0f : custo(feitico.custoMana() * com.magia.acessorio.VesteDeMagoItem.fatorDeMana(servidor, feitico.elemento()), a);
		if (!Mana.gastar(servidor, gasto)) {
			falhar(world, servidor);
			return TypedActionResult.fail(varinha);
		}
		if (pagaRequisito) {
			jogador.getInventory().remove(st -> st.isOf(requisito.item()), requisito.quantidade(), jogador.playerScreenHandler.getCraftingInput());
		}
		Conjuracao.somDeConjurar(mundo, jogador, feitico.elemento());
		if (gratis) {
			world.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(),
					SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 1.5f);
		}

		if (feitico.elemento().basico()) {
			com.magia.feitico.Basicos.conjurar(mundo, servidor, m, a, 1.6f * (1 + a.velocidade));
		} else switch (m) {
			case PROJETIL -> Conjuracao.projetil(mundo, jogador, feitico.elemento(), a, nucleo, feitico.ativos());
			// Área: cai onde a mira aponta; agachado (Shift), em volta de você
			case AREA -> Conjuracao.area(mundo, jogador, feitico.elemento(), a,
					jogador.isSneaking() ? jogador.getPos() : Conjuracao.pontoMirado(jogador, 20, feitico.elemento()), feitico.ativos());
			case MARCA -> Conjuracao.marca(mundo, jogador, alvo, feitico.elemento(), a, feitico.ativos());
			// Invocação: onde a mira aponta; agachado (Shift), aos seus pés
			case INVOCACAO -> Conjuracao.invocacao(mundo, jogador, feitico.elemento(), a, jogador.isSneaking(), feitico.ativos());
			case PESSOAL -> Conjuracao.pessoal(mundo, jogador, feitico.elemento(), a);
			default -> { }
		}

		jogador.getItemCooldownManager().set(this, recarga(m.recarga, a));
		jogador.swingHand(mao, true);
		return TypedActionResult.consume(varinha);
	}

	private static float custo(float base, Atributos a) {
		return Math.max(base * 0.25f, base * (1 + a.custo));
	}

	private static int recarga(int base, Atributos a) {
		return Math.max(4, Math.round(base * (1 + a.recarga)));
	}

	// ---------- Raio contínuo ----------

	@Override
	public int getMaxUseTime(ItemStack stack, LivingEntity usuario) {
		return 72000;
	}

	@Override
	public void usageTick(World world, LivingEntity usuario, ItemStack varinha, int ticksRestantes) {
		if (!(usuario instanceof ServerPlayerEntity jogador) || !(world instanceof ServerWorld mundo)) return;
		int usado = getMaxUseTime(varinha, usuario) - ticksRestantes;
		if (usado % 2 != 0) return;

		ItemStack grimorio = GrimorioItem.encontrar(jogador);
		Optional<Feitico> feitico = grimorio.isEmpty() ? Optional.empty() : GrimorioItem.dados(grimorio).atual();
		if (feitico.isEmpty() || !feitico.get().manifestacao().continuo()) {
			jogador.stopUsingItem();
			return;
		}
		Atributos a = dados(varinha).atributos();
		feitico.get().ativos().forEach(mod -> mod.aplicar(a));
		if (com.magia.mana.Torre.afim(jogador, feitico.get().elemento())) a.somarAfinidade(feitico.get().elemento(), com.magia.mana.Torre.PONTOS_DE_AFINIDADE);
		boolean pulso = usado % 4 == 0;   // 5 pulsos por segundo
		if (pulso) {
			boolean gratis = jogador.getRandom().nextFloat() < a.chanceGratis;
			if (!Mana.gastar(jogador, gratis ? 0f : custo(feitico.get().custoMana() / 5f * com.magia.acessorio.VesteDeMagoItem.fatorDeMana(jogador, feitico.get().elemento()), a))) {
				falhar(world, jogador);
				jogador.stopUsingItem();
				return;
			}
		}
		Conjuracao.raio(mundo, jogador, feitico.get().elemento(), a, pulso, feitico.get().ativos());
	}

	@Override
	public void onStoppedUsing(ItemStack varinha, World world, LivingEntity usuario, int ticksRestantes) {
		if (usuario instanceof PlayerEntity jogador) {
			Atributos a = dados(varinha).atributos();
			ItemStack grimorio = GrimorioItem.encontrar(jogador);
			if (!grimorio.isEmpty()) GrimorioItem.dados(grimorio).atual().ifPresent(f -> f.ativos().forEach(mod -> mod.aplicar(a)));
			jogador.getItemCooldownManager().set(this, recarga(Manifestacao.RAIO.recarga, a));
		}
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
