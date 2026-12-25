# Artemis

Projeto Android em Kotlin e Jetpack Compose.

## Configuração desta versão
- Versão: 1.0.1 (versionCode 2)
- Android compileSdk/targetSdk: 36
- minSdk: 23
- ABI: arm64-v8a
- Android Gradle Plugin: 8.10.1
- Gradle Wrapper: 8.11.1
- Kotlin: 2.0.21
- JDK recomendado: 21 (bytecode Java/Kotlin 17)

## Ligação a Jellyfin / Emby
O ecrã de entrada permite testar o endereço antes da autenticação. São aceites endereços
HTTP e HTTPS, incluindo caminhos de reverse proxy. Para servidores locais sem HTTPS,
o manifesto permite HTTP simples. Nesse cenário, as credenciais não são cifradas na rede;
preferir HTTPS sempre que possível.

## Limitações conhecidas
A autenticação usa um endpoint compatível com Jellyfin e Emby. As restantes operações
continuam baseadas no Jellyfin SDK e a compatibilidade completa com Emby ainda requer
validação. As páginas IPTV, música, audiolivros, livros, gravações e várias definições
contêm ainda elementos de demonstração ou placeholders.

Consultar `RELATORIO_REVISAO_UI.txt` para a auditoria detalhada, estado real das áreas e
próximos passos.

## Compilação
Abrir a pasta `ArtemisApp` no Android Studio com JDK 21 e SDK Android 36 instalado.
A compilação não foi executada durante esta revisão.
