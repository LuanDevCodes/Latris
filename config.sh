# Configuração do Galaxy M62 (celular usado para os testes do app), carregado pelos scripts desta pasta

MODELO_NOME="Galaxy M62"
MODELO_PADRAO="M625F"          # trecho esperado em 'ro.product.model'

# Latris, o app da lanterna
PACOTE="io.github.luandevcodes.latris"
SERVICO="Vigia"
APP_DIR="$MODELO_DIR/app"
SAIDA="$APP_DIR/compilado"

# Ferramentas do SDK do Android
SDK="$MODELO_DIR/ferramentas/android-sdk"
ANDROID_JAR="$SDK/platforms/android-13/android.jar"
BUILD_TOOLS="$SDK/build-tools/android-16"

# Chave que assina o app
CHAVE="$RAIZ/ferramentas/chave-apps/lanterna.p12"