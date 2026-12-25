# Artemis — Auditoria técnica inicial da branch artemis-dev

Data: 25-12-2026  
Base auditada: conteúdo extraído de `Artemis_1.0.1_Jellyfin_Fase2_Audit.zip`  
Âmbito: leitura estática dos ficheiros Kotlin, Manifest, Gradle e documentação.  
Não foram executados Android Studio, Gradle, APK ou testes contra servidores reais.

## Resultado executivo

A extração do ZIP para `ArtemisApp/` foi concluída pelo GitHub Actions. A branch de trabalho é `artemis-dev`. A branch `main` não foi modificada.

O projeto contém uma base Android/Compose utilizável para continuar, mas não está pronto para ser considerado uma implementação completa do Artemis. A própria documentação da versão identifica IPTV, música, audiolivros, livros, perfis, cache e várias definições como incompletos ou de demonstração.

## Pontos positivos confirmados por leitura

- Projeto Kotlin com Jetpack Compose e navegação Compose.
- Configuração Android: compileSdk/targetSdk 36, minSdk 23 e ABI arm64-v8a.
- Gradle Wrapper 8.11.1, AGP 8.10.1 e Kotlin 2.0.21.
- Limites de memória/worker e compilação Kotlin in-process presentes em gradle.properties.
- Cliente HTTP com timeouts e execução de pedidos de rede em Dispatchers.IO.
- Teste de disponibilidade Jellyfin/Emby e autenticação HTTP comum implementados no cliente.
- A interface de login expõe um botão para testar a ligação antes de autenticar.
- A navegação oculta a barra inferior fora dos quatro destinos principais.

## Intervenções já aplicadas nesta branch

- O token de sessão passou a ser cifrado com AES-GCM usando uma chave não exportável do Android Keystore.
- Foi incluída migração automática do antigo valor `access_token` em texto simples para o novo campo cifrado, removendo o campo antigo após a migração bem-sucedida.
- O identificador do dispositivo passou a ser UUID persistente por instalação, em vez de um valor fixo partilhado.
- O Manifest passou a usar `allowBackup=false` para evitar que os dados privados da aplicação sejam incluídos nas cópias de segurança Android.
- O login passou a aceitar endereço local/principal, endereço externo/Tailscale, ambos ou apenas o externo.
- O teste de ligação verifica os endereços preenchidos e a autenticação tenta o principal primeiro, recorrendo ao externo se o primeiro falhar.
- A sessão fica associada ao endereço que autenticou com sucesso; os endereços configurados são guardados para reutilização.
- Foi preparada uma GitHub Action para compilar APK debug ARM64 com JDK 21 e Android SDK 36.
- Estas alterações foram revistas estaticamente, mas ainda não foram compiladas nem testadas num dispositivo.

### P0 — Segurança ainda a validar

1. Os URLs de reprodução incluem o token como parâmetro `api_key`. Tokens em URLs podem acabar em logs, relatórios de falha ou histórico interno. Deve avaliar-se a utilização de cabeçalhos de autorização quando o leitor suportar; quando não suportar, limitar a exposição.
2. O tráfego HTTP simples continua permitido globalmente para compatibilidade com servidores locais. HTTP sem TLS não cifra credenciais; deve ser explicado na interface e restringido quando possível.
3. A cifragem Android Keystore e a migração de sessões antigas precisam de teste em dispositivos Android API 23+ e em atualização sobre uma instalação que já tenha sessão guardada.

### P1 — Robustez e diagnóstico da API

1. Vários métodos (`getResumeItems`, `getLatestItems`, `getItemsByType`, `getLibraries`, `getLibraryItems`, `search`, favoritos e estado visto) absorvem exceções e devolvem listas vazias ou não devolvem estado. A interface não consegue distinguir “sem conteúdo” de “falha de rede/autorização”.
2. O teste de ligação verifica apenas o endpoint público. Um sucesso não prova que a autenticação nem as operações de biblioteca funcionam.
3. A compatibilidade Emby está apenas parcialmente demonstrada: a autenticação usa endpoint comum, mas as operações subsequentes dependem do Jellyfin SDK.
4. A URL de reprodução montada por `getPlaybackInfo` concatena caminhos relativos com a URL base. Deve usar uma resolução URI consistente para preservar subcaminhos de reverse proxy.
5. O perfil de reprodução é construído com listas de perfis vazias e um bitrate fixo elevado; precisa de capacidades reais do dispositivo e negociação por conteúdo.
6. O identificador de dispositivo fixo foi substituído por UUID persistente por instalação; falta validar o comportamento em reinstalação e limpeza de dados.

