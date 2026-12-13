# SPOOK Android (PentestLink)

App Android (Kotlin + Jetpack Compose) do ecossistema SPOOK. Comunica-se com o **Relay** (chat, tasks, IA, media, relatórios, pad, finance, reader) e com o **Arch Server** (comandos, métricas, terminal, teclado, scans).

![Arquitetura do SPOOK](docs/arquitetura.png)

## Versão atual

- **versionName**: 1.22
- **versionCode**: 22
- **minSdk**: 29 (Android 10)
- **targetSdk**: 36
- **Package**: `com.taylor.pentestlink`

## Funcionalidades

| Aba | Descrição | Backend |
|-----|-----------|---------|
| **HOME** | Dashboard com status de conexão, bateria do celular, ações rápidas | Relay + Arch |
| **CHAT** | Mensagens sincronizadas via Socket.IO + Drive (um arquivo por msg) | Relay |
| **IA** | Assistente (modelo configurado no relay: Ollama no Umbrel ou Groq) com tool-call para scans/comandos | Relay `/ia` |
| **READER** | Leitor de e-books cross-device (ficha por livro = sha256 do conteúdo) | Relay HTTP + Socket |
| **PAD** | Notas + Tasks com sync HTTP + Socket (merge 3 vias, calendário) | Relay |
| **SCANS** | Galeria de relatórios (nmap/nikto/gobuster...) + Termux RUN_COMMAND | Relay (media/relatorios) |
| **FINANCE** | Despesas e parcelas (Room local + sync relay LWW) | Relay HTTP |
| **CONFIG** | Pareamento, URLs, Drive (SAF), logs | — |

## Telas

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="250" alt="HOME"><br><b>HOME</b> — status do Arch e do celular</td>
    <td align="center"><img src="docs/screenshots/scans.png" width="250" alt="SCANS"><br><b>SCANS</b> — catálogo de nmap/nikto</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/ia.png" width="250" alt="IA"><br><b>SPOOK IA</b> — assistente com tool-call</td>
    <td align="center"><img src="docs/screenshots/notebook.png" width="250" alt="NOTEBOOK"><br><b>NOTEBOOK</b> — comandos e mirror do Arch</td>
  </tr>
</table>

## Arquitetura de rede

Todos os componentes conversam pela **tailnet**; nada fica exposto na internet.

| Caminho | Protocolo | Para quê |
|---------|-----------|----------|
| App → Relay | Socket.IO / HTTP | chat, tasks, pad, IA, notificações, leitura |
| App → Arch | Socket.IO / HTTP | comandos, métricas, terminal, teclado, scans |
| Relay → Arch | Socket.IO (`/ia`) | executa tool-calls da IA (scans/comandos) |
| Relay → Drive | rclone | persistência de mídia, relatórios, livros, pad, finance |

## Build

```bash
# Requisitos: JDK 17+ (jdk-openjdk no Arch), Android SDK 36
git clone https://github.com/0v3rgod/spook-android.git
cd spook-android
./gradlew assembleDebug
# APK em: app/build/outputs/apk/debug/app-debug.apk
```

## Instalação no Poco X7

```bash
adb -s <SERIAL_DO_CELULAR> install -r app/build/outputs/apk/debug/app-debug.apk
```

## Configuração (prefs `pentestlink_config`)

| Chave | Padrão | Descrição |
|-------|--------|-----------|
| `servidor_url` | `http://<ARCH_TAILSCALE_IP>:5000` | Arch (comandos/métricas/terminal) |
| `chat_url` | `http://<RELAY_TAILSCALE_IP>:5000` | Relay (chat/tasks/IA/media/relatorios/pad/finance/reader) |
| `ia_url` | `http://<RELAY_TAILSCALE_IP>:5000/ia` | Namespace IA do relay |
| `relatorios_url` | `http://<RELAY_TAILSCALE_IP>:5000` | Relatórios via relay |
| `media_url` | `http://<RELAY_TAILSCALE_IP>:5000` | Mídia via relay |
| `pad_url` | `http://<RELAY_TAILSCALE_IP>:5000` | Pad via relay |

