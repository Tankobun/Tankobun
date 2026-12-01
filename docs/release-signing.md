# Official APK signing

The minimum Android version is Android 10 (API 29).

| Releases | Certificate SHA-256 | Notes |
|---|---|---|
| Up to 4.2.1 | `52aee0b1f34ffa3c8277f2099c5e447ef18df36d7ed1d4e33ba7acc8b91a77c8` | Original key, APK Signature Scheme v2 |
| 4.2.2 | `e70be3de98b77f0951f523e881b5482a0f0184a16804f37444436f0e6dcfa720` | Rotated from the original key; this key was lost |
| 4.3 and later | `72c0a03595ef5e7b75c3f6b2c9c48ae277800e57d245b9486b7ad574c41c767f` | Kept in the repository secrets and pinned in the `TANKOBUN_RELEASE_CERT_SHA256` variable |

Because the 4.2.2 key was lost, no existing installation can update in place to the first release with the new key: every user backs up and reinstalls once. [New APK signing key](signing-change.md) explains this to users. No rotation lineage is used, since most installations are on 4.2.2 and its key cannot sign one.

## Creating the release key

Run this once on a computer with Java 21 and the `gh` CLI signed in to an account that can manage the repository secrets:

```sh
signing/create-release-key.sh --set-secrets
```

It creates a PKCS12 keystore with a random password in `~/tankobun-signing/<date>/`, uploads the secrets below and pins the certificate SHA-256 in the `TANKOBUN_RELEASE_CERT_SHA256` variable. Record that SHA-256 in the table above.

GitHub secrets cannot be read back. Keep the output folder in a password manager and on a second device: it is the only way to sign releases outside this repository or to move the key elsewhere.

| Secret or variable | Contents |
|---|---|
| `TANKOBUN_RELEASE_KEYSTORE_BASE64` (secret) | Base64 of the keystore (PKCS12 or JKS) |
| `TANKOBUN_RELEASE_STORE_PASSWORD` (secret) | Keystore password |
| `TANKOBUN_RELEASE_KEY_ALIAS` (secret) | Optional when the keystore holds a single key |
| `TANKOBUN_RELEASE_KEY_PASSWORD` (secret) | Optional when it equals the keystore password |
| `ANILIST_CLIENT_ID` (secret or variable) | AniList API client id |
| `TANKOBUN_RELEASE_CERT_SHA256` (variable) | SHA-256 of the release certificate |

## Maintainer release procedure

Official APKs are built and signed by the **Release APK** GitHub Actions workflow (`.github/workflows/release-apk.yml`). It never creates a GitHub release.

1. Keep the application id `com.tankobun.app` and increase `versionCode` for each release.
2. Run **Actions → Release APK → Run workflow** with the branch, tag or commit to build (`main` by default).
3. The workflow builds an unsigned release APK with the AniList client id and the default update address `https://tankobun.github.io/Tankobun/updates.json`. It leaves all `tankobunRelease*` Gradle properties unset.
4. `signing/sign-release-apk.sh` refuses any key whose certificate differs from `TANKOBUN_RELEASE_CERT_SHA256`, aligns the APK, signs it with APK Signature Scheme v2 and v3 and verifies it for API 29–32 and 33–36. The run summary lists the version, size and SHA-256 for the update manifests.
5. Download the `tankobun-<version>` artifact and test installing it over the previous official release without uninstalling, checking that user data remains available. For the first release with the new key, test the backup, uninstall, install and restore steps from [New APK signing key](signing-change.md) instead.
6. Publish only that signed APK. Create the GitHub release by hand with the tag `v<versionName>` and the APK attached as `tankobun-<versionName>.apk`, so the website, the update manifests and apps such as Obtainium find it. Then update both update manifests with its exact size and SHA-256, and update the website and release notes.

Pull requests that change the workflow or `signing/` run the same build and signing checks without uploading the APK.

The Gradle single-keystore signing configuration (`tankobunRelease*` properties) is suitable for independent builds. Official APKs come only from the workflow.

