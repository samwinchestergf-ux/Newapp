# Artemis

Projeto Android em Kotlin e Jetpack Compose.

## Configuração desta versão
- Versão: 1.0.4 (versionCode 5)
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


## Endereços de servidor — versão 1.0.2
O ecrã de entrada permite agora configurar um endereço principal/local e um endereço
externo opcional (por exemplo, um endereço Tailscale). O teste verifica o principal e,
se este falhar, tenta o externo. A autenticação segue a mesma ordem e guarda a sessão
no endereço que respondeu. Os endereços ficam guardados para reutilização.

Nota: esta versão implementa fallback durante o teste e autenticação inicial. A mudança
automática de endereço durante uma reprodução ou sessão já aberta ainda não está
implementada. A compatibilidade das operações de biblioteca com Emby também necessita
de testes reais; a camada de operações continua a usar o SDK Jellyfin.

## Segurança de sessão
Os tokens são guardados cifrados com AES-GCM e uma chave Android Keystore. A migração
de tokens antigos ocorre na primeira leitura da sessão. O identificador do dispositivo
é único por instalação. O backup Android está desativado para os dados privados da app.


## Correção de autenticação Jellyfin — versão 1.0.4
O pedido de autenticação passou a enviar os metadados do cliente no cabeçalho
`Authorization: MediaBrowser ...`, em vez do cabeçalho legado
`X-Emby-Authorization`. A alteração responde ao erro do servidor
`ArgumentNullException: request.App`, observado quando o Jellyfin não reconhece
os metadados de cliente enviados pelo formato legado. A alteração foi aplicada
na branch `artemis-dev`; ainda necessita de compilação e teste real no servidor.