**Drive (SAF)**: pasta `SPOOK` selecionada manualmente uma vez (tree URI `acc=5` no Poco X7). Persistido em `spook_drive`/`tree_uri`.

## Pareamento

1. App abre tela de pareamento → gera chave pública Ed25519
2. Envia pro Arch (`/parear`) → Arch salva `chave_publica_celular.pem`
3. Arch gera token de sessão → salva em `~/.pentestlink/token_sessao.txt`
4. App recebe token → usa em `Authorization: Bearer <token>` (HTTP) e `auth={token}` (Socket.IO)

## Termux (scans no celular)

- Permissão `com.termux.permission.RUN_COMMAND` no manifest
- `TermuxLauncher.executarComandoScan` inicia `com.termux.RUN_COMMAND`
- Script `~/.local/bin/pentestlink-scan` no Termux roda o scan, faz `tee` no log e `curl -F` pro relay (`/upload` com `pasta=relatorios`)
- Requer aprovação única: Settings → Termux → "Allow external apps"

## Decisões de segurança

- **Token fora do código**: o app pareia por Ed25519 e guarda o token em `EncryptedSharedPreferences` (AES-256-GCM). Nada de token, chave ou URL fixa no APK.
- **HTTP só na tailnet**: `network_security_config.xml` libera cleartext apenas para os IPs Tailscale conhecidos; o resto exige TLS ou é bloqueado.
- **Autenticação em duas camadas**: `Authorization: Bearer <token>` nas rotas HTTP e `auth={token}` no `connect` do Socket.IO (relay e Arch validam com `hmac.compare_digest`).
- **Permissões com finalidade**: `INTERNET`, `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE*` para o serviço de notificações; `RUN_COMMAND` para o Termux; `BLUETOOTH*`, `LOCATION*`, `CAMERA` e `RECORD_AUDIO` apenas nos recursos que usam hardware.
- **Sem segredos no repo**: keystore/release signing, `.env` e capturas com dados reais ficam fora do versionamento. As imagens deste README foram tiradas com uma sessão limpa (sem mensagens nem caminhos pessoais).
- **Superfície mínima**: o app é cliente — não abre porta, não roda servidor local e não recebe conexões de entrada.

Fora do escopo: aparelho comprometido ou token vazado (nesse caso, gere outro e atualize relay + Arch + app).

## English summary

**SPOOK Android** (internal name PentestLink) is the Kotlin/Compose client of the SPOOK stack. Chat, tasks, AI assistant, e-book reader, note pad, scan catalog and finance all sync through a Socket.IO/HTTP relay, while the Arch server executes commands, exposes metrics and streams the desktop mirror. Every hop runs over a private Tailscale tailnet. Pairing is Ed25519-based, the session token lives in `EncryptedSharedPreferences`, and cleartext HTTP is restricted to known tailnet addresses.


## Estrutura principal

```
app/src/main/java/com/taylor/pentestlink/
├── finance/           # Room entities, DAO, Store, Client, UI (Expenses/Installments)
├── ui/theme/          # SpookTheme, ícones custom (ImageVector), tipografia Mono
├── ConexaoChat.kt     # Socket.IO chat/tasks/pad/IA
├── ConexaoNotebook.kt # Socket.IO comandos/métricas/terminal (Arch)
├── HubStore.kt        # Modelo local (Task, Expense, Livro, Leitura)
├── MainActivity.kt    # BottomNav (7 abas), navegação Compose
├── NotificacaoPcServico.kt # Foreground service (notificações do relay)
├── Pareamento.kt      # Chaves Ed25519, token de sessão
├── TelaDashboard.kt   # Home (status, bateria, ações)
├── TelaPad.kt         # Abas NOTES / TASKS (calendário)
├── TelaPadTarefas.kt  # Tasks com due_date, cartão por dia
└── TelaScans.kt       # Galeria relatórios + Termux launcher
```

## Licença

MIT — uso pessoal/estudo. Código público para portfólio.
