<h1 align="center">
  <img src="../assets/latris.png" width="40" valign="middle" alt="Ícone do Latris">
  Latris - Ligue a lanterna de forma fácil
</h1>

<p align="center">
  <a href="../LICENSE"><img src="https://img.shields.io/badge/Licença-GPLv3-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNMyAxaDEzdjlsLTcgN3Y2SDN6TTYgNXYyaDdWNXpNNiA5djJoNVY5eiIvPjxwYXRoIGZpbGw9IiNmZmYiIGQ9Ik0xMSAxOGw4LTggNCA0LTggOC01IDF6Ii8%2BPC9zdmc%2B" alt="Licença: GPLv3"></a>
  <img src="https://img.shields.io/badge/Versão-v1.5-brightgreen?logo=git&logoColor=white" alt="Versão: v1.5">
  <img src="https://img.shields.io/badge/Android-13-3DDC84?logo=android&logoColor=white" alt="Android 13">
  <img src="https://img.shields.io/badge/Java-sem%20Gradle-E76F00?logo=openjdk&logoColor=white" alt="Java sem Gradle">
  <img src="https://img.shields.io/badge/Root-não%20precisa-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSIjZmZmIiBzdHJva2Utd2lkdGg9IjMiIGQ9Ik03IDExVjdhNSA1IDAgMCAxIDEwIDB2NCIvPjxwYXRoIGZpbGw9IiNmZmYiIGZpbGwtcnVsZT0iZXZlbm9kZCIgZD0iTTMgMTBoMTh2MTNIM3pNMTAuNSAxNHY1aDN2LTV6Ii8%2BPC9zdmc%2B" alt="Não precisa de root">
  <img src="https://img.shields.io/badge/Testado%20no-Galaxy%20M62-8A63D2?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNNyAwaDEwYTIgMiAwIDAgMSAyIDJ2MjBhMiAyIDAgMCAxLTIgMkg3YTIgMiAwIDAgMS0yLTJWMmEyIDIgMCAwIDEgMi0yek03LjUgNHYxNGg5VjR6TTEwLjUgMjB2Mmgzdi0yeiIvPjwvc3ZnPg%3D%3D" alt="Testado no Galaxy M62">
</p>

<p align="center">
  <sub><a href="../README.md">English</a> &nbsp;|&nbsp; Português (Brasil)</sub>
</p>

<p align="center">
  <img src="../assets/haja_luz.png" width="240" alt="Um mago a cavalo erguendo um cajado que brilha no escuro">
  <br>
  <sub><i>Haja luz</i></sub>
</p>

## = Descrição do Projeto
Os celulares da Motorola acendem a lanterna quando você os chacoalha duas vezes. O Latris leva uma função parecida para o Samsung Galaxy M62, sem root.

Ele não tem tela, é um serviço que fica em segundo plano, percebe o gesto e acende ou apaga a lanterna, mesmo com a tela desligada. O projeto nasceu de uma vontade pessoal e serve também como estudo de Java e Android.

## § Funcionalidades
- **Gesto duplo**: chacoalhe o celular duas vezes de lado, com firmeza. Repita para apagar.
- **Funciona com a tela apagada**: o próprio movimento acorda o app.
- **Vibração curta**: avisa quando a lanterna acende ou apaga, até no modo silencioso.
- **Aviso diário**: a partir das 09:00, uma notificação diz se está tudo certo e há quanto tempo o app está ligado.
- **Volta sozinho**: religa depois de reiniciar o celular, após o primeiro desbloqueio.
- **Privacidade**: não pede acesso à internet, à câmera, aos arquivos nem à localização.

## ° Como Funciona
1. **Repouso**: o processador dorme, e o acelerômetro guarda as leituras na própria memória.
2. **Despertar**: os sensores "pegar o aparelho" e "inclinação" acordam o app quando há movimento.
3. **Leitura**: por 3 segundos, o app lê o que foi guardado, inclusive o que aconteceu antes de acordar.
4. **Decisão**: o detector olha só o eixo X (o lado curto da tela) e procura o vai e vem.

O gesto é aceito quando a força atinge **4 lados alternados**, com pelo menos **28 m/s²** em cada lado e no máximo **0,65 s** do primeiro ao último. Esses valores foram calibrados com gestos gravados no aparelho e ficam no topo do `Detector.java`.

## ▪ Estrutura do Projeto
| Caminho | Responsabilidade |
|---|---|
| `app/AndroidManifest.xml` | A ficha do app com nome, permissões e serviços |
| `app/src/.../Detector.java` | Decide se o movimento é o gesto. Não depende do Android |
| `app/src/.../Watcher.java` | O serviço: sensores, lanterna, notificações e registro |
| `app/src/.../WakeReceiver.java` | Religa o serviço ao iniciar o celular e às 09:00 para a notificação |
| `app/res/` | Ícones do app e da notificação, e os textos em inglês e português |
| `assets/` | Imagens usadas neste README |
| `scripts/` | Compilar, assinar, instalar e ver o registro |
| `tools/common.sh` | Funções usadas pelos scripts |
| `config.sh` | Modelo do celular, nomes e caminhos |

## + Como Compilar e Instalar

