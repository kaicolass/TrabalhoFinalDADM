const http = require('http');
const fs = require('fs');
const path = require('path');

const PORTA = process.env.PORT || 3000;
const ARQUIVO = path.join(__dirname, 'partidas.json');

function carregar() {
  if (!fs.existsSync(ARQUIVO)) return [];
  try {
    return JSON.parse(fs.readFileSync(ARQUIVO, 'utf8'));
  } catch (e) {
    return [];
  }
}

function salvar(partidas) {
  fs.writeFileSync(ARQUIVO, JSON.stringify(partidas, null, 2));
}

function responder(res, status, dados) {
  const corpo = JSON.stringify(dados);
  console.log(`  <- ${status} ${corpo}`);
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Access-Control-Allow-Origin': '*' });
  res.end(corpo);
}

function listar(req, res, url) {
  const ordem = url.searchParams.get('ordem') || 'recentes';
  const limite = Math.max(1, parseInt(url.searchParams.get('limite'), 10) || 10);
  const partidas = carregar();
  if (ordem === 'top') {
    partidas.sort((a, b) => b.pontuacao - a.pontuacao || a.id - b.id);
  } else {
    partidas.sort((a, b) => b.id - a.id);
  }
  responder(res, 200, partidas.slice(0, limite));
}

function registrar(req, res) {
  let corpo = '';
  req.on('data', (parte) => (corpo += parte));
  req.on('end', () => {
    console.log(`  -> ${corpo}`);
    let dados;
    try {
      dados = JSON.parse(corpo);
    } catch (e) {
      return responder(res, 400, { erro: 'JSON inválido' });
    }
    const { jogador, data, pontuacao, duracao, novoRecorde } = dados;
    if (typeof jogador !== 'string' || !jogador.trim() || typeof data !== 'string' ||
        !Number.isInteger(pontuacao) || !Number.isInteger(duracao) || typeof novoRecorde !== 'boolean') {
      return responder(res, 400, { erro: 'Campos obrigatórios: jogador, data, pontuacao, duracao, novoRecorde' });
    }
    const partidas = carregar();
    const id = partidas.reduce((maior, p) => Math.max(maior, p.id), 0) + 1;
    const partida = { id, jogador: jogador.trim(), data, pontuacao, duracao, novoRecorde, recebidoEm: new Date().toISOString() };
    partidas.push(partida);
    salvar(partidas);
    responder(res, 201, partida);
  });
}

const servidor = http.createServer((req, res) => {
  const url = new URL(req.url, `http://${req.headers.host}`);
  console.log(`${new Date().toLocaleString()} ${req.method} ${url.pathname}${url.search}`);
  if (url.pathname === '/partidas' && req.method === 'GET') return listar(req, res, url);
  if (url.pathname === '/partidas' && req.method === 'POST') return registrar(req, res);
  if (url.pathname === '/' && req.method === 'GET') return responder(res, 200, { servico: 'Cor Certa API', status: 'online' });
  responder(res, 404, { erro: 'Rota não encontrada' });
});

servidor.listen(PORTA, '0.0.0.0', () => {
  console.log(`WebService Cor Certa rodando em http://localhost:${PORTA}`);
});
