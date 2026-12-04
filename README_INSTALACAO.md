# NEXUS REBOOT X — Projeto Android Pronto para GitHub Actions

1. Crie um repositório no GitHub e envie estes arquivos junto com o build web em `app/src/main/assets/` (`npm run build` -> copie `dist/*` para `app/src/main/assets/`).
2. O workflow `.github/workflows/android-apk.yml` já corrige o travamento de `sdkmanager --licenses` usando `set +o pipefail; yes | sdkmanager --licenses || true`.
3. Após o workflow concluir, baixe o artefato `NEXUS-REBOOT-X-debug.apk` na aba Actions.
4. Nota: Um APK debug serve para validação e testes locais (ex. Moto E40); distribuição em loja requer assinatura release.
