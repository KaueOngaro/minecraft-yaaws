# You are a wizard Steve — Documento de Design

**Nome do mod:** *You are a wizard Steve* (nome interno no código: `magia`)

**Plataforma:** Minecraft Java 1.21.1 · Fabric
**Premissa:** a magia é criada num **altar** combinando um **Elemento** com uma **Manifestação**.
O feitiço é escrito no **grimório**, que o mago carrega consigo, e conjurado com a **varinha**.

Princípio: *fácil de começar, difícil de dominar*.

---

## Fluxo do jogador

1. Fabrica um **Grimório** (livro + couro + barra de ouro + fragmento de ametista) e o **Altar Arcano**
2. No altar coloca o grimório, os **reagentes** do elemento + da manifestação e **3 lápis-lazúli** (tinta)
3. Clica em **Escrever**: os materiais são gastos, rola o ritual (partículas e som) e o feitiço vai para o grimório
4. Carrega o grimório no inventário: ele aparece **pendurado na cintura** (sem depender de outros mods)
5. **R** (ou clique direito com o grimório) abre o **grimório**: livro de duas páginas com **marcadores por elemento** na lateral, lista com ícones à esquerda e detalhes à direita, botão **Preparar**; a **varinha** conjura o feitiço ativo (gasta mana)

Ícones de feitiço são montados na hora: fundo na cor do elemento + símbolo da manifestação (16 arquivos cobrem as 60 combinações).

### Regras do altar

- Altar de **bloco único**; grimório **sem limite** de feitiços (organizado pelos marcadores de elemento)
- **Reagentes são sempre materiais primários**: drops de mob, minérios, barras derretidas, blocos coletados.
  Nada fabricado, para parecer um ritual com reagentes e não um "ralo de itens"
- O altar mostra uma prévia do feitiço, o custo e o que falta; sem nada colocado, mostra a tabela de reagentes

Círculo ritual: grimório no centro, **Elemento** à esquerda, **Manifestação** à direita,
**Modificador** em cima (trancado, para depois) e tinteiro ao lado. Um tipo de reagente por espaço.

| Elemento | Reagente | Manifestação | Reagente |
|---|---|---|---|
| Fogo | 2 varas de blaze | Projétil | 6 pederneiras |
| Água | 4 cristais de prismarinho | Raio | 4 barras de cobre |
| Ar | 2 varas de breeze | Área | 6 pólvoras |
| Necromancia | 8 ossos | Marca | 3 olhos de aranha |
| Terra | 4 barras de ferro | Invocação | 4 ovos |
| Trovão | 4 barras de ouro | Pessoal | 4 couros |
| Gelo | 12 bolas de neve | | |
| Natureza | 12 sementes de trigo | | |
| Luz | 6 pós de pedra luminosa | | |
| Vazio | 4 pérolas do ender | | |

Todos os 60 feitiços da matriz estão implementados (nomes em `lang/pt_br.json`).

Tinta: 3 lápis-lazúli por feitiço. Só materiais, sem custo de XP.

---

## Elementos

| Nível | Elementos | Ideia |
|---|---|---|
| Primordiais | Fogo · Água · Ar · Terra | Disponíveis desde o começo |
| Avançados | Trovão · Gelo · Natureza | Achados explorando o mundo |
| Opostos | Luz · Necromancia | Caminhos que se anulam |
| Proibido | Vazio | Fim de jogo, ligado ao End |

## Manifestações

- **Projétil**: dispara algo
- **Raio**: fluxo contínuo enquanto segura
- **Área**: efeito ao redor ou numa região
- **Marca**: gruda no alvo e age com o tempo
- **Invocação**: cria algo no mundo (criatura, torre)
- **Pessoal**: em você mesmo (buff, mobilidade)

---

## Matriz cruzada (premissa do mod)

| | Projétil | Raio | Área | Marca | Invocação | Pessoal |
|---|---|---|---|---|---|---|
| **Fogo** | Bola de fogo explosiva | Lança-chamas | Anel de chamas | Queimadura que se espalha | Torre que cospe fogo | Imune a fogo, deixa rastro de chamas |
| **Água** | Bolha que deixa lento | Jato que empurra e apaga fogo | Onda que derruba | Afogamento em terra firme | Espírito d'água que cura aliados | Respirar e nadar rápido |
| **Ar** | Rajada que arremessa | Corrente que puxa até você | Tornado | Levitação descontrolada | Redemoinho que suga itens | Dash / pulo duplo |
| **Terra** | Pedra que atordoa | Estacas brotando do chão em linha | Terremoto | Pés presos na pedra | Golem de pedra | Pele de pedra: resistente, mas lento |
| **Trovão** | Faísca que salta entre alvos | Relâmpago em cadeia | Tempestade de raios | Para-raios: atrai relâmpagos | Nuvem de tempestade | Velocidade extrema |
| **Gelo** | Estilhaço perfurante | Raio congelante que cria gelo | Nevasca | Congelamento progressivo (vira bloco de gelo) | Sentinela de gelo | Armadura que congela quem te bate |
| **Natureza** | Semente que explode em espinhos | Vinha que prende e puxa | Campo de flores: cura aliados, envenena inimigos | Parasita: drena vida, nasce planta se o alvo morrer | Lobo de vinhas | Regeneração, faz plantações crescerem onde passa |
| **Luz** | Lança sagrada (forte contra mortos-vivos) | Raio solar | Clarão que cega | Revelação: alvo brilha através de paredes e leva mais dano | Orbe guardião | Cura + escudo |
| **Necromancia** | Crânio que drena vida | Sifão de alma | Levante (ressuscita mortos próximos) | Condenado: vira servo ao morrer | Servo esqueleto/zumbi | Forma espectral: mortos-vivos te ignoram |
| **Vazio** | Orbe que teleporta o alvo | Raio que desintegra blocos | Buraco negro que puxa tudo | Exílio: alvo some e volta depois | Eco: cópia sua que distrai | Blink (teleporte curto) |

