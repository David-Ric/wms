const http = require('http')
const fs = require('fs')
const path = require('path')
const sql = require('mssql')
const net = require('net')

const host = process.env.SANKHYA_HOST || '10.0.0.254'
const instance = process.env.SANKHYA_INSTANCE || 'SQLSERVER2014'
const portStr = process.env.SANKHYA_PORT || ''
const database = process.env.SANKHYA_DB || 'SANKHYA_PROD'
const user = process.env.SANKHYA_USER || 'sankhya'
const password = process.env.SANKHYA_PASS || ''
const printerEnv = process.env.PRINTER_SHARED || ''
const printerTcpEnv = process.env.PRINTER_TCP || ''
const autoMs = Number(process.env.AUTO_MS || '0')
let printerPathOverride = ''
let printerTcpOverride = ''

let poolPromise

function ensurePool() {
  if (!poolPromise) {
    if (!password) {
      return Promise.reject(new Error('Senha não configurada. Defina SANKHYA_PASS.'))
    }
    const config = {
      server: host,
      database,
      user,
      password,
      options: {
        encrypt: false,
        trustServerCertificate: true
      }
    }
    if (portStr) {
      const portNum = Number(portStr)
      if (!Number.isNaN(portNum) && portNum > 0) {
        config.port = portNum
      } else {
        config.options.instanceName = instance
      }
    } else {
      config.options.instanceName = instance
    }
    poolPromise = new sql.ConnectionPool(config).connect()
  }
  return poolPromise
}

function sendJson(res, status, obj) {
  const body = JSON.stringify(obj)
  res.writeHead(status, {
    'Content-Type': 'application/json',
    'Content-Length': Buffer.byteLength(body),
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Content-Type',
    'Access-Control-Allow-Methods': 'GET,POST,OPTIONS'
  })
  res.end(body)
}

function serveIndex(res) {
  const p = path.join(__dirname, 'public', 'index.html')
  fs.readFile(p, (err, data) => {
    if (err) {
      res.writeHead(404, { 'Access-Control-Allow-Origin': '*' })
      res.end('Arquivo não encontrado')
      return
    }
    res.writeHead(200, { 'Content-Type': 'text/html', 'Access-Control-Allow-Origin': '*' })
    res.end(data)
  })
}

function serveLogo(res) {
  const p = path.join(__dirname, 'logo-light.png')
  fs.readFile(p, (err, data) => {
    if (err) {
      res.writeHead(404, { 'Access-Control-Allow-Origin': '*' })
      res.end('Arquivo não encontrado')
      return
    }
    res.writeHead(200, { 'Content-Type': 'image/png', 'Access-Control-Allow-Origin': '*' })
    res.end(data)
  })
}

function getPrinterConfig() {
  return {
    path: printerPathOverride || printerEnv,
    tcp: printerTcpOverride || printerTcpEnv
  }
}

function sendZpl(zpl) {
  const cfg = getPrinterConfig()
  if (cfg.tcp) {
    const [host, portStr] = cfg.tcp.includes(':') ? cfg.tcp.split(':') : [cfg.tcp, '9100']
    const port = Number(portStr || '9100')
    return new Promise((resolve, reject) => {
      const socket = new net.Socket()
      socket.connect(port, host, () => {
        socket.write(zpl)
        socket.end()
      })
      socket.on('error', reject)
      socket.on('close', resolve)
    })
  }
  if (cfg.path) {
    return new Promise((resolve, reject) => {
      const stream = fs.createWriteStream(cfg.path)
      stream.on('error', reject)
      stream.on('finish', resolve)
      stream.end(zpl)
    })
  }
  return Promise.reject(new Error('Impressora não configurada'))
}

async function handleInsert(res) {
  try {
    const pool = await ensurePool()
    const request = pool.request()
    request.input('CODPROD', sql.Int, 1203768)
    request.input('QUANT', sql.Int, 29)
    request.input('CODBARRA', sql.VarChar(50), 'PL1203768')
    request.input('IMPRESSO', sql.VarChar(1), 'N')
    request.input('CONTROLE', sql.VarChar(20), '000000')
    const query = 'INSERT INTO AD_TGWRPLCOM (CODPROD, QUANT, CODBARRA, IMPRESSO, CONTROLE) VALUES (@CODPROD, @QUANT, @CODBARRA, @IMPRESSO, @CONTROLE)'
    await request.query(query)
    sendJson(res, 200, { ok: true })
  } catch (e) {
    sendJson(res, 500, { ok: false, erro: e.message })
  }
}

