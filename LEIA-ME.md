# Foco

1. Gerar o APK: envie esta pasta (inclusive `.github`) para um repositório no GitHub.
   Em Actions, abra a execução "APK" e baixe `foco-apk`.
2. Instale o APK no celular.
3. Ative o controle (uma vez), com depuração USB ou sem fio ligada:
   `adb shell dpm set-device-owner com.foco.app/.Admin`
   O Android só aceita se não houver contas no aparelho: remova as contas
   (Google etc.), rode o comando e adicione de novo. Faça backup antes.

Para desinstalar o Foco: com o foco terminado, toque em "Remover controle do Foco".
O desbloqueio no fim do tempo pode atrasar alguns minutos; abrir o app força a liberação.
