#!/bin/sh
# Mostra o estado do app e o que ele anotou. Só lê o celular
# "ver-registro.sh leituras" mostra os números do acelerômetro de cada gesto
set -eu
AQUI=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1
MODELO_DIR=$(dirname -- "$AQUI"); RAIZ=$(dirname -- "$MODELO_DIR")
. "$MODELO_DIR/ferramentas/comum.sh"
. "$MODELO_DIR/config.sh"

conferir_celular
sh_adb dumpsys activity service "$PACOTE/.$SERVICO" "$@"