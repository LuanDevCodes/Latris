#!/bin/sh
# Assina o APK. Na primeira vez, cria a chave e pede para você escolher uma senha
set -eu
AQUI=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1
MODELO_DIR=$(dirname -- "$AQUI"); RAIZ=$(dirname -- "$MODELO_DIR")
. "$MODELO_DIR/ferramentas/comum.sh"
. "$MODELO_DIR/config.sh"

[ -f "$SAIDA/sem-assinatura.apk" ] || erro "APK não encontrado. Rode antes o compilar.sh"

# Cria a chave só se ela ainda não existir
if [ ! -f "$CHAVE" ]; then
  echo "Criando a chave. Escolha uma senha (6 caracteres ou mais) e guarde-a."
  mkdir -p "$(dirname -- "$CHAVE")"
  chmod 700 "$(dirname -- "$CHAVE")"
  keytool -genkeypair -keystore "$CHAVE" -storetype PKCS12 -alias lanterna \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Lanterna"
fi

echo "Digite a senha da chave para assinar."
"$BUILD_TOOLS/apksigner" sign --ks "$CHAVE" --out "$SAIDA/assinado.apk" "$SAIDA/sem-assinatura.apk"
"$BUILD_TOOLS/apksigner" verify "$SAIDA/assinado.apk"

echo "Assinado. Agora rode o instalar.sh"