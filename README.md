<div align="center">
  <img src="docs/assets/brisa_musica_icon.png" alt="Ícone do Brisa Música" width="136" />

  <h1>Brisa player de música</h1>

  <p>
    Player de música local para Android construído em <strong>Kotlin</strong> e <strong>Jetpack Compose</strong>,<br />
    com visual translúcido em verde sálvia e pêssego, reprodução real e equalizador de 5 bandas.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Versão-1.0.0-5D9414?style=for-the-badge" alt="Versão 1.0.0" />
    <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-47740C?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-DE7408?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin & Jetpack Compose" />
    <img src="https://img.shields.io/badge/Release-Assinado%20(APK%20%7C%20AAB)-B55A00?style=for-the-badge" alt="Release Assinado" />
  </p>
</div>

---

## Sobre o app

O **Brisa Música** oferece uma experiência leve, moderna e sem anúncios para ouvir suas músicas locais com interface limpa, cartões em vidro fosco e controles completos diretamente na tela inicial.

### Principais recursos

- **Player completo na tela inicial**: disco animado, forma de onda sincronizada com o progresso, barra de avanço interativa, favoritos, modo aleatório e repetição (desativado, tudo ou uma faixa).
- **Abertura sem permissões invasivas**: seleção de arquivos individuais e pastas inteiras via *Storage Access Framework* (SAF), com leitura automática de metadados (título, artista, álbum, duração e capa).
- **Equalizador de 5 bandas + reforço de graves**: acessível dentro de **Configurações**, com curva de resposta em tempo real e perfis prontos (*Natural*, *Graves*, *Acústico*, *Voz clara* e *Lounge*).
- **Playlists e biblioteca persistentes**: banco de dados local com **Room** para faixas, histórico e playlists personalizadas, além de sincronização automática da playlist *Favoritas da Brisa*.
- **Personalização e conforto**: onze paletas pastéis (*Claro Pastel*, *Aurora Pastel*, *Azul Profundo Pastel*, *Inverno Pastel*, *Cristal Pastel*, *Ocre Solar Pastel*, *Oceano Cristal Pastel*, *Areia Orgânica Pastel*, *Lavanda Suave Pastel*, *Menta Fresca Pastel* e *Esmeralda Pastel*) salvas com **DataStore**, além de temporizador para desligar (15, 30, 60 ou 90 min).
- **Biblioteca demonstrativa integrada**: 4 faixas em áudio WAV prontas para tocar assim que o app é instalado.

### Formatos de áudio suportados

`MP3` · `FLAC` · `WAV` · `M4A` · `AAC` · `OGG` · `OPUS` · `WMA` · `AIFF` · `AMR` · `ALAC` · `3GP` · `WEBM` · `MKA` · `MIDI`

---

## Arquitetura e tecnologias

- **Interface**: Jetpack Compose + Material Design 3 + Edge-to-Edge
- **Tipografia local**: Outfit, Plus Jakarta Sans e JetBrains Mono
- **Áudio e efeitos**: `MediaPlayer`, `AudioFocusRequest`, `Equalizer` e `BassBoost`
- **Persistência**: Room Database (faixas e playlists) + Preferences DataStore (tema e equalizador)
- **Concorrência**: Kotlin Coroutines & Flow (`StateFlow` + `collectAsStateWithLifecycle`)
- **Estrutura de telas**:
  - **Início**: player principal e atalhos rápidos (*Abrir arquivos de áudio*, *Escolher pasta de músicas*, *Minhas playlists e fila* e *Configurações*).
  - **Em reprodução**: visualização expandida com temporizador e fila atual.
  - **Playlists e biblioteca**: criação, edição e reprodução de playlists + catálogo completo.
  - **Configurações**: equalizador, aparência, reprodução, temporizador, atalhos e formatos de áudio suportados.

---

## Como compilar localmente

### Pré-requisitos

- **JDK 21** (recomendado para Gradle 9)
- **Android Studio** recente (ou Android SDK com `compileSdk 37`)

### Executar build de teste

```bash
./gradlew :app:testDebugUnitTest
```

### Gerar Release assinado (APK e AAB)

Defina as variáveis de ambiente da sua keystore de upload e execute:

```bash
export KEYSTORE_PATH="/caminho/para/my-upload-key.jks"
export STORE_PASSWORD="sua_senha_da_keystore"
export KEY_PASSWORD="sua_senha_da_chave"

./gradlew assembleRelease bundleRelease
```

Saídas geradas:
- **APK**: `app/build/outputs/apk/release/app-release.apk`
- **AAB**: `app/build/outputs/bundle/release/app-release.aab`

---

## Publicar `Brisa_player_de_música_Release_v1.0.0` no GitHub

O repositório inclui o workflow [`.github/workflows/release.yml`](.github/workflows/release.yml), configurado para compilar e publicar **somente** artefatos **Release assinados** (`.apk` e `.aab`), nunca debug.

### 1. Gerar sua keystore de release (alias `upload`)

Caso ainda não tenha uma chave:

```bash
keytool -genkey -v -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

Converta o arquivo para Base64:

- **Linux / macOS:**
  ```bash
  base64 -w 0 my-upload-key.jks
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))
  ```

> **Segurança:** nunca faça commit de arquivos `.jks` ou `.keystore`. Eles já estão bloqueados no `.gitignore`.

### 2. Cadastrar os Secrets no GitHub

Em **Settings → Secrets and variables → Actions → New repository secret**, adicione:

| Secret | Descrição |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | Conteúdo em Base64 da `my-upload-key.jks` |
| `STORE_PASSWORD` | Senha da keystore |
| `KEY_PASSWORD` | Senha da chave de alias `upload` |

### 3. Disparar a release `v1.0.0`

```bash
git tag v1.0.0
git push origin v1.0.0
```

Você também pode disparar manualmente em **Actions → Release Assinado → Run workflow** informando a tag `v1.0.0`. Ao concluir, a release **`Brisa_player_de_música_Release_v1.0.0`** aparecerá na aba **Releases** com os arquivos assinados anexados.

---

<div align="center">
  <sub>Desenvolvido com carinho para o projeto <strong>Brisa player de música</strong>.</sub>
</div>
