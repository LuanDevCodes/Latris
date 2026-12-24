<h1 align="center">
  <img src="../assets/latris.png" width="40" valign="middle" alt="Ícone da Latris">
  Latris - Ligue a lanterna de forma fácil
</h1>

<p align="center">
  <a href="../LICENSE"><img src="https://img.shields.io/badge/Licença-GPLv3-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNMyAxaDEzdjlsLTcgN3Y2SDN6TTYgNXYyaDdWNXpNNiA5djJoNVY5eiIvPjxwYXRoIGZpbGw9IiNmZmYiIGQ9Ik0xMSAxOGw4LTggNCA0LTggOC01IDF6Ii8%2BPC9zdmc%2B" alt="Licença: GPLv3"></a>
  <img src="https://img.shields.io/badge/Versão-v2.0-brightgreen?logo=git&logoColor=white" alt="Versão: v2.0">
  <img src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white" alt="Android 8 ou mais novo">
  <img src="https://img.shields.io/badge/Java-sem%20Gradle-E76F00?logo=openjdk&logoColor=white" alt="Java sem Gradle">
  <img src="https://img.shields.io/badge/Root-não%20precisa-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSIjZmZmIiBzdHJva2Utd2lkdGg9IjMiIGQ9Ik03IDExVjdhNSA1IDAgMCAxIDEwIDB2NCIvPjxwYXRoIGZpbGw9IiNmZmYiIGZpbGwtcnVsZT0iZXZlbm9kZCIgZD0iTTMgMTBoMTh2MTNIM3pNMTAuNSAxNHY1aDN2LTV6Ii8%2BPC9zdmc%2B" alt="Não precisa de root">
  <img src="https://img.shields.io/badge/Testado%20no-Galaxy%20M62-8A63D2?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNNyAwaDEwYTIgMiAwIDAgMSAyIDJ2MjBhMiAyIDAgMCAxLTIgMkg3YTIgMiAwIDAgMS0yLTJWMmEyIDIgMCAwIDEgMi0yek03LjUgNHYxNGg5VjR6TTEwLjUgMjB2Mmgzdi0yeiIvPjwvc3ZnPg%3D%3D" alt="Testado no Galaxy M62">
</p>

<p align="center">
  <sub><a href="../README.md">English</a> &nbsp;|&nbsp; Português (Brasil)</sub>
</p>

<p align="center">
  <img src="../assets/haja_luz.png" width="240" alt="Um mago a cavalo erguendo um cajado que brilha no escuro">
  &nbsp;
  <img src="../assets/latris_pt.gif" width="240" alt="A Latris sendo ligada e ajustada. Depois, com a tela apagada, duas chacoalhadas acendem a lanterna e outras duas apagam">
  <br>
  <sub><i>Haja luz</i></sub>
</p>

## = Descrição do Projeto
Os celulares da Motorola acendem a lanterna quando você os chacoalha duas vezes. A Latris leva uma função parecida para outros celulares Android, sem root. Ela foi criada e calibrada em um Samsung Galaxy M62.

Um serviço fica em segundo plano, percebe o gesto e acende ou apaga a lanterna, mesmo com a tela desligada. Uma única tela, bem simples, permite ligar, desligar e ajustar a Latris. O projeto nasceu de uma vontade pessoal e serve também como estudo de Java e Android.

## § Funcionalidades
- **Gesto duplo**: chacoalhe o celular duas vezes de lado, com firmeza. Repita para apagar.
- **Funciona com a tela apagada**: o próprio movimento acorda o app.
- **Você no controle**: toque na lanterna da tela para ligar ou desligar a Latris. A escolha vale até depois de reiniciar o celular.
- **Vibração em três níveis**: leve, média ou forte, até no modo silencioso (mas não se o Não Perturbe bloquear os alarmes). Também dá para desligar.
- **Volta sozinha**: se estiver ligada, a Latris volta depois de reiniciar o celular, após o primeiro desbloqueio. Uma vez por dia, por volta das 09:00, ela também confere em silêncio se o Android a encerrou.
- **Nada invasiva**: não envia avisos nem pede acesso à internet, à câmera, aos arquivos, à localização ou às notificações.
- **Português e inglês**: segue o idioma do celular.

## ❏ A Tela
| O que aparece | O que significa |
|---|---|
| **Desligada** | A Latris está desligada. Toque na lanterna para ligar |
| **Funcionando** | Tudo certo. O facho de luz fica azul |
| **Pode parar** | O Android pode encerrar a Latris para poupar bateria. A luz fica amarelada até você liberar o uso sem restrição |
| **Só com a tela acesa** | O celular não tem um sensor que o acorde, então o gesto só funciona com a tela acesa, mesmo bloqueada |
| **Incompatível** | O celular não tem flash ou sensor de movimento |

