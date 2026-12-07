import { Link } from 'react-router'
import { rotaInicialPorPerfil, useAuth } from '../contexts/AuthContext.jsx'

export default function NaoEncontradoPage() {
  const { usuario } = useAuth()
  const destino = usuario ? rotaInicialPorPerfil(usuario.perfil) : '/entrar'

  return (
    <main style={{ padding: '48px 24px', maxWidth: '520px', margin: '0 auto' }}>
      <h1 style={{ fontSize: '22px', margin: '0 0 8px' }}>Página não encontrada</h1>
      <p style={{ color: 'var(--muted)', margin: '0 0 18px' }}>
        O endereço acessado não existe neste sistema acadêmico.
      </p>
      <Link
        to={destino}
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
        Voltar ao início
      </Link>
    </main>
  )
}
