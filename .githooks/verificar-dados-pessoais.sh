#!/bin/sh
# Procura dados pessoais e segredos.
#   Uso: verificar-dados-pessoais.sh            -> confere o que está preparado para commit
#        verificar-dados-pessoais.sh --tudo     -> confere todos os arquivos do repositório
# Sai com erro (1) se encontrar algo.

problemas=0
avisar() { echo "  ✗ $1"; problemas=1; }

# ---------- Padrões proibidos no conteúdo ----------
# E-mail (exceto os endereços protegidos do GitHub e de exemplo)
PADRAO_EMAIL='[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}'
PERMITIDO_EMAIL='noreply|users\.noreply\.github\.com|@example\.(com|org)'
# Caminhos com o nome de usuário do computador
PADRAO_CAMINHO='[A-Za-z]:[\\/]+Users[\\/]+[^\\/ "'"'"']+|/c/Users/[^/ ]+|/home/[A-Za-z0-9._-]+|/Users/[A-Za-z0-9._-]+/'
# Tokens e chaves
PADRAO_SEGREDO='ghp_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{20,}|gho_[A-Za-z0-9]{30,}|sk-ant-[A-Za-z0-9_-]{20,}|sk-[A-Za-z0-9]{32,}|AKIA[0-9A-Z]{16}|xox[abprs]-[A-Za-z0-9-]{10,}|-----BEGIN [A-Z ]*PRIVATE KEY-----'
# Senhas escritas no código
PADRAO_SENHA='(senha|password|passwd|pwd|token|secret)[[:space:]]*[:=][[:space:]]*["'"'"'][^"'"'"']{4,}'
# CPF
PADRAO_CPF='[0-9]{3}\.[0-9]{3}\.[0-9]{3}-[0-9]{2}'

# ---------- Arquivos que nunca devem entrar ----------
ARQUIVOS_PROIBIDOS='(^|/)(run|logs|crash-reports)/|\.log$|(^|/)\.env(\.|$)|\.(pem|key|p12|pfx|jks|keystore)$|(^|/)(usercache|usernamecache)\.json$|(^|/)options\.txt$|(^|/)servers\.dat$|(^|/)(secrets|credentials)\.'

if [ "$1" = "--tudo" ]; then
	arquivos=$(git ls-files)
	conteudo() { cat -- "$1" 2>/dev/null; }
else
	arquivos=$(git diff --cached --name-only --diff-filter=ACMR)
	# Só as linhas adicionadas
	conteudo() { git diff --cached -U0 -- "$1" | grep '^+' | grep -v '^+++'; }
fi

for arquivo in $arquivos; do
	case "$arquivo" in
		.githooks/*) continue ;;  # os próprios padrões ficam aqui
	esac

	if echo "$arquivo" | grep -Eq "$ARQUIVOS_PROIBIDOS"; then
		avisar "$arquivo: este tipo de arquivo não deve ir para o git"
		continue
	fi

	# Arquivos binários (imagens, .jar) não são lidos como texto
	if git diff --cached --numstat -- "$arquivo" 2>/dev/null | grep -q '^-'; then continue; fi
	case "$arquivo" in *.png|*.jar|*.ogg|*.nbt) continue ;; esac

	texto=$(conteudo "$arquivo")
	[ -z "$texto" ] && continue

	achou=$(echo "$texto" | grep -Eo "$PADRAO_EMAIL" | grep -Ev "$PERMITIDO_EMAIL" | head -1)
	[ -n "$achou" ] && avisar "$arquivo: parece ter um e-mail"
	echo "$texto" | grep -Eq "$PADRAO_CAMINHO" && avisar "$arquivo: tem um caminho com nome de usuário do computador"
	echo "$texto" | grep -Eq "$PADRAO_SEGREDO" && avisar "$arquivo: parece ter um token ou chave secreta"
	echo "$texto" | grep -Eiq "$PADRAO_SENHA" && avisar "$arquivo: parece ter uma senha ou token escrito no código"
	echo "$texto" | grep -Eq "$PADRAO_CPF" && avisar "$arquivo: parece ter um CPF"
done

# Arquivos grandes demais (mais de 5 MB)
for arquivo in $arquivos; do
	[ -f "$arquivo" ] || continue
	tamanho=$(wc -c < "$arquivo")
	[ "$tamanho" -gt 5242880 ] && avisar "$arquivo: tem mais de 5 MB"
done

exit $problemas
