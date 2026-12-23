#!/bin/sh
# Instala o app no M62 e liga o serviço
set -eu
AQUI=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1
MODELO_DIR=$(dirname -- "$AQUI"); RAIZ=$(dirname -- "$MODELO_DIR")
. "$MODELO_DIR/ferramentas/comum.sh"
. "$MODELO_DIR/config.sh"

[ -f "$SAIDA/assinado.apk" ] || erro "APK assinado não encontrado. Rode antes o assinar.sh"
conferir_celular

# -r atualiza se já existir, -g libera a permissão de notificação.
"$ADB" install -r -g "$SAIDA/assinado.apk" || erro "a instalação falhou."

# Deixa a bateria deste app "sem restrição", para o Android não encerrá-lo
sh_adb cmd deviceidle whitelist "+$PACOTE"

sh_adb am start-foreground-service -n "$PACOTE/.$SERVICO"

echo "Para remover depois: $ADB uninstall $PACOTE"