package com.magia.client;

import com.magia.Elemento;
import com.magia.feitico.Feitico;
import com.magia.feitico.GrimorioData;
import com.magia.feitico.SelecionarFeiticoPayload;
import com.magia.item.GrimorioItem;
import com.magia.Magia;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * O grimório aberto: livro de duas páginas com marcadores por elemento na lateral.
 * Página esquerda: feitiços do elemento marcado. Página direita: detalhes do feitiço escolhido.
 *
 * O ícone de cada feitiço é montado na hora (cor do elemento + símbolo da manifestação),
 * então não precisa de um arquivo por combinação.
 */
public class GrimorioScreen extends Screen {
	private static final Identifier LIVRO = Magia.id("textures/gui/grimorio.png");
	private static final int L = 256, A = 200, LINHA = 22, VISIVEIS = 6;
	/** Primeira linha mostrada na lista (rola com a roda do mouse). */
	private int rolagem = 0;
	private static final int TINTA = 0xFF2A1A0A, TINTA_CLARA = 0xFF6E5A40, DOURADO = 0xFF9A6A10, OURO = 0xFFF2C14E;

	private static final Map<Elemento, Integer> CORES = EstiloLivro.CORES;

	private final KeyBinding tecla;
	private Elemento elemento = Elemento.FOGO;
	private int escolhido = -1;   // índice no grimório do feitiço mostrado na página direita
	private int bx, by;

	public GrimorioScreen(KeyBinding tecla) {
		super(Text.translatable("tela.magia.grimorio"));
		this.tecla = tecla;
	}

	private GrimorioData dados() {
		ItemStack grimorio = client.player == null ? ItemStack.EMPTY : GrimorioItem.encontrar(client.player);
		return grimorio.isEmpty() ? null : GrimorioItem.dados(grimorio);
	}

	/** Índices (no grimório) dos feitiços do elemento marcado. */
	private List<Integer> doElemento(GrimorioData d, Elemento e) {
		List<Integer> lista = new ArrayList<>();
		for (int i = 0; i < d.feiticos().size(); i++) {
			if (d.feiticos().get(i).elemento() == e) lista.add(i);
		}
		return lista;
	}

