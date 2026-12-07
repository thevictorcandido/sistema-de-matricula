import { Navigate, Route, Routes } from 'react-router'
import AppShell from './components/AppShell.jsx'
import { AuthProvider, rotaInicialPorPerfil, useAuth } from './contexts/AuthContext.jsx'
import EntrarPage from './pages/EntrarPage.jsx'
import NaoEncontradoPage from './pages/NaoEncontradoPage.jsx'
import SecretariaCurriculoPage from './pages/SecretariaCurriculoPage.jsx'
import SecretariaCursosPage from './pages/SecretariaCursosPage.jsx'
import SecretariaUsuariosPage from './pages/SecretariaUsuariosPage.jsx'
import ProtectedRoute from './routes/ProtectedRoute.jsx'

function RedirecionamentoInicial() {
  const { usuario, carregando } = useAuth()
  if (carregando) return null
  if (!usuario) return <Navigate to="/entrar" replace />
  return <Navigate to={rotaInicialPorPerfil(usuario.perfil)} replace />
}

function AreaEmConstrucao({ titulo }) {
  return (
    <section>
      <h1 style={{ margin: '0 0 6px', fontSize: '22px' }}>{titulo}</h1>
      <p style={{ margin: 0, color: 'var(--muted)' }}>Módulo autenticado carregado.</p>
    </section>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/" element={<RedirecionamentoInicial />} />
        <Route path="/entrar" element={<EntrarPage />} />

        <Route
          element={
            <ProtectedRoute>
              <AppShell />
            </ProtectedRoute>
          }
        >
          <Route
            path="/matricula"
            element={
              <ProtectedRoute perfisPermitidos={['ALUNO']}>
                <AreaEmConstrucao titulo="Matrícula do semestre" />
              </ProtectedRoute>
            }
          />
          <Route
            path="/comprovante"
            element={
              <ProtectedRoute perfisPermitidos={['ALUNO']}>
                <AreaEmConstrucao titulo="Comprovante e cobranças" />
              </ProtectedRoute>
            }
          />
          <Route
            path="/professor/disciplinas"
            element={
              <ProtectedRoute perfisPermitidos={['PROFESSOR']}>
                <AreaEmConstrucao titulo="Minhas disciplinas" />
              </ProtectedRoute>
            }
          />
          <Route
            path="/secretaria/curriculo"
            element={
              <ProtectedRoute perfisPermitidos={['SECRETARIA']}>
                <SecretariaCurriculoPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/secretaria/cursos"
            element={
              <ProtectedRoute perfisPermitidos={['SECRETARIA']}>
                <SecretariaCursosPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/secretaria/usuarios"
            element={
              <ProtectedRoute perfisPermitidos={['SECRETARIA']}>
                <SecretariaUsuariosPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/secretaria/cobrancas"
            element={
              <ProtectedRoute perfisPermitidos={['SECRETARIA']}>
                <AreaEmConstrucao titulo="Cobranças notificadas" />
              </ProtectedRoute>
            }
          />
        </Route>

        <Route path="*" element={<NaoEncontradoPage />} />
      </Routes>
    </AuthProvider>
  )
}
