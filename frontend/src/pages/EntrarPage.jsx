import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router'
import { rotaInicialPorPerfil, rotaPertenceAoPerfil, useAuth } from '../contexts/AuthContext.jsx'
import styles from './EntrarPage.module.css'

export default function EntrarPage() {
  const { usuario, entrar, avisoSessao, limparAvisoSessao } = useAuth()
  const navegar = useNavigate()
  const localizacao = useLocation()

  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erroGeral, setErroGeral] = useState('')
  const [errosCampos, setErrosCampos] = useState({})
  const [enviando, setEnviando] = useState(false)

  if (usuario) {
    return <Navigate to={rotaInicialPorPerfil(usuario.perfil)} replace />
  }

  async function handleSubmit(evento) {
    evento.preventDefault()
    setErroGeral('')
    setErrosCampos({})
    limparAvisoSessao()

    const novosErros = {}
    if (!login.trim()) novosErros.login = 'Informe o usuário.'
    if (!senha) novosErros.senha = 'Informe a senha.'
    if (Object.keys(novosErros).length > 0) {
      setErrosCampos(novosErros)
      return
    }

    setEnviando(true)
    try {
      const autenticado = await entrar(login.trim(), senha)
      const origem = localizacao.state?.origem
      const destino = rotaPertenceAoPerfil(origem, autenticado.perfil)
        ? origem
        : rotaInicialPorPerfil(autenticado.perfil)
      navegar(destino, { replace: true })
    } catch (erro) {
      if (erro.campos && Object.keys(erro.campos).length > 0) {
        setErrosCampos(erro.campos)
      }
      setErroGeral(erro.message || 'Usuário ou senha incorretos.')
    } finally {
      setEnviando(false)
    }
  }

  function preencherContaDemo(usuarioDemo) {
    setLogin(usuarioDemo)
    setSenha('senha123')
    setErroGeral('')
    setErrosCampos({})
  }

  return (
    <div className={styles.wrapper}>
      <main className={styles.card}>
        <div className={styles.brand}>
          <span className={styles.brandMark}>SM</span>
          <span>Sistema de Matrículas</span>
        </div>

        <h1 className={styles.titulo}>Entrar</h1>
        <p className={styles.subtitulo}>
          Informe seu usuário e senha acadêmicos para acessar o sistema.
        </p>

        {avisoSessao && (
          <div className={styles.aviso} role="status">
            {avisoSessao}
          </div>
        )}

        {erroGeral && (
          <div className={styles.erroGeral} role="alert">
            {erroGeral}
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate>
          <div className={styles.campo}>
            <label htmlFor="campo-login">Usuário</label>
            <input
              id="campo-login"
              name="login"
              type="text"
              autoComplete="username"
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              aria-invalid={Boolean(errosCampos.login)}
              aria-describedby={errosCampos.login ? 'erro-login' : undefined}
            />
            {errosCampos.login && (
              <span id="erro-login" className={styles.erroCampo}>
                {errosCampos.login}
              </span>
            )}
          </div>

          <div className={styles.campo}>
            <label htmlFor="campo-senha">Senha</label>
            <input
              id="campo-senha"
              name="senha"
              type="password"
              autoComplete="current-password"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              aria-invalid={Boolean(errosCampos.senha)}
              aria-describedby={errosCampos.senha ? 'erro-senha' : undefined}
            />
            {errosCampos.senha && (
              <span id="erro-senha" className={styles.erroCampo}>
                {errosCampos.senha}
              </span>
            )}
          </div>

          <button type="submit" className={styles.botaoEntrar} disabled={enviando}>
            {enviando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <div className={styles.demoBox}>
          <span className={styles.demoTitulo}>Acesso rápido de demonstração (senha123)</span>
          <div className={styles.demoBotoes}>
            <button
              type="button"
              className={styles.demoChip}
              onClick={() => preencherContaDemo('lucas')}
            >
              Aluno (<span className="mono">lucas</span>)
            </button>
            <button
              type="button"
              className={styles.demoChip}
              onClick={() => preencherContaDemo('aramuni')}
            >
              Professor (<span className="mono">aramuni</span>)
            </button>
            <button
              type="button"
              className={styles.demoChip}
              onClick={() => preencherContaDemo('secretaria')}
            >
              Secretaria (<span className="mono">secretaria</span>)
            </button>
          </div>
        </div>
      </main>
    </div>
  )
}
