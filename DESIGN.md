# You are a wizard Steve — Documento de Design

**Nome do mod:** *You are a wizard Steve* (nome interno no código: `magia`)

**Plataforma:** Minecraft Java 1.21.1 · Fabric
**Premissa:** a magia é criada num **altar** combinando um **Elemento** com uma **Manifestação**.
O resultado é um item de feitiço que vai na **varinha**.

Princípio: *fácil de começar, difícil de dominar*.

---

## Fluxo do jogador

1. Constrói o altar (bloco central + pedestais)
2. Coloca um **cristal de elemento** e uma **runa de manifestação**
3. Ativa e rola uma animação com partículas e som
4. Recebe um **pergaminho/gema de feitiço**
5. Encaixa o feitiço na **varinha** e conjura (gasta mana)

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
- **Níveis de núcleo**: Essência → Essência Concentrada (8 iguais) → Cabeça do mob (troféu de fim de jogo, bloco 3D)

---

## Roteiro de desenvolvimento

1. ✅ **Base**: projeto Fabric + varinha que solta bola de fogo (Fogo × Projétil)
2. ✅ **Mana**: barra de mana na tela + regeneração
3. ✅ **Varinhas**: bastões de madeira, gemas, atributos e aparência em camadas
4. ✅ **Bancada do Artífice**: montar, entalhar, trocar peças, desmontar + espaço de núcleo
5. ✅ **Essências**: vidrinhos coloridos que caem dos mobs
6. **Altar**: blocos, pedestais, receita Elemento + Manifestação → item de feitiço
7. **Primeira leva**: 3–4 elementos × 4 manifestações (sugestão: Fogo, Água, Ar, Necromancia)
8. **Expansão**: resto da matriz, Invocação e Pessoal
9. **Progressão**: onde achar cristais/runas, estruturas, afinidade
10. **Polimento**: partículas, sons, balanceamento
