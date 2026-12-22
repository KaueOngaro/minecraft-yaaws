package com.magia.client;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.mana.Energia;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.Random;

/**
 * O feixe que sai do Cristal de Mana. Cada escola tem o seu: fogo queimando, raio em zigue-zague,
 * vento em espiral, pedras flutuando... Tudo desenhado a partir da origem, para cima.
 */
final class FeixeDeMana {
	private static final int BRILHO = 0xF000F0;

	// Medidas do desenho atual (mudam entre a torre e as magias)
	private float topo;       // comprimento das colunas
	private float detalhe;    // até onde vão espirais e galhos (mais longe nem se vê)
	private float subida;     // trecho onde faíscas e pedras circulam
	private float folga;      // distância extra das pedras até o feixe
	private float escala;     // tamanho das peças em volta
	private boolean infinito;

	private final ModelPart pedras = ModelosDeProjetil.terra(), gelo = ModelosDeProjetil.gelo(), vazio = ModelosDeProjetil.vazio();

	static Identifier textura(Elemento e) {
		return Magia.id("textures/entity/feixe/" + Energia.de(e).asString() + ".png");
	}

	/** O feixe da torre, até o céu. t = tempo em ticks; r = meia largura; semente = diferente em cada torre. */
	void torre(Elemento e, float t, float r, long semente, MatrixStack m, VertexConsumerProvider vc) {
		infinito = true;
		topo = 512;
		detalhe = 72;
		subida = 28;
		folga = 0.45f;
		escala = 1;
		desenhar(e, t, r, semente, m, vc);
	}

	/** Uma magia: o mesmo efeito, só que fino, rápido e com fim. */
	void magia(Elemento e, float t, float r, long semente, float comprimento, MatrixStack m, VertexConsumerProvider vc) {
		infinito = false;
		topo = detalhe = subida = comprimento;
		folga = 0.1f;
		escala = 0.38f;
		desenhar(e, t * 2.5f, r, semente, m, vc);
	}

