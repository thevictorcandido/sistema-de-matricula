export class ErroApi extends Error {
  constructor(status, mensagem, campos = {}) {
    super(mensagem)
    this.name = 'ErroApi'
    this.status = status
    this.campos = campos ?? {}
  }
}

let ouvinteSessaoExpirada = null

export function aoExpirarSessao(callback) {
  ouvinteSessaoExpirada = callback
}

async function requisitar(caminho, opcoes = {}) {
  const cabecalhos = { ...(opcoes.headers ?? {}) }
  let corpo = opcoes.body
  if (corpo !== undefined && !(corpo instanceof FormData) && typeof corpo !== 'string') {
    cabecalhos['Content-Type'] = 'application/json'
    corpo = JSON.stringify(corpo)
  }

  const resposta = await fetch(caminho, {
    ...opcoes,
    headers: cabecalhos,
    body: corpo,
    credentials: 'same-origin',
  })

  if (resposta.status === 204) {
    return null
  }

  const texto = await resposta.text()
  let dados = null
  if (texto) {
    try {
      dados = JSON.parse(texto)
    } catch {
      dados = null
    }
  }

  if (!resposta.ok) {
    const ehRotaSessao = caminho === '/api/auth/login' || caminho === '/api/auth/me'
    if (resposta.status === 401 && !ehRotaSessao && ouvinteSessaoExpirada) {
      ouvinteSessaoExpirada()
    }
    const mensagem =
      dados?.mensagem ??
      (resposta.status >= 500
        ? 'Não foi possível comunicar com o servidor. Tente novamente.'
        : 'Não foi possível concluir a operação.')
    throw new ErroApi(resposta.status, mensagem, dados?.campos ?? {})
  }

  return dados
}

export const api = {
  get: (caminho) => requisitar(caminho, { method: 'GET' }),
  post: (caminho, body) => requisitar(caminho, { method: 'POST', body }),
  put: (caminho, body) => requisitar(caminho, { method: 'PUT', body }),
  delete: (caminho) => requisitar(caminho, { method: 'DELETE' }),
}
