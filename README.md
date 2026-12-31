# Brisa Música

Player de música local para Android construído em Kotlin e Jetpack Compose, com visual translúcido em verde sálvia e pêssego, reprodução real de áudio, equalizador de 5 bandas, pastas, playlists e suporte a 12 formatos de áudio.

## Publicar `Brisa_player_de_música_Release_v1.0.0` (Release assinado)

O projeto já inclui um workflow do GitHub Actions (`.github/workflows/release.yml`) configurado para compilar e publicar **apenas** os artefatos **Release assinados** (`.apk` e `.aab`), sem gerar ou publicar versão debug.

### 1. Gerar sua keystore de release (alias `upload`)

No seu computador, se você ainda não tiver uma chave de upload:

```bash
keytool -genkey -v -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

Converta a keystore para Base64:

- **Linux/macOS:** `base64 -w 0 my-upload-key.jks` (ou `base64 -i my-upload-key.jks | tr -d '\n'`)
- **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`

> Nunca envie o arquivo `my-upload-key.jks` para o repositório. Ele já está bloqueado no `.gitignore`.

### 2. Configurar os Secrets no GitHub

No repositório, acesse **Settings → Secrets and variables → Actions → New repository secret** e crie:

- `RELEASE_KEYSTORE_BASE64`: conteúdo Base64 da sua `my-upload-key.jks`
- `STORE_PASSWORD`: senha da keystore
- `KEY_PASSWORD`: senha da chave `upload`

### 3. Publicar a versão `v1.0.0`

Crie e envie a tag:

```bash
git tag v1.0.0
git push origin v1.0.0
```

O workflow criará automaticamente a release **`Brisa_player_de_música_Release_v1.0.0`** com o APK e o AAB assinados.