---

## Varinhas

Cada varinha tem **3 peças**: **Gema** (poder), **Ponta** (bônus secundário, metade da força) e **Cabo** (bônus principal).
Mesma madeira no cabo e na ponta = **varinha pura** (bônus extra de pureza). Madeiras diferentes = **híbrida**.
A aparência é feita em camadas coloridas: cabo, ponta e gema pintam na cor do material.
A varinha mostra a ficha completa (gema, bônus, afinidades) ao passar o mouse.

**Bastões**: cada madeira vira um "Bastão de <madeira>" (guarda o tipo de madeira).

### Madeiras

| Madeira | Bônus geral | Afinidade |
|---|---|---|
| Carvalho | Equilibrado (+5% dano, −5% custo, −5% recarga) | Terra |
| Bétula | −20% recarga | Ar |
| Abeto | +20 mana máxima | Gelo |
| Selva | +30% velocidade dos projéteis | Natureza |
| Acácia | +20% dano | Fogo |
| Carvalho Escuro | +35% dano, +20% custo | Necromancia |
| Mangue | +60% regeneração de mana na chuva/água | Água |
| Cerejeira | +30% regeneração de mana | Luz |
| Bambu | −20% custo de mana | Trovão |
| Carmesim | +50% duração dos efeitos | Fogo |
| Distorcida | 15% de chance de não gastar mana | Vazio |

Afinidade: cabo dá 2 pontos, ponta 1 (pura: 2+2). Cada ponto = +10% de força nos feitiços daquele elemento.

### Gemas

| Nível | Gema | Poder | Extra |
|---|---|---|---|
| 1 | Pederneira | ×1,0 | — |
| 2 | Quartzo | ×1,2 | — |
| 3 | Ametista | ×1,4 | +20% regeneração de mana |
| 4 | Lápis-lazúli | ×1,5 | −10% custo |
| 5 | Esmeralda | ×1,7 | −20% custo |
| 6 | Diamante | ×2,0 | — |
| 7 | Coração do Mar | ×2,3 | +3 afinidade Água |
| 7 | Fragmento de Eco | ×2,3 | +3 afinidade Necromancia |
| 8 | Estrela do Nether | ×2,6 | +10% em tudo, brilho encantado |

## Bancada do Artífice (nome provisório)

Funções: **montar** varinhas (com prévia dos atributos), **entalhar** bastões a partir de troncos,
**trocar peças** de uma varinha pronta (ex.: subir a gema) e **desmontar** (devolve parte das peças).
4º espaço: **Núcleo** (essência de mob). Nomear a varinha fica na bigorna normal.

## Núcleos: Essência de mob

Um **vidrinho de essência**, igual para todos os mobs, só muda a cor. Encaixa como núcleo na bancada
e muda o **comportamento** dos feitiços. Só cai quando o jogador mata o mob (Pilhagem aumenta a chance).

| Tipo de mob | Chance |
|---|---|
| Comum (Zumbi, Esqueleto, Aranha, Creeper, Slime, Lula) | ~4% |
| Incomum (Blaze, Enderman, Cubo de Magma, Bruxa, Guardião) | ~15% |
| Raro (Phantom, Ghast, Breeze, Shulker, Evocador, Wither Esqueleto) | 100% |
| Chefe (Ender Dragon, Wither, Warden) | 100%, várias |

Efeitos por mob (ideias): Esqueleto +1 servo; Aranha marcas duram o dobro; Creeper áreas 30% maiores;
Slime projéteis quicam; Galinha sem dano de queda; Lula projéteis cegam; Blaze fogo deixa chão em chamas;
Cubo de Magma quica e incendeia; Enderman chance de teleportar até o impacto; Lula Brilhante alvos brilham;
Guardião raios com dobro de alcance; Coelho chance de crítico; Tatu menos dano ao conjurar;
Phantom projéteis atravessam blocos; Ghast invocações regeneram; Breeze ar empurra o dobro + dash;
Shulker acertos fazem levitar; Afogado água com força total fora d'água; Wither Esqueleto aplica Wither;
Evocador invocações duram o dobro + vexes; Ender Dragon áreas deixam nuvem persistente.

