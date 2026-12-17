# trebuchet-port

[Português](#português) · [English](#english)

---

## Português

Port do **Trebuchet** (launcher do LineageOS 22.2) como app comum, para **Android 12 ou mais novo**. Não precisa de root nem de ROM customizada.

### Baixar
O APK está em [Releases](https://github.com/Daniel5335212/trebuchet-port/releases/latest).
Depois de instalar, escolha o Trebuchet em **Configurações → Apps → Apps padrão → App de início**. Não remova o launcher atual, para ter como voltar.

### Estado
- **22.2 (branch `launcher-lineageos-custom-rom`)**: testada em um Android 17 e funcionando de forma estável. Sem blur.
- **24.0 (branch `lineage-24.0`)**: compila, mas **não funcionou** no Android 17 em que foi testada. Não use.
- **`tema-por-versao`**: experimental e não testada. Blur e cores dinâmicas só no Android 16 QPR1+, tema preto/branco nos demais.

### O que não tem
- Tela de recentes, gestos próprios e barra de tarefas (exigem ser app de sistema).
- Configurações do LineageOS, bloqueio de apps e lixeira de arquivos da tela inicial.
- As flags de recursos do launcher estão todas desligadas.

### Observações
- O APK é de teste, com assinatura de debug. Para atualizar por cima de outra versão pode ser preciso desinstalar a anterior (a organização da tela se perde).
- Esta versão usa o identificador `io.github.daniel5335212.trebuchet`.

### Como é compilado
O repositório guarda só os arquivos do port. O GitHub Actions executa `tools/prepare.sh`, que baixa o código do LineageOS, gera as flags e aplica os ajustes de `tools/patch.py`, e depois compila com Gradle.
Para publicar uma release, dispare o workflow manualmente na `launcher-lineageos-custom-rom`.

### Licença
O código do launcher vem do LineageOS/AOSP, sob **Apache License 2.0**. Este repositório não é afiliado ao LineageOS.

---

## English

A port of **Trebuchet** (the LineageOS 22.2 launcher) as a regular app for **Android 12 or newer**. No root or custom ROM required.

### Download
The APK is on [Releases](https://github.com/Daniel5335212/trebuchet-port/releases/latest).
After installing, pick Trebuchet under **Settings → Apps → Default apps → Home app**. Don't uninstall your current launcher, so you can switch back.

### Status
- **22.2 (`launcher-lineageos-custom-rom` branch)**: tested on one Android 17 device and stable. No blur.
- **24.0 (`lineage-24.0` branch)**: builds, but **did not work** on the Android 17 device it was tested on. Don't use it.
- **`tema-por-versao`**: experimental and untested. Blur and dynamic colors only on Android 16 QPR1+, static black/white theme elsewhere.

### What's missing
- Recents screen, custom gestures and the taskbar (they require a system app).
- LineageOS settings, app lock and the home screen file trash.
- All launcher feature flags are turned off.

### Notes
- The APK is a test build signed with a debug key. Updating over another version may require uninstalling it first (your home screen layout is lost).
- This version uses the application id `io.github.daniel5335212.trebuchet`.

### How it's built
This repository only holds the port's files. GitHub Actions runs `tools/prepare.sh`, which downloads the LineageOS source, generates the flags and applies the fixes in `tools/patch.py`, then builds with Gradle.
To publish a release, trigger the workflow manually on `launcher-lineageos-custom-rom`.

### License
The launcher code comes from LineageOS/AOSP under the **Apache License 2.0**. This repository is not affiliated with LineageOS.