## First release with the new key (4.3)

Installed apps can only be told through the update manifest. Versions 4.0.0 to 4.2.2 check it at most once a day without any notification, and show it only in **Settings → About**: "Version X is available", the update's changelog in the app language (`pt-BR`, `es`, `zh-CN`, falling back to `en`), **Download update** and **Open release notes** (`releaseUrl`). `mandatory` is parsed but not shown. The manifest entry must have a higher `versionCode` than the installed app, so publish it only with the new release.

**Download update** saves the APK inside the app and opens the installer, which then fails because of the new key, and the file is gone after uninstalling. The changelog therefore starts with the reinstall steps and sends users to the release page instead. Use this as `stable.changelog`, followed by the release's own changes:

```json
{
  "en": [
    "IMPORTANT: this version has a new signature and cannot be installed over the app you have now. Do not use Download update.",
    "1. In Settings → Backups, tap Save backup and Save settings, and keep both files in Downloads.",
    "2. Tap Open release notes and download the new APK in the browser.",
    "3. Uninstall Tankobun, install the new APK and restore both backups in Settings → Backups.",
    "Downloaded chapters, extensions installed inside the app and sign-ins are not in backups: sign in to AniList again and reinstall your extensions.",
    "Full guide: https://github.com/Tankobun/Tankobun/blob/main/docs/signing-change.md"
  ],
  "pt-BR": [
    "IMPORTANTE: esta versão tem uma nova assinatura e não instala por cima do app que você tem agora. Não use Baixar atualização.",
    "1. Em Configurações → Backups, toque em Salvar backup e em Salvar configurações e guarde os dois arquivos em Downloads.",
    "2. Toque em Abrir notas da release e baixe o APK novo pelo navegador.",
    "3. Desinstale o Tankobun, instale o APK novo e restaure os dois backups em Configurações → Backups.",
    "Capítulos baixados, extensões instaladas dentro do app e logins não entram no backup: entre no AniList de novo e reinstale suas extensões.",
    "Guia completo: https://github.com/Tankobun/Tankobun/blob/main/docs/signing-change.md"
  ],
  "es": [
    "IMPORTANTE: esta versión tiene una firma nueva y no se instala encima de la app que tienes ahora. No uses Descargar actualización.",
    "1. En Ajustes → Copias de seguridad, toca Guardar copia y Guardar ajustes, y guarda los dos archivos en Descargas.",
    "2. Toca Abrir notas de la release y descarga el APK nuevo en el navegador.",
    "3. Desinstala Tankobun, instala el APK nuevo y restaura las dos copias en Ajustes → Copias de seguridad.",
    "Los capítulos descargados, las extensiones instaladas dentro de la app y las sesiones no están en las copias: vuelve a iniciar sesión en AniList y reinstala tus extensiones.",
    "Guía completa: https://github.com/Tankobun/Tankobun/blob/main/docs/signing-change.md"
  ],
  "zh-CN": [
    "重要：此版本使用新签名，无法覆盖安装您现在的应用。请不要使用“下载更新”。",
    "1. 在“设置 → 备份”中点按“保存备份”和“保存设置”，并将两个文件保存到“下载”文件夹。",
    "2. 点按“打开发行说明”，在浏览器中下载新 APK。",
    "3. 卸载 Tankobun，安装新 APK，然后在“设置 → 备份”中还原两个备份。",
    "已下载的章节、在应用内安装的扩展和登录状态不包含在备份中：请重新登录 AniList 并重新安装扩展。",
    "完整指南：https://github.com/Tankobun/Tankobun/blob/main/docs/signing-change.md"
  ]
}
```

4.2.2 reads `https://tankobun.github.io/Tankobun/updates.json` (`docs/updates.json`). Versions 4.0.0 to 4.2.1 read an older address that no longer exists, so those users only learn about the change from the README, the release notes and the website.

Also link [New APK signing key](signing-change.md) from the release notes and from the website download button, and publish the new certificate SHA-256 in the release notes.