### P1 — Arquitetura e persistência

1. A seleção local/externa já está disponível no login, mas continua a existir uma única sessão ativa. Falta failover automático durante a utilização/reprodução, prioridade configurável, monitorização e gestor de vários servidores.
2. O cliente mistura autenticação HTTP manual, SDK Jellyfin, persistência e construção de URLs na mesma classe. Recomenda-se separar repositório, transporte, sessão e modelos.
3. As ações de favorito e visto não comunicam sucesso/falha à interface.
4. A sessão não tem fluxo de renovação/recuperação de token documentado.

### P2 — Produto e interface

- IPTV ainda não possui fontes M3U/M3U8/Xtream nem EPG funcional.
- Música, audiolivros, livros e séries ainda não têm fluxos de biblioteca e reprodução completos ligados às fontes reais.
- Cache de imagens, paginação, filtros e ordenação estão em falta.
- Definições e perfis não estão completos.
- O leitor ainda não demonstra o OSD aprovado nem seleção funcional de motores.
- A adaptação final a mobile, tablet e TV necessita de validação visual em dispositivos.

## Plano de trabalho recomendado

1. **Validar a fundação de segurança:** testar armazenamento cifrado/migração, confirmar política HTTP/HTTPS e rever exposição de tokens em URLs.
2. **Camada de servidores:** modelo de servidor com vários endpoints, teste independente, seleção local/externa e failover observável.
3. **Bibliotecas reais:** contratos de repositório, estados de carregamento/erro/vazio, paginação e cache.
4. **Definições funcionais:** ligar cada categoria a preferências persistentes reais.
5. **IPTV:** fontes M3U/M3U8 e Xtream, EPG e gestão de fontes.
6. **Leitores:** implementar os fluxos próprios para vídeo, TV, música, audiolivros e livros conforme as decisões aprovadas.
7. **Validação:** compilar e testar no ambiente Android do utilizador; validar Jellyfin local/Tailscale, Emby, mobile, tablet e TV.

## Limites desta auditoria

Esta é uma auditoria estática, não uma certificação de compilação ou funcionamento. Não foi executado Gradle, não foi produzido APK e não houve acesso ao servidor Jellyfin/Emby do utilizador. Os pontos acima devem ser confirmados com testes depois das correções.


## Atualização — versão 1.0.2
Foi acrescentado no ecrã de entrada o campo de endereço externo/Tailscale e a possibilidade de usar apenas esse endereço. O teste verifica os endereços configurados; a autenticação tenta primeiro o endereço principal e depois o externo. Isto é fallback no início de sessão, não failover automático durante a reprodução.

Foi adicionada a workflow `.github/workflows/build-artemis-debug.yml` para gerar o APK debug ARM64 em GitHub Actions. A execução ainda precisa de ser iniciada manualmente na página Actions se o push feito pela integração não disparar workflows. Até existir um resultado verde e um artefacto, não considerar a compilação validada.


## Diagnóstico e correção de autenticação Jellyfin — 25-12-2026

O log do servidor, após uma tentativa de login do Artemis, mostrou:
`ArgumentNullException: Value cannot be null. (Parameter 'request.App')`
em `SessionManager.AuthenticateNewSessionInternal`, durante
`POST /Users/AuthenticateByName`.

A causa compatível com este sintoma é o uso do cabeçalho legado
`X-Emby-Authorization`. Em versões recentes do Jellyfin, o cabeçalho de
autorização esperado é `Authorization: MediaBrowser ...`; quando o cabeçalho
legado não é processado, os metadados do cliente (incluindo App/Client) não
chegam ao controlador e a criação da sessão falha.

Correção aplicada na branch `artemis-dev`:
- O teste de ligação e o pedido de autenticação passaram a enviar
  `Authorization` em vez de `X-Emby-Authorization`.
- Versão incrementada para 1.0.4 (versionCode 5).
- README atualizado.

Estado: correção baseada no stack trace observado e no comportamento documentado
do Jellyfin; ainda não compilada nem validada com nova tentativa de login no
servidor do utilizador. A Build #17 continua a ser a versão anterior (1.0.3).
