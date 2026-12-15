# trebuchet-port

Port experimental do Trebuchet (LineageOS 22.2) como app comum para Android 12+.
Sem tela de recentes nem gestos próprios (exigiriam ser app de sistema).

**Estado: compila, mas ainda não foi testado em aparelho.** O APK sai no artefato `resultado` do GitHub Actions.

## Blur
Ao abrir a gaveta de apps, o papel de parede é desfocado. Em **Configurações do Trebuchet** dá para desligar
("Blur") e ajustar a intensidade. Usa a API pública de blur de janela, então só aparece se o aparelho
permitir blur entre janelas.

## Branch tema-por-versao (experimental)
- Android 16 QPR1 ou mais novo: blur e cores dinâmicas do sistema.
- Android 12 a 15: sem blur e com tema preto/branco estático (claro/escuro do sistema).
- Android 16 QPR0: sem blur, mas as cores ainda são dinâmicas (limitação dos recursos do Android).
A versão é lida de `Build.VERSION.SDK_INT_FULL`, o mesmo dado do `build.prop`.