	private void desenhar(Elemento e, float t, float r, long semente, MatrixStack m, VertexConsumerProvider vc) {
		Identifier tex = textura(e);
		RenderLayer solido = RenderLayer.getBeaconBeam(tex, false), claro = RenderLayer.getBeaconBeam(tex, true);
		switch (e == null ? Elemento.ARCANO : e) {
			case FOGO -> chamas(t, r, semente, m, vc, solido, claro, 0xFFFFB040);
			case NECROMANCIA -> {   // fogo de alma, mais lento, com almas subindo em espiral
				chamas(t * 0.6f, r, semente, m, vc, solido, claro, 0xFF7FFFE8);
				for (int i = 0; i < 2; i++) espiral(m, vc.getBuffer(claro), r * 3.2f, 0.16f, 5f, t * -0.03f + i * 0.5f, 0x90FFFFFF, t * 0.02f);
			}
			case AGUA -> {   // coluna d'água com dois jatos enrolados e gotas caindo
				coluna(m, vc.getBuffer(solido), r * 0.8f, t * 0.06f, t * 2, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.7f, t * 0.035f, -t, 0x70FFFFFF);
				for (int i = 0; i < 2; i++) espiral(m, vc.getBuffer(claro), r * 2.4f, 0.22f, 3.2f, t * 0.03f + i * 0.5f, 0xC0FFFFFF, t * 0.05f);
				faiscas(m, vc.getBuffer(claro), 36, r * 3.5f, 0.05f, -0.22f, t, semente, 0xE0C8ECFF);
			}
			case AR -> {   // redemoinho: sem miolo, só vento girando
				coluna(m, vc.getBuffer(claro), r * 0.7f, t * 0.12f, t * 8, 0x50FFFFFF);
				for (int i = 0; i < 3; i++) espiral(m, vc.getBuffer(claro), r * (1.6f + i * 0.9f), 0.3f + i * 0.08f, 3.5f + i * 1.5f, t * (0.07f - i * 0.012f) + i / 3f, 0x78FFFFFF, t * 0.03f);
				faiscas(m, vc.getBuffer(claro), 30, r * 4.5f, 0.035f, 0.35f, t, semente, 0xB0FFFFFF);
			}
			case TERRA -> {   // veio de âmbar com pedregulhos subindo em volta
				coluna(m, vc.getBuffer(solido), r * 0.8f, t * 0.012f, t * 0.6f, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.35f, t * 0.02f, -t * 0.8f, 0x50FFC860);
				flutuando(pedras, new String[]{"pedra", "musgo"}, Elemento.TERRA, false, 18, r * 2 + folga, 0.045f, 0.75f, t, semente, m, vc);
				faiscas(m, vc.getBuffer(claro), 24, r * 3, 0.04f, 0.06f, t, semente, 0xE0FFC050);
			}
			case TROVAO -> {   // raio de verdade: muda de caminho a cada 2 ticks
				Identifier luz = textura(Elemento.LUZ);
				RenderLayer miolo = RenderLayer.getBeaconBeam(luz, false), halo = RenderLayer.getBeaconBeam(luz, true);
				coluna(m, vc.getBuffer(halo), r * 2.4f, 0, t, 0x20FFE860);
				long quadro = (long) (t / 2);
				raio(m, vc, miolo, halo, r * 0.42f, r * 2.6f, semente * 31 + quadro, true);
				raio(m, vc, miolo, halo, r * 0.22f, r * 4.5f, semente * 17 + quadro / 2 + 99, false);
				faiscas(m, vc.getBuffer(halo), 26, r * 5, 0.04f, 0.5f, t, semente, 0xFFFFF4A0);
			}
			case GELO -> {   // pilar facetado de gelo com estacas em volta e neve caindo
				coluna(m, vc.getBuffer(solido), r * 0.7f, 0, 0, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.25f, t * 0.004f, 22.5f, 0xA0FFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.25f, t * 0.004f, 67.5f, 0xA0FFFFFF);
				flutuando(gelo, new String[]{"estaca"}, Elemento.GELO, true, 14, r * 2 + folga, 0.03f, 0.7f, t, semente, m, vc);
				faiscas(m, vc.getBuffer(claro), 50, r * 5, 0.035f, -0.05f, t, semente, 0xF0FFFFFF);
			}
			case NATUREZA -> {   // cipós trançados com folhas soltas
				coluna(m, vc.getBuffer(solido), r * 0.55f, t * 0.015f, t, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.9f, t * 0.03f, -t, 0x38C8FF90);
				for (int i = 0; i < 3; i++) espiral(m, vc.getBuffer(solido), r * 1.7f, 0.2f, 4f, (i == 1 ? -1 : 1) * t * 0.012f + i / 3f, i == 1 ? 0xFFC8E8A0 : 0xFFFFFFFF, 0, i == 1);
				faiscas(m, vc.getBuffer(claro), 40, r * 4, 0.06f, 0.05f, t, semente, 0xFF9CE070);
			}
			case LUZ -> {   // coluna dourada com halos largos que respiram
				float pulso = 1 + 0.12f * MathHelper.sin(t * 0.1f);
				coluna(m, vc.getBuffer(solido), r * 0.8f, t * 0.04f, t * 2, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.7f * pulso, t * 0.02f, -t, 0x70FFFFFF);
				coluna(m, vc.getBuffer(claro), r * 3f * pulso, t * 0.01f, t * 0.7f, 0x38FFFFFF);
				coluna(m, vc.getBuffer(claro), r * 4.6f / pulso, t * 0.01f, 45 - t * 0.5f, 0x1CFFFFFF);
				faiscas(m, vc.getBuffer(claro), 50, r * 5, 0.05f, 0.09f, t, semente, 0xFFFFF6C8);
			}
			case VAZIO -> {   // miolo negro com anéis roxos subindo
				coluna(m, vc.getBuffer(solido), r, t * -0.03f, t, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.8f, t * -0.05f, -t * 1.5f, 0x68C070FF);
				int aneis = infinito ? 12 : Math.max(2, Math.round(topo / 1.2f));
				float volta = infinito ? 36f : topo;
				for (int i = 0; i < aneis; i++) {
					float y = MathHelper.floorMod(t * 0.07f + i * volta / aneis, volta), s = (r * 3f + 0.12f * escala) * afinar(y) * (1 + 0.25f * MathHelper.sin(t * 0.08f + i * 1.7f)) * 16 / 6f;
					m.push();
					m.translate(0, y, 0);
					m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(14 * MathHelper.sin(i * 2.3f)));
					m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * (i % 2 == 0 ? 5 : -5)));
					m.scale(s, 1.2f * escala, s);
					vazio.getChild("anel").render(m, vc.getBuffer(RenderLayer.getEntityCutoutNoCull(DesenhoDeProjetil.textura(Elemento.VAZIO))), BRILHO, OverlayTexture.DEFAULT_UV);
					m.pop();
				}
				faiscas(m, vc.getBuffer(claro), 36, r * 4.5f, 0.045f, -0.1f, t, semente, 0xFFD8A0FF);
			}
			default -> {   // mana pura
				coluna(m, vc.getBuffer(solido), r * 0.8f, t * 0.05f, t * 2, 0xFFFFFFFF);
				coluna(m, vc.getBuffer(claro), r * 1.6f, t * 0.03f, -t, 0x60FFFFFF);
				espiral(m, vc.getBuffer(claro), r * 2.3f, 0.12f, 5f, t * 0.02f, 0x90FFFFFF, t * 0.03f);
			}
		}
	}

	/** Miolo em brasa, duas camadas de chama que giram e balançam, e fagulhas. */
	private void chamas(float t, float r, long semente, MatrixStack m, VertexConsumerProvider vc, RenderLayer solido, RenderLayer claro, int fagulha) {
		coluna(m, vc.getBuffer(solido), r * 0.75f, t * 0.12f, t * 3, 0xFFFFFFFF);
		float a = 1 + 0.1f * MathHelper.sin(t * 0.5f), b = 1 + 0.12f * MathHelper.sin(t * 0.37f + 2);
		coluna(m, vc.getBuffer(claro), r * 1.45f * a, t * 0.09f, -t * 4, 0x90FFFFFF);
		coluna(m, vc.getBuffer(claro), r * 2.3f * b, t * 0.07f, t * 2.5f, 0x48FFFFFF);
		for (int i = 0; i < 3; i++) espiral(m, vc.getBuffer(claro), r * 2f * b, 0.35f, 6f, t * 0.05f + i / 3f, 0x80FFFFFF, t * 0.12f);
		faiscas(m, vc.getBuffer(claro), 60, r * 4, 0.05f, 0.22f, t, semente, fagulha);
	}

	// ---------- Peças ----------

	/** Coluna quadrada até o céu; "sobe" desliza a textura, "giro" em graus. */
	private void coluna(MatrixStack m, VertexConsumer v, float r, float sobe, float giro, int cor) {
		m.push();
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(giro % 360));
		MatrixStack.Entry e = m.peek();
		sobe = MathHelper.fractionalPart(sobe);
		float[][] q = {{-r, -r}, {-r, r}, {r, r}, {r, -r}};
		float trecho = 32;   // em trechos, para a ordem de transparência e a precisão da textura ficarem boas
		for (float y = 0, passo; y < topo; y += passo) {
			passo = infinito || y >= 1.6f ? trecho : 0.4f;   // pedaços curtos no começo, para afinar
			float ate = Math.min(passo, topo - y), k = infinito ? 1 : 2;   // nas magias a textura repete mais, por serem finas
			for (int i = 0; i < 4; i++) {
				float[] a = q[i], b = q[(i + 1) % 4];
				quad(e, v, a[0], y, a[1], b[0], y, b[1], b[0], y + ate, b[1], a[0], y + ate, a[1], 0, sobe + ate * k, 1, sobe, cor, false);
			}
		}
		m.pop();
	}

	private void espiral(MatrixStack m, VertexConsumer v, float r, float largura, float passo, float fase, int cor, float sobe) {
		espiral(m, v, r, largura, passo, fase, cor, sobe, false);
	}

	/** Fita enrolada em volta do feixe: "passo" = blocos por volta; some aos poucos no alto. */
	private void espiral(MatrixStack m, VertexConsumer v, float r, float largura, float passo, float fase, int cor, float sobe, boolean invertida) {
		MatrixStack.Entry e = m.peek();
		if (!infinito) {
			largura *= 0.4f;
			passo *= 0.3f;
		}
		int porVolta = infinito ? 14 : 10, n = Math.max(1, (int) (detalhe / passo * porVolta));
		float ddy = passo / porVolta, s = invertida ? -1 : 1;
		sobe = MathHelper.fractionalPart(sobe);
		for (int i = 0; i < n; i++) {
			float a0 = (s * i / (float) porVolta - fase) * MathHelper.TAU, a1 = (s * (i + 1) / (float) porVolta - fase) * MathHelper.TAU;
			float x0 = MathHelper.cos(a0) * r, z0 = MathHelper.sin(a0) * r, x1 = MathHelper.cos(a1) * r, z1 = MathHelper.sin(a1) * r;
			float y = i * ddy;
			int c = apagar(cor, infinito ? Math.min(1f, (n - i) / (n * 0.4f)) : 1f);
			quad(e, v, x0, y, z0, x1, y + ddy, z1, x1, y + ddy + largura, z1, x0, y + largura, z0, i * 0.25f, sobe + 0.6f, (i + 1) * 0.25f, sobe, c, true);
		}
	}

	/** Pontinhos de energia (duas placas cruzadas) subindo ou, com velocidade negativa, caindo. */
	private void faiscas(MatrixStack m, VertexConsumer v, int n, float raio, float tamanho, float velocidade, float t, long semente, int cor) {
		Random rnd = new Random(semente);
		MatrixStack.Entry e = m.peek();
		float alto = subida;
		if (!infinito) {
			n = Math.max(6, (int) (n * Math.min(1f, alto / 16)));
			tamanho *= 0.45f;
		}
		for (int i = 0; i < n; i++) {
			float a = rnd.nextFloat() * MathHelper.TAU + t * 0.02f * (rnd.nextFloat() - 0.5f), d = raio * (0.35f + 0.65f * rnd.nextFloat());
			float y = MathHelper.floorMod(rnd.nextFloat() * alto + t * velocidade * (0.6f + 0.8f * rnd.nextFloat()), alto);
			float f = Math.min(1f, Math.min(y, alto - y) / (infinito ? 3f : 0.6f)), s = tamanho * (0.6f + 0.8f * rnd.nextFloat()) * (0.4f + 0.6f * f);
			float x = MathHelper.cos(a) * d, z = MathHelper.sin(a) * d, u = rnd.nextInt(16) / 16f, w = rnd.nextInt(16) / 16f;
			int c = apagar(cor, f);
			quad(e, v, x - s, y - s, z - s, x + s, y - s, z + s, x + s, y + s, z + s, x - s, y + s, z - s, u, w, u + 0.06f, w + 0.06f, c, true);
			quad(e, v, x - s, y - s, z + s, x + s, y - s, z - s, x + s, y + s, z - s, x - s, y + s, z + s, u, w, u + 0.06f, w + 0.06f, c, true);
		}
	}

	/** Raio em zigue-zague, com halo e, se "galhos", ramificações. Cada semente dá um caminho. */
	private void raio(MatrixStack m, VertexConsumerProvider vc, RenderLayer miolo, RenderLayer halo, float grosso, float desvio, long semente, boolean galhos) {
		Random rnd = new Random(semente);
		MatrixStack.Entry e = m.peek();
		float x = 0, y = 0, z = 0;
		float limite = Math.min(200, topo);
		while (y < limite) {
			float passo = (0.7f + rnd.nextFloat() * 1.3f) * (infinito ? 1 + y / 40f : 0.45f);
			boolean ultimo = y + passo >= limite && !infinito;   // na magia, o raio termina bem no alvo
			if (ultimo) desvio = 0;
			float nx = (rnd.nextFloat() - 0.5f) * 2 * desvio, nz = (rnd.nextFloat() - 0.5f) * 2 * desvio, ny = ultimo ? limite : y + passo;
			trecho(e, vc, miolo, halo, x, y, z, nx, ny, nz, grosso);
			if (galhos && y < detalhe && !ultimo && rnd.nextInt(4) == 0) {
				float gx = nx, gy = ny, gz = nz, a = rnd.nextFloat() * MathHelper.TAU;
				for (int i = 0; i < 3; i++) {
					float hx = gx + MathHelper.cos(a) * (0.3f + 0.4f * rnd.nextFloat()) * escala, hy = gy + (0.15f + 0.6f * rnd.nextFloat()) * escala, hz = gz + MathHelper.sin(a) * (0.3f + 0.4f * rnd.nextFloat()) * escala;
					trecho(e, vc, miolo, halo, gx, gy, gz, hx, hy, hz, grosso * (0.6f - 0.15f * i));
					gx = hx;
					gy = hy;
					gz = hz;
					a += (rnd.nextFloat() - 0.5f) * 1.6f;
				}
			}
			x = nx;
			y = ny;
			z = nz;
		}
	}

	/** Um pedaço do raio: miolo branco e halo amarelo. */
	private void trecho(MatrixStack.Entry e, VertexConsumerProvider vc, RenderLayer miolo, RenderLayer halo,
			float x0, float y0, float z0, float x1, float y1, float z1, float g) {
		prisma(e, vc.getBuffer(miolo), x0, y0, z0, x1, y1, z1, g, 0xFFFFFFFF);
		prisma(e, vc.getBuffer(halo), x0, y0, z0, x1, y1, z1, g * 2.4f, 0x58FFE040);
	}

	private void prisma(MatrixStack.Entry e, VertexConsumer v, float x0, float y0, float z0, float x1, float y1, float z1, float g, int cor) {
		float[][] q = {{-g, -g}, {-g, g}, {g, g}, {g, -g}};
		for (int i = 0; i < 4; i++) {
			float[] a = q[i], b = q[(i + 1) % 4];
			quad(e, v, x0 + a[0], y0, z0 + a[1], x0 + b[0], y0, z0 + b[1], x1 + b[0], y1, z1 + b[1], x1 + a[0], y1, z1 + a[1], 0.4f, 0.5f, 0.6f, 0, cor, true);
		}
	}

	/** Modelos (pedras, estacas) subindo devagar em espiral; crescem ao sair do cristal e encolhem no alto. */
	private void flutuando(ModelPart modelo, String[] partes, Elemento el, boolean emPe, int n, float raio, float sobe, float tamanho,
			float t, long semente, MatrixStack m, VertexConsumerProvider vc) {
		Random rnd = new Random(semente + 5);
		float alto = infinito ? 26 : subida, borda = infinito ? 1 : 0.25f;
		if (!infinito) n = Math.max(3, Math.round(alto * 1.3f));
		Identifier tex = DesenhoDeProjetil.textura(el);
		VertexConsumer v = vc.getBuffer(emPe ? RenderLayer.getEntityTranslucent(tex) : RenderLayer.getEntityCutoutNoCull(tex));
		for (int i = 0; i < n; i++) {
			float y = MathHelper.floorMod(i * alto / n + t * sobe, alto), a = i * 2.4f + t * 0.025f;
			float s = tamanho * escala * (0.45f + 0.55f * rnd.nextFloat()) * Math.min(1f, Math.min(y / 1.5f, (alto - y) / 4f) / borda), d = raio * (0.8f + 0.5f * rnd.nextFloat());
			m.push();
			d *= afinar(y);
			m.translate(MathHelper.cos(a) * d, y, MathHelper.sin(a) * d);
			if (emPe) {
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 3 + i * 40));
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(78 + 24 * rnd.nextFloat()));   // ponta para cima
			} else {
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 2 + i * 70));
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(t * 1.5f + i * 50));
			}
			m.scale(s, s, s);
			for (String p : partes) modelo.getChild(p).render(m, v, BRILHO, OverlayTexture.DEFAULT_UV);
			m.pop();
		}
	}

	/** Nas magias, o começo é fino como a ponta da varinha e engrossa até 1,6 bloco. */
	private float afinar(float y) {
		return infinito ? 1f : MathHelper.clamp(0.12f + y * 0.55f, 0.12f, 1f);
	}

	private static int apagar(int cor, float f) {
		return (int) ((cor >>> 24) * Math.max(0, Math.min(1, f))) << 24 | (cor & 0xFFFFFF);
	}

	/** Um retângulo; "dupla" desenha também o verso. */
	private void quad(MatrixStack.Entry e, VertexConsumer v, float x0, float y0, float z0, float x1, float y1, float z1,
			float x2, float y2, float z2, float x3, float y3, float z3, float u0, float v0, float u1, float v1, int cor, boolean dupla) {
		ponto(e, v, x0, y0, z0, u0, v0, cor);
		ponto(e, v, x1, y1, z1, u1, v0, cor);
		ponto(e, v, x2, y2, z2, u1, v1, cor);
		ponto(e, v, x3, y3, z3, u0, v1, cor);
		if (!dupla) return;
		ponto(e, v, x3, y3, z3, u0, v1, cor);
		ponto(e, v, x2, y2, z2, u1, v1, cor);
		ponto(e, v, x1, y1, z1, u1, v0, cor);
		ponto(e, v, x0, y0, z0, u0, v0, cor);
	}

	private void ponto(MatrixStack.Entry e, VertexConsumer v, float x, float y, float z, float u, float w, int cor) {
		float f = afinar(y);
		v.vertex(e, x * f, y, z * f).color(cor).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(BRILHO).normal(e, 0, 1, 0);
	}
}