	@Override
	protected void init() {
		bx = (width - L - 14) / 2;
		by = (height - A) / 2;
		GrimorioData d = dados();
		if (d != null && escolhido < 0) {
			d.atual().ifPresent(f -> {
				elemento = f.elemento();
				escolhido = d.indiceAtual();
				mostrar(doElemento(d, elemento), escolhido);
			});
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	// ---------- Desenho ----------

	private com.magia.feitico.Modificador modificadorApontado = null;
	private boolean modificadorApontadoLigado = false;
	/** Onde cada ícone de modificador foi desenhado: {modificador, x, y}. */
	private final List<int[]> iconesModificadores = new java.util.ArrayList<>();

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		GrimorioData d = dados();
		if (d == null) {
			close();
			return;
		}
		super.render(ctx, mouseX, mouseY, delta);

		Elemento tabApontada = marcadores(ctx, d, mouseX, mouseY);
		ctx.drawTexture(LIVRO, bx, by, 0, 0, L, A);
		paginaEsquerda(ctx, d, mouseX, mouseY);
		paginaDireita(ctx, d, mouseX, mouseY);

		if (modificadorApontado != null) {
			List<OrderedText> linhas = new java.util.ArrayList<>();
			linhas.add(modificadorApontado.nome().asOrderedText());
			linhas.addAll(textRenderer.wrapLines(Text.translatable("modificador.magia." + modificadorApontado.id + ".desc")
					.formatted(net.minecraft.util.Formatting.GRAY), 160));
			linhas.add(Text.translatable(modificadorApontadoLigado ? "tela.magia.grimorio.mod_ligado" : "tela.magia.grimorio.mod_desligado")
					.formatted(modificadorApontadoLigado ? net.minecraft.util.Formatting.GREEN : net.minecraft.util.Formatting.DARK_GRAY).asOrderedText());
			ctx.drawOrderedTooltip(textRenderer, linhas, mouseX, mouseY);
		}
		if (tabApontada != null) {
			int n = doElemento(d, tabApontada).size();
			ctx.drawTooltip(textRenderer, List.of(tabApontada.nome(),
					Text.translatable("tela.magia.grimorio.quantos", n).formatted(net.minecraft.util.Formatting.GRAY)), mouseX, mouseY);
		}
	}

	/** Marcadores coloridos saindo da lateral direita do livro. Devolve o que está sob o mouse. */
	private Elemento marcadores(DrawContext ctx, GrimorioData d, int mouseX, int mouseY) {
		Elemento apontado = null;
		for (Elemento e : Elemento.values()) {
			int[] r = retanguloMarcador(e);
			boolean sob = dentro(mouseX, mouseY, r);
			if (sob) apontado = e;
			boolean temFeitico = !doElemento(d, e).isEmpty();
			int cor = CORES.get(e);
			if (!temFeitico) cor = misturar(cor, 0x3A2A1A, 0.6f);
			if (sob && e != elemento) cor = misturar(cor, 0xFFFFFF, 0.15f);
			ctx.fill(r[0], r[1], r[2], r[3], 0xFF1A0A04);
			ctx.fill(r[0], r[1] + 1, r[2] - 1, r[3] - 1, 0xFF000000 | cor);
			ctx.fill(r[0], r[1] + 1, r[2] - 1, r[1] + 2, 0x40FFFFFF);
			if (!temFeitico) ctx.setShaderColor(0.5f, 0.5f, 0.5f, 1f);
			icone(ctx, Magia.id("textures/gui/elemento/" + e.id + ".png"), r[2] - 15, r[1] + 2, 12);
			ctx.setShaderColor(1f, 1f, 1f, 1f);
		}
		return apontado;
	}

	private int[] retanguloMarcador(Elemento e) {
		if (e.basico()) {   // seção dos básicos: uma fita no alto do livro, à esquerda
			int altura = e == elemento ? 20 : 15;
			int x0 = bx + 24, y0 = by - altura + 4;
			return new int[]{x0, y0, x0 + 18, y0 + altura};
		}
		int largura = e == elemento ? 24 : 19;
		int x0 = bx + L - 8, y0 = by + 12 + e.ordinal() * 18;
		return new int[]{x0, y0, x0 + largura, y0 + 16};
	}

	private void paginaEsquerda(DrawContext ctx, GrimorioData d, int mouseX, int mouseY) {
		int x = bx + 18, largura = 99;
		icone(ctx, Magia.id("textures/gui/elemento/" + elemento.id + ".png"), x, by + 16, 16);
		ctx.getMatrices().push();
		ctx.getMatrices().translate(x + 21, by + 19, 0);
		ctx.getMatrices().scale(1.25f, 1.25f, 1f);
		ctx.drawText(textRenderer, Text.literal(elemento.nome().getString()), 0, 0, TINTA, false);
		ctx.getMatrices().pop();
		ornamento(ctx, x, by + 36, largura);

		List<Integer> lista = doElemento(d, elemento);
		if (lista.isEmpty()) {
			int y = by + 46;
			for (OrderedText linha : textRenderer.wrapLines(
					Text.translatable("tela.magia.grimorio.elemento_vazio", elemento.nome().getString()), largura)) {
				ctx.drawText(textRenderer, linha, x, y, TINTA_CLARA, false);
				y += 10;
			}
		}
		rolagem = Math.max(0, Math.min(rolagem, lista.size() - VISIVEIS));
		for (int k = rolagem; k < Math.min(lista.size(), rolagem + VISIVEIS); k++) {
			int i = lista.get(k);
			Feitico f = d.feiticos().get(i);
			int y = by + 42 + (k - rolagem) * LINHA;
			if (i == escolhido) ctx.fill(x - 3, y - 1, x + largura + 1, y + 21, 0x35805020);
			else if (dentro(mouseX, mouseY, linhaDaLista(k - rolagem))) ctx.fill(x - 3, y - 1, x + largura + 1, y + 21, 0x18805020);
			iconeFeitico(ctx, f, x, y, 20);
			String nome = textRenderer.trimToWidth(f.nome().getString(), largura - 26);
			ctx.drawText(textRenderer, nome, x + 25, y + 2, i == d.indiceAtual() ? DOURADO : TINTA, false);
			Text sub = Text.literal(f.manifestacao().nome().getString());
			pequeno(ctx, sub, x + 25, y + 12, TINTA_CLARA);
			if (i == d.indiceAtual()) {
				ctx.fill(x + largura - 4, y + 6, x + largura, y + 10, 0xFF000000 | OURO);   // marca de preparado
			}
		}

		// Barra de rolagem de couro, quando a lista não cabe
		if (lista.size() > VISIVEIS) {
			int topo = by + 42, altura = VISIVEIS * LINHA - 2, bx0 = x + largura + 3;
			ctx.fill(bx0, topo, bx0 + 3, topo + altura, 0x30805020);
			int alturaPolegar = Math.max(10, altura * VISIVEIS / lista.size());
			int pos = topo + (altura - alturaPolegar) * rolagem / (lista.size() - VISIVEIS);
			ctx.fill(bx0, pos, bx0 + 3, pos + alturaPolegar, 0xFF5A2E14);
			ctx.fill(bx0, pos, bx0 + 1, pos + alturaPolegar, 0xFF7A4420);
		}

		Text total = Text.translatable("tooltip.magia.grimorio.paginas", d.feiticos().size());
		pequeno(ctx, total, x, by + A - 22, TINTA_CLARA);
	}

	private int[] linhaDaLista(int k) {
		int x = bx + 18, y = by + 42 + k * LINHA;
		return new int[]{x - 3, y - 1, x + 100, y + 21};
	}

	private void paginaDireita(DrawContext ctx, GrimorioData d, int mouseX, int mouseY) {
		int x = bx + 139, largura = 99;
		if (escolhido < 0 || escolhido >= d.feiticos().size()) {
			ctx.drawText(textRenderer, Text.translatable("tela.magia.grimorio"), x, by + 20, TINTA, false);
			ornamento(ctx, x, by + 36, largura);
			int y = by + 46;
			for (OrderedText linha : textRenderer.wrapLines(Text.translatable(
					d.feiticos().isEmpty() ? "tela.magia.grimorio.vazio" : "tela.magia.grimorio.dica"), largura)) {
				ctx.drawText(textRenderer, linha, x, y, TINTA_CLARA, false);
				y += 10;
			}
			return;
		}

		Feitico f = d.feiticos().get(escolhido);
		iconeFeitico(ctx, f, x, by + 16, 28);
		int y = by + 18;
		for (OrderedText linha : textRenderer.wrapLines(Text.literal(f.nome().getString()), largura - 33)) {
			ctx.drawText(textRenderer, linha, x + 33, y, TINTA, false);
			y += 10;
		}
		ornamento(ctx, x, by + 50, largura);

		y = by + 56;
		// Espaço que sobra para a descrição sem passar por cima dos modificadores e do botão
		var mf = f.manifestacao();
		int rodape = 18 + (f.requisito() != null ? 9 : 0)
				+ (mf == com.magia.feitico.Manifestacao.MARCA || mf == com.magia.feitico.Manifestacao.AREA
						|| mf == com.magia.feitico.Manifestacao.INVOCACAO ? 9 : 0)
				+ (f.elemento() == com.magia.Elemento.NECROMANCIA && mf == com.magia.feitico.Manifestacao.INVOCACAO ? 15 : 0);
		int limite = (f.modificadores().isEmpty() ? by + A - 34 : by + A - 60) - rodape - 6;
		Text desc = Text.translatable("feitico.magia." + f.elemento().id + "." + mf.id + ".desc");
		float escala = 1f;
		List<OrderedText> linhasDesc = textRenderer.wrapLines(desc, largura);
		// texto longo demais: diminui a letra até caber
		while (escala > 0.7f && y + linhasDesc.size() * 10 * escala > limite) {
			escala -= 0.05f;
			linhasDesc = textRenderer.wrapLines(desc, (int) (largura / escala));
		}
		ctx.getMatrices().push();
		ctx.getMatrices().translate(x, y, 0);
		ctx.getMatrices().scale(escala, escala, 1);
		int ly = 0;
		for (OrderedText linha : linhasDesc) {
			ctx.drawText(textRenderer, linha, 0, ly, TINTA, false);
			ly += 10;
		}
		ctx.getMatrices().pop();
		y += Math.round(ly * escala) + 6;
		int custo = Math.round(f.custoMana() * (client.player != null
				? com.magia.acessorio.VesteDeMagoItem.fatorDeMana(client.player, f.elemento()) : 1f));
		if (f.elemento().basico() && f.manifestacao() == com.magia.feitico.Manifestacao.PESSOAL) {
			pequeno(ctx, Text.translatable("tela.magia.grimorio.mana_toda"), x, y, TINTA_CLARA);
		} else {
			pequeno(ctx, Text.translatable(f.manifestacao().continuo() ? "tela.magia.grimorio.mana_por_segundo"
					: "tela.magia.grimorio.mana", custo), x, y, TINTA_CLARA);
		}
		// Duração
		int dur = f.duracaoBase();
		Text duracao = dur == Feitico.ATE_MORRER ? Text.translatable("tela.magia.grimorio.duracao_ate_morrer")
				: f.manifestacao().continuo() ? Text.translatable("tela.magia.grimorio.duracao_segurar")
				: dur == 0 ? Text.translatable("tela.magia.grimorio.duracao_instantaneo")
				: Text.translatable("tela.magia.grimorio.duracao", dur);
		pequeno(ctx, duracao, x, y + 9, TINTA_CLARA);
		int linha = y + 18;
		// Requisito (itens gastos a cada vez)
		var requisito = f.requisito();
		if (requisito != null) {
			pequeno(ctx, Text.translatable("tela.magia.grimorio.requisito", requisito.quantidade(),
					requisito.item().getName()), x, linha, 0xFF8A3A20);
			linha += 9;
		}
		if (f.manifestacao() == com.magia.feitico.Manifestacao.MARCA) {
			pequeno(ctx, Text.translatable("tela.magia.grimorio.em_si"), x, linha, DOURADO);
		} else if (f.manifestacao() == com.magia.feitico.Manifestacao.AREA) {
			pequeno(ctx, Text.translatable("tela.magia.grimorio.em_volta"), x, linha, DOURADO);
		} else if (f.manifestacao() == com.magia.feitico.Manifestacao.INVOCACAO) {
			pequeno(ctx, Text.translatable("tela.magia.grimorio.aos_pes"), x, linha, DOURADO);
		}
		if (f.manifestacao() == com.magia.feitico.Manifestacao.MARCA || f.manifestacao() == com.magia.feitico.Manifestacao.AREA
				|| f.manifestacao() == com.magia.feitico.Manifestacao.INVOCACAO) {
			linha += 9;
		}

		// Servos: botão para desfazer os que estão de pé
		botaoDispensar = null;
		if (f.elemento() == com.magia.Elemento.NECROMANCIA && f.manifestacao() == com.magia.feitico.Manifestacao.INVOCACAO) {
			Text t = Text.translatable("tela.magia.grimorio.dispensar");
			int w = textRenderer.getWidth(t) + 10, y0 = linha + 2;
			botaoDispensar = new int[]{x + (largura - w) / 2, y0, x + (largura + w) / 2, y0 + 12};
			boolean sob = dentro(mouseX, mouseY, botaoDispensar);
			ctx.fill(botaoDispensar[0], y0, botaoDispensar[2], y0 + 12, 0xFF2A1208);
			ctx.fill(botaoDispensar[0] + 1, y0 + 1, botaoDispensar[2] - 1, y0 + 11, sob ? 0xFF4A3A40 : 0xFF2E2B33);
			ctx.drawText(textRenderer, t, botaoDispensar[0] + 5, y0 + 2, 0xFFD8D0C0, false);
			linha += 15;
		}

		// Modificadores escritos no altar: uma bandeja logo acima do botão, um encaixe para cada
		// (clique liga/desliga; aceso com moldura dourada = ligado, apagado = desligado)
		modificadorApontado = null;
		iconesModificadores.clear();
		if (!f.modificadores().isEmpty()) {
			int topo = Math.min(Math.max(linha + 2, by + A - 58), by + A - 56), alt = 22;
			ctx.fill(x, topo, x + largura, topo + alt, 0x22805020);           // fundo afundado
			ctx.fill(x, topo, x + largura, topo + 1, 0x55603818);             // sombra em cima
			ctx.fill(x, topo + alt - 1, x + largura, topo + alt, 0x40FFF4D8); // luz embaixo
			int n = f.modificadores().size(), celula = largura / 5;
			int inicio = x + (largura - n * celula) / 2;                       // centralizados
			for (int k = 0; k < n; k++) {
				com.magia.feitico.Modificador mod = f.modificadores().get(k);
				int ix = inicio + k * celula + (celula - 14) / 2, iy = topo + 4;
				boolean ligado = f.usa(mod);
				boolean sob = mouseX >= ix - 1 && mouseX < ix + 15 && mouseY >= iy - 1 && mouseY < iy + 15;
				if (ligado) ctx.fill(ix - 1, iy - 1, ix + 15, iy + 15, 0xFF000000 | OURO);
				EstiloLivro.iconeModificador(ctx, mod, ix, iy, 14);
				if (!ligado) ctx.fill(ix, iy, ix + 14, iy + 14, 0xB8E8D8B0);
				if (sob) {
					ctx.fill(ix, iy, ix + 14, iy + 14, 0x30FFFFFF);
					modificadorApontado = mod;
					modificadorApontadoLigado = ligado;
				}
				iconesModificadores.add(new int[]{mod.ordinal(), ix - 1, iy - 1});
			}
		}

		// Botão "Preparar"
		int[] b = botaoPreparar();
		if (escolhido == d.indiceAtual()) {
			Text t = Text.translatable("tela.magia.grimorio.preparado");
			ctx.drawText(textRenderer, t, x + (largura - textRenderer.getWidth(t)) / 2, b[1] + 4, DOURADO, false);
		} else {
			boolean sob = dentro(mouseX, mouseY, b);
			ctx.fill(b[0], b[1], b[2], b[3], 0xFF2A1208);
			ctx.fill(b[0] + 1, b[1] + 1, b[2] - 1, b[3] - 1, sob ? 0xFF7A4420 : 0xFF5A2E14);
			ctx.fill(b[0] + 1, b[1] + 1, b[2] - 1, b[1] + 2, 0x30FFFFFF);
			Text t = Text.translatable("tela.magia.grimorio.preparar");
			ctx.drawText(textRenderer, t, x + (largura - textRenderer.getWidth(t)) / 2, b[1] + 4, 0xFFECDCB0, false);
		}
	}

	private int[] botaoDispensar;

	private int[] botaoPreparar() {
		int x = bx + 139;
		return new int[]{x + 10, by + A - 32, x + 89, by + A - 16};
	}

	private void iconeFeitico(DrawContext ctx, Feitico f, int x, int y, int tamanho) {
		EstiloLivro.iconeFeitico(ctx, f, x, y, tamanho);
	}

	private void icone(DrawContext ctx, Identifier textura, int x, int y, int tamanho) {
		ctx.drawTexture(textura, x, y, tamanho, tamanho, 0, 0, 16, 16, 16, 16);
	}

	private void ornamento(DrawContext ctx, int x, int y, int largura) {
		ctx.fill(x, y, x + largura, y + 1, 0x808A6A38);
		int meio = x + largura / 2;
		ctx.fill(meio - 2, y - 1, meio + 2, y + 2, 0xFF8A6A38);
	}

	private void pequeno(DrawContext ctx, Text texto, int x, int y, int cor) {
		ctx.getMatrices().push();
		ctx.getMatrices().translate(x, y, 0);
		ctx.getMatrices().scale(0.8f, 0.8f, 1f);
		ctx.drawText(textRenderer, texto, 0, 0, cor, false);
		ctx.getMatrices().pop();
	}

	private static boolean dentro(double mx, double my, int[] r) {
		return mx >= r[0] && mx < r[2] && my >= r[1] && my < r[3];
	}

	private static int misturar(int a, int b, float t) {
		return EstiloLivro.misturar(a, b, t);
	}

	// ---------- Cliques e teclas ----------

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int botao) {
		GrimorioData d = dados();
		if (d == null) return super.mouseClicked(mouseX, mouseY, botao);

		for (Elemento e : Elemento.values()) {
			if (dentro(mouseX, mouseY, retanguloMarcador(e))) {
				if (e != elemento) {
					elemento = e;
					List<Integer> lista = doElemento(d, e);
					escolhido = lista.contains(d.indiceAtual()) ? d.indiceAtual() : (lista.isEmpty() ? -1 : lista.get(0));
					mostrar(lista, escolhido);
					som(1.0f);
				}
				return true;
			}
		}
		List<Integer> lista = doElemento(d, elemento);
		for (int k = rolagem; k < Math.min(lista.size(), rolagem + VISIVEIS); k++) {
			if (dentro(mouseX, mouseY, linhaDaLista(k - rolagem))) {
				escolhido = lista.get(k);
				som(1.4f);
				return true;
			}
		}
		if (botaoDispensar != null && dentro(mouseX, mouseY, botaoDispensar)) {
			ClientPlayNetworking.send(new com.magia.feitico.DispensarServosPayload());
			client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_SKELETON_DEATH, 0.7f));
			return true;
		}
		if (escolhido >= 0 && escolhido < d.feiticos().size()) {
			for (int[] icone : iconesModificadores) {
				if (mouseX >= icone[1] && mouseX < icone[1] + 16 && mouseY >= icone[2] && mouseY < icone[2] + 16) {
					var mod = com.magia.feitico.Modificador.values()[icone[0]];
					ClientPlayNetworking.send(new com.magia.feitico.AlternarModificadorPayload(escolhido, mod));
					boolean ligando = !d.feiticos().get(escolhido).usa(mod);
					client.getSoundManager().play(PositionedSoundInstance.master(
							ligando ? SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME : SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, ligando ? 1.4f : 0.8f));
					return true;
				}
			}
		}
		if (escolhido >= 0 && escolhido < d.feiticos().size() && escolhido != d.indiceAtual()
				&& dentro(mouseX, mouseY, botaoPreparar())) {
			ClientPlayNetworking.send(new SelecionarFeiticoPayload(escolhido));
			client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, 1.6f, 0.5f));
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, botao);
	}

	/** Rola a lista até a linha do feitiço "indice" aparecer. */
	private void mostrar(List<Integer> lista, int indice) {
		int k = lista.indexOf(indice);
		rolagem = k < 0 ? 0 : Math.max(0, k - VISIVEIS / 2);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (mouseX < bx + L / 2.0) {   // página da esquerda
			rolagem -= (int) Math.signum(vertical);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}

	private void som(float tom) {
		client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, tom));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (tecla != null && tecla.matchesKey(keyCode, scanCode)) {   // R de novo fecha
			close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
