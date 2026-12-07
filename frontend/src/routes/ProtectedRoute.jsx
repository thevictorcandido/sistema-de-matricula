import { Link, Navigate, useLocation } from 'react-router'
import { rotaInicialPorPerfil, useAuth } from '../contexts/AuthContext.jsx'

export default function ProtectedRoute({ perfisPermitidos, children }) {
  const { usuario, carregando } = useAuth()
  const localizacao = useLocation()

  if (carregando) {
    return (
      <div style={{ padding: '32px', color: 'var(--muted)' }} aria-live="polite">
        Carregando sessão acadêmica...
      </div>
    )
  }

  if (!usuario) {
    return <Navigate to="/entrar" replace state={{ origem: localizacao.pathname }} />
  }

  if (perfisPermitidos && !perfisPermitidos.includes(usuario.perfil)) {
    return (
      <section style={{ padding: '24px 0' }}>
        <h1 style={{ fontSize: '22px', margin: '0 0 8px' }}>Você não tem acesso a esta página</h1>
        <p style={{ color: 'var(--muted)', margin: '0 0 16px' }}>
          Esta área é restrita a outro perfil acadêmico.
        </p>
        <Link
          to={rotaInicialPorPerfil(usuario.perfil)}
          style={{
            display: 'inline-flex',
            alignItems: 'center',
            height: 'var(--btn-height)',
            padding: '0 14px',
            borderRadius: '6px',
            background: 'var(--accent)',
            color: '#ffffff',
            textDecoration: 'none',
            fontWeight: 500,
          }}
        >
          Voltar para minha área
        </Link>
      </section>
    )
  }

  return children
}
