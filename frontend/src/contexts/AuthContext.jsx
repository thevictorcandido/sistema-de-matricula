import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { aoExpirarSessao, api } from '../services/api.js'

const AuthContext = createContext(null)

export function rotaInicialPorPerfil(perfil) {
  if (perfil === 'ALUNO') return '/matricula'
  if (perfil === 'PROFESSOR') return '/professor/disciplinas'
  if (perfil === 'SECRETARIA') return '/secretaria/curriculo'
  return '/entrar'
}

export function rotaPertenceAoPerfil(caminho, perfil) {
  if (!caminho || caminho === '/' || caminho === '/entrar') return false
  if (perfil === 'ALUNO') {
    return caminho.startsWith('/matricula') || caminho.startsWith('/comprovante')
  }
  if (perfil === 'PROFESSOR') {
    return caminho.startsWith('/professor')
  }
  if (perfil === 'SECRETARIA') {
    return caminho.startsWith('/secretaria')
  }
  return false
}

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [avisoSessao, setAvisoSessao] = useState('')

  useEffect(() => {
    let ativo = true
    api
      .get('/api/auth/me')
      .then((dados) => {
        if (ativo) setUsuario(dados)
      })
      .catch(() => {
        if (ativo) setUsuario(null)
      })
      .finally(() => {
        if (ativo) setCarregando(false)
      })

    aoExpirarSessao(() => {
      setUsuario(null)
      setAvisoSessao('Sua sessão terminou. Entre de novo para continuar.')
    })

    return () => {
      ativo = false
      aoExpirarSessao(null)
    }
  }, [])

  const entrar = useCallback(async (login, senha) => {
    const dados = await api.post('/api/auth/login', { login, senha })
    setUsuario(dados)
    setAvisoSessao('')
    return dados
  }, [])

  const sair = useCallback(async () => {
    try {
      await api.post('/api/auth/logout')
    } finally {
      setUsuario(null)
    }
  }, [])

  const limparAvisoSessao = useCallback(() => setAvisoSessao(''), [])

  return (
    <AuthContext.Provider
      value={{ usuario, carregando, avisoSessao, entrar, sair, limparAvisoSessao }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) {
    throw new Error('useAuth deve ser usado dentro de AuthProvider')
  }
  return contexto
}
