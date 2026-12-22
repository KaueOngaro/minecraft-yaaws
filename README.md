<h1 align="center">You are a wizard Steve</h1>
<p align="center"><img src="docs/img/chapeu_do_necromante.png" width="48" alt=""> <img src="docs/img/coroa_ignea.png" width="48" alt=""> <img src="docs/img/elmo_das_mares.png" width="48" alt=""> <img src="docs/img/capuz_dos_ventos.png" width="48" alt=""> <img src="docs/img/elmo_de_pedra.png" width="48" alt=""> <img src="docs/img/coroa_da_tempestade.png" width="48" alt=""> <img src="docs/img/tiara_de_gelo.png" width="48" alt=""> <img src="docs/img/coroa_de_folhas.png" width="48" alt=""> <img src="docs/img/aureola.png" width="48" alt=""> <img src="docs/img/capuz_do_vazio.png" width="48" alt=""></p>
<p align="center"><b>Um mod de magia para Minecraft Java 1.21.1 (Fabric)</b><br>Escreva feitiços num grimório, monte sua própria varinha e vista-se de mago.</p>
## O que é

Em *You are a wizard Steve* a magia é criada, não encontrada. Você junta um **Elemento** (fogo, gelo, necromancia...) com uma **Manifestação** (projétil, raio, área...) num **Altar Arcano** e o feitiço fica escrito no seu **Grimório**. Depois é só preparar o feitiço e conjurar com a **varinha** que você mesmo montou.

- **60 feitiços**: 10 elementos × 6 manifestações, cada um com efeito e visual próprios
- **Modificadores**: grave runas nos feitiços para deixá-los mais fortes, duradouros, divididos, quicando ou rápidos
- **Varinhas montáveis**: 11 madeiras, 9 gemas e um núcleo de essência de mob, que mudam o poder da varinha
- **Roupas de mago**: túnica, calça e botas de cada elemento, que reduzem o custo de mana
- **Itens de cabeça**: um por elemento, cada um com poderes especiais
- **Sem dependências**: só precisa do Fabric Loader e da Fabric API

## Como instalar

