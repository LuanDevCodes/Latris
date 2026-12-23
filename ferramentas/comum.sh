# Funções usadas pelos scripts do projeto

# Usa o ADB portátil, se existir ao lado do projeto, senão, o instalado no sistema
ADB="$RAIZ/ferramentas/adb"
[ -x "$ADB" ] || ADB=adb

erro() { echo "ERRO: $*" >&2; exit 1; }

# Roda um comando no shell do celular
sh_adb() { "$ADB" shell "$@" </dev/null 2>&1; }

# Para se não houver exatamente um celular autorizado do modelo do 'config.sh'
conferir_celular() {
  estado=$("$ADB" get-state </dev/null 2>&1) || erro "celular não disponível (ou mais de um conectado): $estado"
  [ "$estado" = device ] || erro "estado inesperado do celular: $estado"
  modelo=$(sh_adb getprop ro.product.model | tr -d '\r')
  case "$modelo" in
    *"$MODELO_PADRAO"*) ;;
    *) erro "modelo inesperado: '$modelo' (esperado: $MODELO_NOME). Nada foi alterado." ;;
  esac
}