Siga os passos na ordem. Depois de baixar o projeto, rode tudo dentro da pasta dele.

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
São duas partes do SDK oficial do Google, cerca de 130 MB no total. Leia antes a [licença do SDK](https://developer.android.com/studio/terms): ao usar essas ferramentas, você a aceita.

```bash
mkdir -p tools/android-sdk/platforms tools/android-sdk/build-tools
curl -fO https://dl.google.com/android/repository/platform-33-ext3_r03.zip
curl -fO https://dl.google.com/android/repository/build-tools_r36_linux.zip
unzip -q platform-33-ext3_r03.zip -d tools/android-sdk/platforms
unzip -q build-tools_r36_linux.zip -d tools/android-sdk/build-tools
```

### Compilar
```bash
scripts/build.sh
```
Se deu certo, termina com `Done. Now run sign.sh`.

### Assinar
```bash
scripts/sign.sh
```
Na primeira vez, ele cria uma chave e pede para você inventar uma senha, que não aparece enquanto você digita. A chave fica fora do projeto, em `../latris-key/`. Guarde as duas, pois as próximas atualizações do app precisam delas.

### Preparar o celular
1. Em **Configurações > Sobre o telefone > Informações do software**, toque 7 vezes em **Número de compilação**.
2. Volte e, em **Opções do desenvolvedor**, ligue a **Depuração USB**.
3. Conecte o cabo e aceite o aviso que aparece na tela.
4. Confira a conexão:

```bash
adb devices
```
O número de série do celular deve aparecer com `device` ao lado. Se aparecer `unauthorized`, falta aceitar o aviso na tela.

### Instalar
```bash
scripts/install.sh
```
A notificação "Latris ligado" aparece no celular. Desconecte o cabo, chacoalhe duas vezes e haja luz!

### Resumo dos scripts
| Script | O que faz |
|---|---|
| `build.sh` | Transforma o Java em um APK sem assinatura |
| `sign.sh` | Assina o APK. Na primeira vez, cria a chave e pede uma senha |
| `install.sh` | Instala, libera as notificações, liga o serviço e deixa a bateria do app "sem restrição" por padrão, o que pode aumentar o consumo |
| `view-log.sh` | Mostra o estado do app e os últimos gestos |

### Caminhos próprios (opcional)
A maioria das pessoas pode pular esta parte. Se o seu ADB ou a sua chave de assinatura ficam em outro lugar, crie um arquivo chamado `config.local.sh` ao lado do `config.sh`, só com as linhas de que precisar:

```sh
ADB="/caminho/do/adb"
KEY="/caminho/da/chave.p12"
```
Esses valores substituem os padrões do `config.sh`. O git ignora esse arquivo, então ele fica só no seu PC.

### Desinstalar
```bash
adb uninstall io.github.luandevcodes.latris
```

## • Registro
O app anota os acontecimentos na sua pasta privada no celular. Para ver:

```bash
scripts/view-log.sh
```

O registro é escrito em inglês:

| Palavra | Significado |
|---|---|
| `GESTURE` | Gesto: foi aceito, e o app tentou acionar a lanterna |
| `ALMOST` | Quase: o movimento foi parecido, mas não o bastante |
| `STALE` | Velho: o app soube do gesto tarde demais e o ignorou |

`scripts/view-log.sh readings` mostra os números do acelerômetro de cada caso, úteis para calibrar.

## ! Limitações
- **Um aparelho só**: foi testado apenas no Galaxy M62 (SM-M625F) com Android 13, e os scripts recusam outros modelos. Para tentar em outro, mude `MODEL_PATTERN` no `config.sh`. O celular precisa ter ao menos um dos dois sensores que acordam o app. Não pretendo validar em outros modelos por ora.
- **Círculos rápidos** (a partir de cerca de 2,3 voltas por segundo, dependendo do tamanho) acionaram a lanterna nas simulações.
- **Gestos lentos** podem ser recusados.
- **Bateria**: o gasto no dia a dia ainda não foi medido de forma completa, analisarei com mais calma com o decorrer do tempo.
- **Câmera aberta**: a lanterna pode não acender enquanto outro app usa a câmera.

## ◉ Créditos
- **[Chop Torch](https://github.com/santanu19911013-svg/chop-torch)**, de santanu19911013-svg (GPLv3): o código-fonte dele foi estudado durante a criação do Latris. Vêm dele a abordagem de detectar o gesto no eixo X, a pausa de 0,35 s e o intervalo de 0,75 s. O detector foi reescrito e calibrado para o Galaxy M62.
- **Inteligência artificial (IA)**: boa parte do código, dos testes e da documentação foi escrita com o auxílio de ferramentas de IA, em especial do Claude da Anthropic, com direção, revisão e testes no aparelho realizados por mim.
- **Ícone do Latris**: criado mim e sob a mesma licença do projeto.

Este projeto é independente e não tem vínculo, patrocínio ou aprovação da Motorola, da Samsung ou do Google. Android é uma marca da Google LLC. As demais marcas pertencem aos seus donos e são citadas apenas para descrever o gesto e a compatibilidade.

---

## ◈ Licença

O **Latris** é licenciado sob os termos da **[GNU General Public License v3.0 (GPLv3)](../LICENSE)**, somente na versão 3. Qualquer pessoa pode usar, estudar, modificar e compartilhar, desde que as versões distribuídas continuem sob a mesma licença, com o código-fonte disponível.

Este software é disponibilizado na esperança de que seja útil, mas SEM QUALQUER GARANTIA, sem mesmo a garantia implícita de COMERCIABILIDADE ou ADEQUAÇÃO A UM DETERMINADO PROPÓSITO. Consulte o arquivo [LICENSE](../LICENSE) para obter mais detalhes.

---

**Developed by LuanDevCodes** <br>
*Ad Infinitum*