# You are a wizard Steve

Mod de magia para **Minecraft Java 1.21.1** com **Fabric**.

Varinhas montadas com madeira, gema e núcleo de essência de mob, uma Bancada do Artífice
para criá-las e um sistema de mana. O plano completo (incluindo o altar e a matriz
Elemento × Manifestação) está em [DESIGN.md](DESIGN.md).

## Rodar o jogo com o mod

Requer Java 21 ou mais novo.

```
gradlew runClient
```

No Windows, dá para usar o `jogar.bat`.

## Proteção contra vazamento de dados pessoais

O repositório tem verificações automáticas em `.githooks/` que bloqueiam um commit se encontrarem:

- e-mails (exceto o endereço protegido `@users.noreply.github.com`)
- caminhos de pasta que revelam o nome de usuário do computador (Windows, Linux ou Mac)
- tokens e chaves (GitHub, AWS, chaves privadas etc.) e senhas escritas no código
- CPF
- arquivos da pasta de testes do Minecraft (`run/`, logs, `options.txt`, `usercache.json`...)
- arquivos com mais de 5 MB
- linha `Co-Authored-By` na mensagem, ou e-mail do autor que não seja o protegido do GitHub

Depois de clonar, ative as verificações uma vez:

```
git config core.hooksPath .githooks
```

Para conferir o repositório inteiro a qualquer momento:

```
sh .githooks/verificar-dados-pessoais.sh --tudo
```
