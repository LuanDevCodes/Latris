<h1 align="center">
  <img src="icone/latris.png" width="40" valign="middle" alt="Ícone do Latris">
  Latris - Ligar a lanterna de forma fácil
</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Versão-v1.4-brightgreen" alt="Versão: v1.4">
  <img src="https://img.shields.io/badge/Android-13-3DDC84?logo=android&logoColor=white" alt="Android 13">
  <img src="https://img.shields.io/badge/Java-sem%20Gradle-E76F00" alt="Java sem Gradle">
  <img src="https://img.shields.io/badge/Root-não%20precisa-blue" alt="Não precisa de root">
  <img src="https://img.shields.io/badge/Testado%20no-Galaxy%20M62-8A63D2" alt="Testado no Galaxy M62">
</p>

<p align="center">
  <img src="icone/haja_luz.png" width="240" alt="Um mago a cavalo erguendo um cajado que brilha no escuro">
  <br>
  <sub><i>Haja luz</i></sub>
</p>

## = Descrição do Projeto
Os celulares da Motorola acendem a lanterna quando você os chacoalha duas vezes. O Latris leva uma função parecida para o Samsung Galaxy M62, sem root.

Ele não tem tela, é um serviço que fica em segundo plano, percebe o gesto e acende ou apaga a lanterna, mesmo com a tela desligada. O projeto nasceu de uma vontade pessoal e serve também como estudo de Java e Android.

## § Funcionalidades
- **Gesto duplo**: chacoalhe o celular duas vezes de lado, com firmeza. Repita para apagar.
- **Funciona com a tela apagada**: o próprio movimento acorda o app.
- **Vibração curta**: avisa quando a lanterna muda.
- **Aviso diário**: a partir das 09:00, uma notificação diz se está tudo certo e há quanto tempo o app está ligado.
- **Volta sozinho**: religa depois de reiniciar o celular, após o primeiro desbloqueio.
- **Privacidade**: não pede acesso à internet, à câmera, aos arquivos nem à localização.

## ° Como Funciona
1. **Repouso**: o processador dorme, e o acelerômetro guarda as leituras na própria memória.
2. **Despertar**: os sensores "pegar o aparelho" e "inclinação" acordam o app quando há movimento.
3. **Leitura**: por 3 segundos, o app lê o que foi guardado, inclusive o que aconteceu antes de acordar.
4. **Decisão**: o detector olha só o eixo X (o lado curto da tela) e procura o vai e vem.

O gesto é aceito quando a força muda de lado **4 vezes**, com pelo menos **28 m/s²** em cada lado e no máximo **0,65 s** do primeiro ao último. Esses valores foram calibrados com gestos gravados no aparelho e ficam no topo do `Detector.java`.

## ▪ Estrutura do Projeto
| Caminho | Responsabilidade |
|---|---|
| `app/AndroidManifest.xml` | A ficha do app com nome, permissões e serviços |
| `app/src/.../Detector.java` | Decide se o movimento é o gesto. Não depende do Android |
| `app/src/.../Vigia.java` | O serviço: sensores, lanterna, notificações e registro |
| `app/src/.../Despertador.java` | Religa o serviço ao iniciar o celular e às 09:00 para a notificação |
| `app/res/` | Ícones do app e da notificação |
| `icone/` | O ícone original, usado neste README |
| `scripts/` | Compilar, assinar, instalar e ver o registro |
| `ferramentas/comum.sh` | Funções usadas pelos scripts |
| `config.sh` | Modelo do celular, nomes e caminhos |

## + Como Compilar e Instalar

Siga os passos na ordem. Do passo 3 em diante, rode tudo dentro da pasta do projeto.

### Onde funciona
| Sistema | Situação |
|---|---|
| **CachyOS** (base Arch), Java 21 | [✓] Testado |
| Arch, Ubuntu 22.04+, Linux Mint 21+, Debian 13, Fedora 44, openSUSE | Deve funcionar, mas não foi testado (uso a distro acima) |
| Alpine Linux e PCs com processador ARM | [✗] Não funciona, pois as ferramentas do Google não rodam neles |
| Windows e macOS | [✗] Os scripts foram feitos só para Linux |

### Instalar os programas
São o Java (JDK), o ADB, o `git`, o `curl` e o `unzip`. Rode apenas o comando da sua distro:

**Arch, CachyOS, Manjaro**
```bash
sudo pacman -S --needed jdk21-openjdk android-tools git curl unzip
```

