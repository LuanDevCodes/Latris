#!/bin/sh
# Transforma o código Java em um APK ainda sem assinatura. Não mexe no celular
set -eu
AQUI=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1
MODELO_DIR=$(dirname -- "$AQUI"); RAIZ=$(dirname -- "$MODELO_DIR")
. "$MODELO_DIR/ferramentas/comum.sh"
. "$MODELO_DIR/config.sh"

rm -rf "${SAIDA:?}/classes" "${SAIDA:?}/gerado"   # sobras da compilação anterior
mkdir -p "$SAIDA/classes" "$SAIDA/gerado"
PASTA=$(echo "$PACOTE" | tr . /)   # io.github... -> io/github/...

# O aapt2 também cria o R.java, a lista de recursos que o código usa (R.drawable.lanterna)
echo "1/4 manifesto + ícones -> APK ainda sem código"
"$BUILD_TOOLS/aapt2" compile --dir "$APP_DIR/res" -o "$SAIDA/recursos.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --java "$SAIDA/gerado" \
  --manifest "$APP_DIR/AndroidManifest.xml" -o "$SAIDA/base.apk" "$SAIDA/recursos.zip"

echo "2/4 Java -> bytecode"
javac --release 11 -Xlint:-options -encoding UTF-8 -classpath "$ANDROID_JAR" \
  -d "$SAIDA/classes" "$APP_DIR/src/$PASTA"/*.java "$SAIDA/gerado/$PASTA"/*.java

echo "3/4 bytecode -> DEX (o formato que o Android entende) -> APK"
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 33 --output "$SAIDA" \
  "$SAIDA/classes/$PASTA"/*.class
# Um APK é um arquivo zip, o jar (vem com o Java) coloca o DEX dentro dele
jar --update --no-manifest --file "$SAIDA/base.apk" -C "$SAIDA" classes.dex

echo "4/4 alinhar os dados do APK"
"$BUILD_TOOLS/zipalign" -f 4 "$SAIDA/base.apk" "$SAIDA/sem-assinatura.apk"

echo "Pronto. Agora rode o assinar.sh"