---

## Ideias em aberto (ainda não decididas)

- **Fusão de elementos no altar**: Água+Ar=Gelo, Fogo+Ar=Trovão, Fogo+Terra=Magma, Água+Terra=Natureza, Luz+Necromancia=Vazio (instável)
- **Combos entre elementos** no mundo: molhado + Trovão = dano extra; molhado + Ar = congelado; Fogo + Água = vapor que cega
- **Necromancia como caminho especial**: almas como recurso (filactério), servos com limite, pagar feitiço com vida, medidor de Corrupção
- **Modificadores** (terceira peça opcional): amplificar, dividir, prolongar, ricochetear
- **Altar com evolução**: começa simples e é melhorado para combinações complexas
- **Feitiços instáveis**: combinar opostos pode explodir ou gerar algo raro
- **Afinidade**: usar um elemento o deixa mais forte
- **Níveis de feitiço**: reescrever o mesmo feitiço no altar sobe de nível (I → II → III)
- **Níveis de núcleo**: Essência → Essência Concentrada (8 iguais) → Cabeça do mob (troféu de fim de jogo, bloco 3D)

---

## Roteiro de desenvolvimento

1. ✅ **Base**: projeto Fabric + varinha que solta bola de fogo (Fogo × Projétil)
2. ✅ **Mana**: barra de mana na tela + regeneração
3. ✅ **Varinhas**: bastões de madeira, gemas, atributos e aparência em camadas
4. ✅ **Bancada do Artífice**: montar, entalhar, trocar peças, desmontar + espaço de núcleo
5. ✅ **Essências**: vidrinhos coloridos que caem dos mobs
6. ✅ **Altar e Grimório**: altar de bloco único, feitiços escritos no grimório com reagentes, tela de livro do grimório (R), livro na cintura
7. ✅ **Primeira leva**: Fogo, Água, Ar e Necromancia × Projétil, Raio, Área e Marca

### Primeira leva (16 feitiços)

| | Projétil | Raio (segurar) | Área (na mira; Shift: em volta) | Marca (na mira; Shift: em si) |
|---|---|---|---|---|
| **Fogo** | Bola de Fogo: explode e incendeia | Lança-Chamas: dano e fogo | Explosão Ígnea: dano, fogo, empurra | Brasa: 1 dano/s, água não apaga |
| **Água** | Jato d'Água: empurra forte, apaga fogo | Corrente: puxa até você | Onda: empurra muito, lentidão | Encharcar: lentidão II + cansaço |
| **Ar** | Lâmina de Vento: muito rápida | Vendaval: empurra sem parar | Rajada: lança para cima | Leveza: levitação |
| **Necromancia** | Seta de Ossos: atravessa 3, fraqueza | Dreno de Vida: cura você | Névoa Pútrida: veneno | Maldição: +50% de dano recebido |

Custos: Projétil 15 · Raio 12/s · Área 35 · Marca 20 de mana. **Controle** (toda a Água e o Ar menos a Lâmina) não dá dano e custa 30% menos. **Shift + clique** lança a Marca em você mesmo (ex.: Leveza para flutuar, Encharcar para apagar o fogo). O núcleo (essência) só age nos projéteis.
8. **Expansão**: resto da matriz, Invocação e Pessoal
9. **Progressão**: estruturas, afinidade, níveis de feitiço
10. **Polimento**: partículas, sons, balanceamento

## Modificadores (espaço de cima do altar, opcional)

Os modificadores escritos ficam no próprio feitiço (cada um no máximo uma vez) e aparecem como ícones na página dele no grimório; clicando, o jogador liga ou desliga cada um. Só os ligados valem ao conjurar e entram no custo. Modificadores são gravados na **Mesa de Runas** (bloco separado do altar): coloca-se o grimório, escolhe-se o feitiço na lista e paga-se o reagente do modificador mais a tinta. O Altar Arcano só escreve feitiços novos. Os custos de mana se multiplicam.

| Modificador | Reagente | Efeito | Mana | Serve em |
|---|---|---|---|---|
| Amplificar | 4 pós de redstone | +50% de dano | ×1,5 | todas |
| Prolongar | 4 fragmentos de ametista | efeitos e invocações duram o dobro | ×1,3 | menos Raio |
| Dividir | 2 quartzos do Nether | 3 projéteis / 3 áreas / 3 alvos / 2 invocações | ×1,8 | Projétil, Área, Marca, Invocação |
| Ricochetear | 4 bolas de slime | projétil pula para mais 2 alvos; raio salta para mais 1 | ×1,3 | Projétil, Raio |
| Acelerar | 1 membrana de phantom | recarga pela metade, projéteis 50% mais rápidos | ×1,2 | todas |
