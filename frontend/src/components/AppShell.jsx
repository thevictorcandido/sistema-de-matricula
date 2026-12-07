import {
  BookOpen,
  CalendarRange,
  FileText,
  GraduationCap,
  LogOut,
  Menu,
  ReceiptText,
  Users,
  X,
} from 'lucide-react'
import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router'
import { useAuth } from '../contexts/AuthContext.jsx'
import styles from './AppShell.module.css'

const ITENS_POR_PERFIL = {
  ALUNO: [
    { para: '/matricula', rotulo: 'Matrícula do semestre', icone: CalendarRange },
    { para: '/comprovante', rotulo: 'Comprovante e cobranças', icone: FileText },
  ],
  PROFESSOR: [{ para: '/professor/disciplinas', rotulo: 'Minhas disciplinas', icone: BookOpen }],
  SECRETARIA: [
    { para: '/secretaria/curriculo', rotulo: 'Currículo e período', icone: CalendarRange },
    { para: '/secretaria/cursos', rotulo: 'Cursos e disciplinas', icone: GraduationCap },
    { para: '/secretaria/usuarios', rotulo: 'Professores e alunos', icone: Users },
    { para: '/secretaria/cobrancas', rotulo: 'Cobranças notificadas', icone: ReceiptText },
  ],
}

const ROTULO_PERFIL = {
  ALUNO: 'Portal do Aluno',
  PROFESSOR: 'Portal Docente',
  SECRETARIA: 'Secretaria Acadêmica',
}

export default function AppShell() {
  const { usuario, sair } = useAuth()
  const navegar = useNavigate()
  const [menuAberto, setMenuAberto] = useState(false)

  if (!usuario) return null

  const itens = ITENS_POR_PERFIL[usuario.perfil] ?? []

  async function handleSair() {
    await sair()
    navegar('/entrar', { replace: true })
  }

  const subtituloContexto =
    usuario.perfil === 'ALUNO'
      ? (usuario.cursoNome ?? 'Graduação')
      : usuario.perfil === 'PROFESSOR'
        ? (usuario.titulacao ?? 'Corpo Docente')
        : (usuario.setor ?? 'Gestão Acadêmica')

  const identificador = usuario.matricula ?? usuario.registroFuncional ?? usuario.login

  return (
    <div className={styles.app}>
      {menuAberto && (
        <button
          type="button"
          className={styles.backdrop}
          aria-label="Fechar menu lateral"
          onClick={() => setMenuAberto(false)}
        />
      )}

      <aside className={`${styles.side} ${menuAberto ? styles.sideAberta : ''}`}>
        <div className={styles.brand}>
          <span className={styles.brandMark}>SM</span>
          <span>Sistema de Matrículas</span>
        </div>

        <div className={styles.contextBox}>
          <span>{ROTULO_PERFIL[usuario.perfil]}</span>
          <strong>{subtituloContexto}</strong>
        </div>

        <nav className={styles.nav} aria-label="Navegação principal">
          {itens.map((item) => {
            const Icone = item.icone
            return (
              <NavLink
                key={item.para}
                to={item.para}
                onClick={() => setMenuAberto(false)}
                className={({ isActive }) =>
                  `${styles.navLink} ${isActive ? styles.navLinkAtivo : ''}`
                }
              >
                <Icone size={16} strokeWidth={1.75} aria-hidden="true" />
                <span>{item.rotulo}</span>
              </NavLink>
            )
          })}
        </nav>

        <div className={styles.footerUser}>
          <div>
            <div className={styles.userName}>{usuario.nome}</div>
            <div className={styles.userMeta}>
              <span className="mono">{identificador}</span>
            </div>
          </div>
          <button type="button" className={styles.logoutBtn} onClick={handleSair}>
            <LogOut size={15} strokeWidth={1.75} aria-hidden="true" />
            <span>Sair</span>
          </button>
        </div>
      </aside>

      <header className={styles.top}>
        <button
          type="button"
          className={styles.menuToggle}
          aria-label={menuAberto ? 'Fechar menu' : 'Abrir menu'}
          onClick={() => setMenuAberto((aberto) => !aberto)}
        >
          {menuAberto ? <X size={18} /> : <Menu size={18} />}
        </button>

        <span className={styles.rolePill}>{ROTULO_PERFIL[usuario.perfil]}</span>
      </header>

      <main className={styles.sheet}>
        <Outlet />
      </main>
    </div>
  )
}