Se o sensor de movimento não tiver memória própria, **Funcionando** também avisa que, com a tela apagada, talvez seja preciso repetir o gesto.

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
| `app/src/.../Watcher.java` | O serviço: sensores, lanterna, vibração e registro |
| `app/src/.../WakeReceiver.java` | Se a Latris estiver ligada, religa o serviço ao iniciar o celular e às 09:00 |
| `app/src/.../SettingsProvider.java` | Guarda as suas escolhas e descobre o que o celular tem |
| `app/src/.../MainActivity.java` | Mostra a tela e a conecta ao Android |
| `app/screen/` | A tela em si, em HTML, CSS e JavaScript |
| `app/res/` | Ícones, cores e o texto da notificação em inglês e português |
| `assets/` | Imagens usadas neste README |
| `scripts/` | Compilar, assinar, instalar e ver o registro |
| `tools/common.sh` | Funções usadas pelos scripts |
| `config.sh` | Nomes e caminhos usados pelos scripts |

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
O app abre no celular. Toque na lanterna para ligar a Latris, libere o uso sem restrição, desconecte o cabo, chacoalhe duas vezes e haja luz!

Do Android 8 ao 12, uma notificação fixa "Latris ligada" aparece enquanto ela estiver ligada, porque o Android exige. Do 13 em diante, ela fica oculta, mas a Latris ainda aparece na lista de apps ativos, no fim do painel de notificações. Tocar em **Parar** ali a encerra até você abrir o app, até por volta das 09:00 ou até reiniciar o celular.

### Resumo dos scripts
| Script | O que faz |
|---|---|
| `build.sh` | Transforma o código e a tela em um APK sem assinatura |
| `sign.sh` | Assina o APK. Na primeira vez, cria a chave e pede uma senha |
| `install.sh` | Instala o app e o abre |
| `view-log.sh` | Mostra o estado do app e os últimos gestos, com a Latris ligada |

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
- **Testada em um aparelho até agora**: o app pode ser instalado em qualquer celular com Android 8 ou mais novo, mas só pude testar no Galaxy M62 (SM-M625F) com Android 13. Se faltar algum recurso no seu celular, o app avisa na tela.
- **Outras marcas**: algumas encerram apps em segundo plano por conta própria, mesmo com o uso sem restrição liberado. Em Xiaomi, Redmi e POCO, libere também o "Início automático", senão a Latris pode não voltar depois de reiniciar. Veja os passos de cada marca em [dontkillmyapp.com](https://dontkillmyapp.com). A sensibilidade também pode parecer diferente.
- **Celulares que percebem pouco movimento**: alguns só têm o sensor de "inclinação", que acorda o app quando o celular gira, e não quando só é chacoalhado. Com a tela apagada, incline o celular antes ou repita o gesto.
- **Celulares Motorola**: desligue o gesto da própria Motorola ("Lanterna rápida") antes de ligar a Latris. Com os dois ligados, um acende a lanterna e o outro apaga.
- **Círculos rápidos** (a partir de cerca de 2,3 voltas por segundo, dependendo do tamanho) acionaram a lanterna nas simulações.
- **Gestos lentos** podem ser recusados.
- **Bateria**: o gasto no dia a dia ainda não foi medido de forma completa, analisarei com mais calma com o decorrer do tempo.
- **Câmera aberta**: a lanterna pode não acender enquanto outro app usa a câmera.

## ◉ Créditos
- **[Chop Torch](https://github.com/santanu19911013-svg/chop-torch)**, de santanu19911013-svg (GPLv3): o código-fonte dele foi estudado durante a criação da Latris. Vêm dele a abordagem de detectar o gesto no eixo X, a pausa de 0,35 s e o intervalo de 0,75 s. O detector foi reescrito e calibrado para o Galaxy M62.
- **Inteligência artificial (IA)**: boa parte do código, dos testes e da documentação foi escrita com o auxílio de ferramentas de IA, em especial do Claude da Anthropic, com direção, revisão e testes no aparelho realizados por mim.
- **Ícone da Latris**: criado por mim e sob a mesma licença do projeto.

Este projeto é independente e não tem vínculo, patrocínio ou aprovação da Motorola, da Samsung ou do Google. Android é uma marca da Google LLC. As demais marcas pertencem aos seus donos e são citadas apenas para descrever o gesto e a compatibilidade.

---

## ◈ Licença

A **Latris** é licenciada sob os termos da **[GNU General Public License v3.0 (GPLv3)](../LICENSE)**, somente na versão 3. Qualquer pessoa pode usar, estudar, modificar e compartilhar, desde que as versões distribuídas continuem sob a mesma licença, com o código-fonte disponível.

Este software é disponibilizado na esperança de que seja útil, mas SEM QUALQUER GARANTIA, sem mesmo a garantia implícita de COMERCIABILIDADE ou ADEQUAÇÃO A UM DETERMINADO PROPÓSITO. Consulte o arquivo [LICENSE](../LICENSE) para obter mais detalhes.

---

**Developed by LuanDevCodes** <br>
*Ad Infinitum*