# Cor Certa

Jogo Android (Java + XML) de reflexo e atenção. Aparece o nome de uma cor pintado com outra cor, e você precisa decidir rápido qual botão tocar.

## Regras do jogo

- A cada rodada aparece uma palavra (ex.: **AZUL**) escrita com uma cor de tinta (ex.: vermelho).
- A instrução diz o que fazer:
  - **Toque na COR da tinta**: toque no botão da cor em que a palavra está pintada.
  - **Toque no que a PALAVRA diz**: toque no botão da cor que a palavra significa.
- Acerto: **+10 pontos**, mais um bônus de sequência (+2 por acerto seguido, até +10).
- Erro: **−5 pontos** e **−2 segundos** no relógio. A sequência volta a zero.
- A partida termina quando o tempo acaba.

| Dificuldade | Tempo | Cores | Instruções | Botões |
|---|---|---|---|---|
| Fácil | 45s | 4 | só COR | fixos |
| Normal | 30s | 4 | COR ou PALAVRA | fixos |
| Difícil | 30s | 6 | COR ou PALAVRA | embaralhados a cada rodada |

## Funcionalidades

- **Tela inicial**: nome e identidade visual, recorde, apelido do jogador, escolha da dificuldade e botões para jogar e abrir o histórico.
- **Partida**: pontuação e tempo atualizados em tempo real, barra de tempo, sequência de acertos e feedback visual (tela pisca em verde ou vermelho, palavra treme no erro, texto flutuante com os pontos).
- **Fim de partida**: `AlertDialog` com pontuação, acertos, erros e melhor sequência, com as opções *Jogar novamente* e *Tela inicial*.
- **Desistência**: botão *Desistir* (ou o botão voltar) abre um `AlertDialog` de confirmação e pausa o tempo.
- **Recorde local**: guardado com `SharedPreferences` (classe `RecordeStore`) e mantido depois que o app é fechado. O apelido e a dificuldade também ficam salvos.
- **Histórico de Jogadas**: `RecyclerView` com as **10 partidas mais recentes** e o **Top 10**, ambos vindos do WebService. As três maiores pontuações da lista aparecem destacadas em ouro, prata e bronze. A tela avisa quando não há registros ou quando a consulta falha, com o botão *Tentar novamente*.
- **Modo offline**: sem conexão, o jogo continua funcionando e o recorde local é preservado.

## WebService

A pasta `servidor/` traz uma API REST em Node.js, sem dependências externas, que guarda as partidas em `servidor/partidas.json`.

### Endpoints

**POST /partidas**: registra uma partida.

```json
{
  "jogador": "Kaique",
  "data": "11/12/2026 14:30",
  "pontuacao": 184,
  "duracao": 30,
  "novoRecorde": true
}
```

Resposta `201`:

```json
{ "id": 1, "jogador": "Kaique", "data": "11/12/2026 14:30", "pontuacao": 184, "duracao": 30, "novoRecorde": true, "recebidoEm": "2026-12-11T17:30:00.000Z" }
```

**GET /partidas?ordem=recentes&limite=10**: as últimas partidas registradas.

**GET /partidas?ordem=top&limite=10**: as maiores pontuações.

As duas consultas devolvem um array JSON de partidas.

### Onde ver as chamadas HTTP

- No app, a classe `ApiClient` usa `HttpURLConnection` e registra no **Logcat**, com a tag `WebService`, cada requisição (método, URL e JSON enviado) e cada resposta (status e JSON recebido).
- No terminal do servidor aparecem as requisições recebidas, o JSON de entrada (`->`) e o de saída (`<-`).

## Como executar

1. Inicie o WebService (requer Node.js 18+):
   ```bash
   cd servidor
   node server.js
   ```
   Ele sobe em `http://localhost:3000`.
2. Abra a pasta raiz do projeto no Android Studio e rode o app em um emulador.
   O app acessa `http://10.0.2.2:3000`, que no emulador aponta para o `localhost` do computador.
3. Para usar um celular físico na mesma rede, troque `api_base_url` em `app/src/main/res/values/strings.xml` pelo IP do computador (ex.: `http://192.168.0.10:3000`).

## Estrutura

```
app/src/main/java/br/edu/pucgoias/corcerta/
  MainActivity.java      tela inicial
  GameActivity.java      mecânica do jogo, tempo, pontuação e alertas
  HistoryActivity.java   histórico com RecyclerView
  PartidaAdapter.java    adapter da lista com destaque do pódio
  ApiClient.java         chamadas HTTP POST/GET em JSON
  Partida.java           modelo e conversão JSON
  RecordeStore.java      SharedPreferences
  Ui.java                ajuste de margens das barras do sistema
servidor/
  server.js              WebService REST
```