**Ubuntu, Linux Mint, Debian**
```bash
sudo apt install openjdk-21-jdk adb git curl unzip
```

**Fedora**
```bash
sudo dnf install java-25-openjdk-devel android-tools git curl unzip
```

**openSUSE**
```bash
sudo zypper install java-21-openjdk-devel android-tools git curl unzip
```

### Baixar o projeto
```bash
git clone https://github.com/LuanDevCodes/Latris.git
cd Latris
```

### Baixar as ferramentas do Android
São duas partes do SDK oficial do Google, cerca de 130 MB no total. Ao baixar, você aceita a [licença do SDK](https://developer.android.com/studio/terms).

```bash
mkdir -p ferramentas/android-sdk/platforms ferramentas/android-sdk/build-tools
curl -fO https://dl.google.com/android/repository/platform-33-ext3_r03.zip
curl -fO https://dl.google.com/android/repository/build-tools_r36_linux.zip
unzip -q platform-33-ext3_r03.zip -d ferramentas/android-sdk/platforms
unzip -q build-tools_r36_linux.zip -d ferramentas/android-sdk/build-tools
```

### Compilar
```bash
scripts/compilar.sh
```
Se deu certo, termina com `Pronto. Agora rode o assinar.sh`.

### Assinar
```bash
scripts/assinar.sh
```
Na primeira vez, ele cria uma chave e pede para você inventar uma senha. Ela não aparece enquanto você digita. A chave fica fora do projeto, em `../ferramentas/chave-apps/`. Guarde pois as próximas atualizações do app precisam dela.

### Preparar o celular
1. Em **Configurações > Sobre o telefone > Informações do software**, toque 7 vezes em **Número de compilação**.
2. Volte e, em **Opções do desenvolvedor**, ligue a **Depuração USB**.
3. Conecte o cabo e aceite o aviso que aparece na tela.
4. Confira a conexão:

```bash
adb devices
```
O número do celular deve aparecer com `device` ao lado. Se aparecer `unauthorized`, falta aceitar o aviso na tela.

### Instalar
```bash
scripts/instalar.sh
```
A notificação "Latris ligado" aparece no celular. Desconecte o cabo, chacoalhe duas vezes e haja luz!

### Resumo dos scripts
| Script | O que faz |
|---|---|
| `compilar.sh` | Transforma o Java em um APK sem assinatura |
| `assinar.sh` | Assina o APK. Na primeira vez, cria a chave e pede uma senha |
| `instalar.sh` | Instala, liga o serviço e deixa a bateria do app "sem restrição" por padrão |
| `ver-registro.sh` | Mostra o estado do app e os últimos gestos |

### Desinstalar
```bash
adb uninstall io.github.luandevcodes.latris
```

## • Registro
O app anota os acontecimentos na sua pasta privada no celular. Para ver:

```bash
scripts/ver-registro.sh
```

| Palavra | Significado |
|---|---|
| `GESTO` | Acionou a lanterna |
| `QUASE` | O movimento foi parecido, mas não o bastante |
| `VELHO` | O app soube do gesto tarde demais e o ignorou |

`scripts/ver-registro.sh leituras` mostra os números do acelerômetro de cada caso, úteis para calibrar.

## ! Limitações
- **Um aparelho só**: foi testado apenas no Galaxy M62 (SM-M625F) com Android 13, e os scripts recusam outros modelos. Para tentar em outro, mude `MODELO_PADRAO` no `config.sh`. O celular precisa ter ao menos um dos dois sensores que o acordam. Testei apenas nesse modelo e não pretendo validar em outros por hora.
- **Círculos muito rápidos** (3 voltas por segundo ou mais) acionaram a lanterna nas simulações.
- **Gestos lentos** podem ser recusados.
- **Bateria**: o gasto no dia a dia ainda não foi medido de forma completa, analisarei com mais calma com o decorrer do tempo.
- **Câmera aberta**: a lanterna pode não acender enquanto outro app usa a câmera.

## ◉ Créditos
- **[Chop Torch](https://github.com/santanu19911013-svg/chop-torch)**: a ideia de detectar o gesto pela alternância no eixo X.
- Projeto criado com o auxílio de inteligência artificial (IA), sem omitir seu uso no código e nos testes.

Este projeto é independente e não tem vínculo com a Motorola nem com a Samsung. As marcas citadas pertencem aos seus donos.

---

**Developed by LuanDevCodes** <br>
*Ad Infinitum*