1. Instale o [Fabric Loader](https://fabricmc.net/use/) para o Minecraft **1.21.1**
2. Coloque a [Fabric API](https://modrinth.com/mod/fabric-api) e o `.jar` deste mod na pasta `mods`
3. Abra o jogo com o perfil do Fabric

## Primeiros passos

1. Faça uma **Bancada do Artífice** e entalhe um tronco para ganhar **bastões**
2. Monte sua primeira **varinha** (gema + ponta + cabo)
3. Faça um **Grimório** e um **Altar Arcano**
4. No altar, coloque o grimório, os reagentes do elemento e da manifestação e **3 lápis-lazúli** (a tinta), e clique em **Escrever**
5. Aperte **R** para abrir o grimório, escolha o feitiço e clique em **Preparar**
6. Clique com o botão direito segurando a varinha para conjurar (gasta mana, que volta sozinha com o tempo)

### Teclas

| Tecla | O que faz |
|---|---|
| **R** | Abre o grimório |
| **G** | Usa o poder do item de cabeça (Shift + G em alguns) |
| **Botão direito** com a varinha | Conjura o feitiço preparado (segure nos feitiços de Raio) |

## Receitas

### Blocos e itens básicos

**Bancada do Artífice**: monta, troca e desmonta varinhas e entalha bastões (cada tronco rende 2 bastões).

| | | |
|:-:|:-:|:-:|
| Pederneira | Pedra lisa | Pederneira |
| Tábuas (qualquer) | Mesa de trabalho | Tábuas (qualquer) |
| Tábuas (qualquer) | Tábuas (qualquer) | Tábuas (qualquer) |

**Altar Arcano**: escreve feitiços novos no grimório.

| | | |
|:-:|:-:|:-:|
| Fragmento de ametista | Livro | Fragmento de ametista |
| Obsidiana | Barra de ouro | Obsidiana |
| Tijolos de ardósia | Tijolos de ardósia | Tijolos de ardósia |

**Mesa de Runas**: grava modificadores nos feitiços que já estão no grimório.

| | | |
|:-:|:-:|:-:|
| Fragmento de ametista | Barra de cobre | Fragmento de ametista |
| Barra de cobre | Livro | Barra de cobre |
| Tijolos de ardósia | Tijolos de ardósia | Tijolos de ardósia |

<img src="docs/img/grimorio.png" width="32" alt=""> **Grimório** (sem forma): livro + couro + barra de ouro + fragmento de ametista.

### Varinha

<img src="docs/img/varinha.png" width="32" alt=""> A varinha é montada na diagonal, na mesa de trabalho ou na Bancada do Artífice:

| | | |
|:-:|:-:|:-:|
| · | · | Gema |
| · | Bastão (ponta) | · |
| Bastão (cabo) | · | · |

Na Bancada do Artífice dá para colocar também uma **essência** como núcleo, que dá um efeito especial ao feitiço. As essências caem de mobs ao morrer.

<img src="docs/img/bastao.png" width="32" alt=""> **Bastões** vêm de troncos. Cada madeira puxa para um elemento:

| Madeira | Elemento | Madeira | Elemento |
|---|---|---|---|
| Carvalho | Terra | Mangue | Água |
| Bétula | Ar | Cerejeira | Luz |
| Abeto | Gelo | Bambu | Trovão |
| Selva | Natureza | Carmesim | Fogo |
| Acácia | Fogo | Distorcida | Vazio |
| Carvalho Escuro | Necromancia | | |

**Gemas**, da mais fraca à mais forte: Pederneira, Quartzo, Ametista (regenera mana), Lápis-lazúli (−10% de mana), Esmeralda (−20% de mana), Diamante, Coração do Mar (afinidade com Água), Fragmento de Eco (afinidade com Necromancia) e Estrela do Nether (mais dano, menos mana e recarga).

### Roupas de mago

Cada peça é feita com **lã** (qualquer cor) e o **reagente do elemento** no meio (veja a tabela do altar abaixo). Cada peça reduz **10%** da mana dos feitiços do seu elemento, e o item de cabeça do mesmo elemento soma mais 10% (até **40%** com o conjunto completo).

<p><img src="docs/img/tunica_de_mago_fogo.png" width="48" alt=""> <img src="docs/img/calca_de_mago_fogo.png" width="48" alt=""> <img src="docs/img/botas_de_mago_fogo.png" width="48" alt=""> <img src="docs/img/tunica_de_mago_agua.png" width="48" alt=""> <img src="docs/img/calca_de_mago_agua.png" width="48" alt=""> <img src="docs/img/botas_de_mago_agua.png" width="48" alt=""> <img src="docs/img/tunica_de_mago_necromancia.png" width="48" alt=""> <img src="docs/img/calca_de_mago_necromancia.png" width="48" alt=""> <img src="docs/img/botas_de_mago_necromancia.png" width="48" alt=""></p>

| Túnica | Calça | Botas |
|:-:|:-:|:-:|
| `L · L`<br>`L R L`<br>`L L L` | `L L L`<br>`L R L`<br>`L · L` | `L R L`<br>`L · L` |

*L = lã, R = reagente do elemento*

### Itens de cabeça

Todos usam a mesma forma de capacete: material nas bordas e o reagente no meio.

| | | |
|:-:|:-:|:-:|
| M | R | M |
| M | · | M |

| | Item | Elemento | M (bordas) | R (meio) | Poderes |
|:-:|---|---|---|---|---|
| <img src="docs/img/chapeu_do_necromante.png" width="32" alt=""> | **Chapéu do Necromante** | Necromancia | Lã preta | Osso | G olhando um alvo: os servos atacam · G sem alvo: ficar / seguir; Shift + G: chamar · Servos mais fortes, resistentes e rápidos |
| <img src="docs/img/coroa_ignea.png" width="32" alt=""> | **Coroa Ígnea** | Fogo | Barra de ouro | Vara de blaze | Imune a fogo e lava · Feitiços de fogo duram 50% mais |
| <img src="docs/img/elmo_das_mares.png" width="32" alt=""> | **Elmo das Marés** | Água | Fragmento de prismarinho | Cristal de prismarinho | Na água: respira, enxerga e minera rápido · Nada mais rápido |
| <img src="docs/img/capuz_dos_ventos.png" width="32" alt=""> | **Capuz dos Ventos** | Ar | Lã branca | Vara de breeze | Sem dano de queda · Pula mais alto |
| <img src="docs/img/elmo_de_pedra.png" width="32" alt=""> | **Elmo de Pedra** | Terra | Pedregulho | Barra de ferro | Quase não é empurrado · Quebra blocos mais rápido |
| <img src="docs/img/coroa_da_tempestade.png" width="32" alt=""> | **Coroa da Tempestade** | Trovão | Barra de ouro | Barra de cobre | Imune a raios · Raio que te atinge recarrega 30 de mana |
| <img src="docs/img/tiara_de_gelo.png" width="32" alt=""> | **Tiara de Gelo** | Gelo | Gelo | Bola de neve | Congela a água parada ao andar · Não sente frio nem congela |
| <img src="docs/img/coroa_de_folhas.png" width="32" alt=""> | **Coroa de Folhas** | Natureza | Folhas de carvalho | Sementes de trigo | Regenera no sol · Plantas por perto crescem sozinhas |
| <img src="docs/img/aureola.png" width="32" alt=""> | **Auréola** | Luz | Pó de pedra luminosa | Barra de ouro | Visão noturna · Mortos-vivos por perto pegam fogo |
| <img src="docs/img/capuz_do_vazio.png" width="32" alt=""> | **Capuz do Vazio** | Vazio | Lã preta | Pérola do ender | Endermen não se irritam com você · G: teleporte curto para onde olha |

### Feitiços no Altar Arcano

Um feitiço = **reagente do elemento** + **reagente da manifestação** + **3 lápis-lazúli**. Os reagentes são sempre materiais "crus" (drops de mob, minérios e barras), como num ritual.

| Elemento | Reagente | | Manifestação | Reagente |
|---|---|---|---|---|
| Fogo | 2 varas de blaze | | Projétil | 6 pederneiras |
| Água | 4 cristais de prismarinho | | Raio | 4 barras de cobre |
| Ar | 2 varas de breeze | | Área | 6 pólvoras |
| Terra | 4 barras de ferro | | Marca | 3 olhos de aranha |
| Trovão | 4 barras de ouro | | Invocação | 4 ovos |
| Gelo | 12 bolas de neve | | Pessoal | 4 couros |
| Natureza | 12 sementes de trigo | |  |  |
| Luz | 6 pós de pedra luminosa | |  |  |
| Necromancia | 8 ossos | |  |  |
| Vazio | 4 pérolas do ender | |  |  |

### Modificadores na Mesa de Runas

Coloque o grimório, escolha o feitiço na lista, ponha o reagente e **3 lápis-lazúli** e clique em **Gravar**. Depois, na página do feitiço no grimório, você liga e desliga cada modificador gravado.

| Modificador | Reagente | Efeito |
|---|---|---|
| Amplificar | 4 pós de redstone | +50% de dano |
| Prolongar | 4 fragmentos de ametista | Efeitos e invocações duram o dobro |
| Dividir | 2 quartzos | Três projéteis, áreas ou alvos, ou duas invocações |
| Ricochetear | 4 bolas de slime | O projétil quica em até 2 alvos; o raio salta para mais 1 |
| Acelerar | 1 membrana de phantom | Recarga pela metade e projéteis mais rápidos |

## Os 60 feitiços

| | Projétil | Raio | Área | Marca | Invocação | Pessoal |
|---|---|---|---|---|---|---|
| **Fogo** | Bola de Fogo | Lança-Chamas | Explosão Ígnea | Brasa Marcada | Torre de Fogo | Manto de Chamas |
| **Água** | Jato d'Água | Corrente | Onda | Encharcar | Gêiser | Fôlego do Mar |
| **Ar** | Lâmina de Vento | Vendaval | Rajada | Leveza | Tornado | Impulso |
| **Terra** | Rocha | Areia | Tremor | Petrificar | Muralha | Pele de Pedra |
| **Trovão** | Faísca | Corrente Elétrica | Tempestade | Para-raios | Tempestade Viva | Velocidade do Raio |
| **Gelo** | Estilhaço | Sopro Gélido | Nevasca | Congelar | Bonecos de Neve | Armadura de Gelo |
| **Natureza** | Espinho | Fotossíntese | Raízes | Esporos | Vinhas | Regeneração |
| **Luz** | Lança de Luz | Raio Solar | Clarão | Revelar | Pilar de Luz | Purificar |
| **Necromancia** | Seta de Ossos | Dreno de Vida | Névoa Pútrida | Maldição | Servos | Pacto de Sangue |
| **Vazio** | Esfera do Vazio | Desintegrar | Singularidade | Exílio | Buraco Negro | Passo do Vazio |

A descrição de cada feitiço aparece no grimório, ao passar o mouse.

## Para desenvolvedores

Requer **JDK 21** ou mais novo.

```
./gradlew build      # gera o .jar em build/libs
./gradlew runClient  # abre o jogo de teste
```

O documento de design está em [DESIGN.md](DESIGN.md).