async function handleList(res) {
  try {
    const pool = await ensurePool()
    const r = await pool.request().query("SELECT TOP 100 CODPROD, QUANT, CODBARRA, CONTROLE FROM AD_TGWRPLCOM WHERE IMPRESSO = 'N' ORDER BY CODPROD")
    sendJson(res, 200, { ok: true, itens: r.recordset || [] })
  } catch (e) {
    sendJson(res, 500, { ok: false, erro: e.message })
  }
}

async function handleList(res) {
  try {
    const pool = await ensurePool()
    const r = await pool.request().query("SELECT TOP 100 CODPROD, QUANT, CODBARRA, CONTROLE FROM AD_TGWRPLCOM WHERE IMPRESSO = 'N' ORDER BY CODPROD")
    sendJson(res, 200, { ok: true, itens: r.recordset || [] })
  } catch (e) {
    sendJson(res, 500, { ok: false, erro: e.message })
  }
}

function handleConfig(res) {
  const cfg = getPrinterConfig()
  sendJson(res, 200, { ok: true, config: cfg })
}

function handleSetPrinter(req, res) {
  const url = new URL(req.url, 'http://localhost')
  const pathParam = url.searchParams.get('path') || ''
  const tcpParam = url.searchParams.get('tcp') || ''
  if (pathParam) printerPathOverride = pathParam
  if (tcpParam) printerTcpOverride = tcpParam
  sendJson(res, 200, { ok: true, config: getPrinterConfig() })
}

async function printOnce() {
  const pool = await ensurePool()
  const sel = await pool.request().query("SELECT TOP 1 CODPROD, CODBARRA, QUANT, CONTROLE FROM AD_TGWRPLCOM WHERE IMPRESSO = 'N'")
  if (!sel.recordset || sel.recordset.length === 0) {
    return { ok: true, mensagem: 'Nenhum registro pendente' }
  }
  const row = sel.recordset[0]
  const zpl = [
    '^XA',
    '^CF0,100',
    `^FO060,30^FDCod: ${row.CODBARRA}^FS`,
    '^CF0,60',
    `^FO060,160^FDQuant.: ${row.QUANT}^FS`,
    '^CF0,55',
    `^FO060,250^FDLote: ${row.CONTROLE}^FS`,
    '^BY4,2,130',
    `^FO150,350^BC^FD${row.CODPROD}^FS`,
    '^XZ'
  ].join('')
  await sendZpl(zpl)
  const upd = "UPDATE AD_TGWRPLCOM SET IMPRESSO = 'S' WHERE CODPROD = @CODPROD AND CODBARRA = @CODBARRA AND CONTROLE = @CONTROLE"
  const req = pool.request()
  req.input('CODPROD', sql.Int, row.CODPROD)
  req.input('CODBARRA', sql.VarChar(50), row.CODBARRA)
  req.input('CONTROLE', sql.VarChar(20), row.CONTROLE)
  await req.query(upd)
  return { ok: true }
}

async function handlePrint(res) {
  try {
    const result = await printOnce()
    sendJson(res, result.ok ? 200 : 400, result)
  } catch (e) {
    sendJson(res, 500, { ok: false, erro: e.message })
  }
}

let autoTimer = null
function startAuto() {
  if (autoTimer) return
  autoTimer = setInterval(() => {
    printOnce().catch(() => {})
  }, 10000)
}
function stopAuto() {
  if (autoTimer) {
    clearInterval(autoTimer)
    autoTimer = null
  }
}

const server = http.createServer((req, res) => {
  if (req.method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Headers': 'Content-Type',
      'Access-Control-Allow-Methods': 'GET,POST,OPTIONS'
    })
    res.end()
    return
  }
  if (req.method === 'GET' && (req.url === '/' || req.url === '/index.html')) {
    serveIndex(res)
    return
  }
  if (req.method === 'GET' && req.url === '/logo.png') {
    serveLogo(res)
    return
  }
  if (req.method === 'GET' && req.url === '/pendentes') {
    handleList(res)
    return
  }
  if (req.method === 'POST' && req.url === '/insert') {
    handleInsert(res)
    return
  }
  if (req.method === 'POST' && req.url === '/print') {
    handlePrint(res)
    return
  }
  if (req.method === 'POST' && req.url === '/auto/start') {
    startAuto()
    sendJson(res, 200, { ok: true })
    return
  }
  if (req.method === 'POST' && req.url === '/auto/stop') {
    stopAuto()
    sendJson(res, 200, { ok: true })
    return
  }
  res.writeHead(404)
  res.end('Rota não encontrada')
})

const port = process.env.PORT ? Number(process.env.PORT) : 0
server.listen(port, () => {
  const addr = server.address()
  const actualPort = typeof addr === 'string' ? addr : addr.port
  console.log('Servidor ouvindo em http://localhost:' + actualPort)
  if (autoMs > 0) {
    autoTimer = setInterval(() => {
      printOnce().catch(() => {})
    }, autoMs)
  }
})

