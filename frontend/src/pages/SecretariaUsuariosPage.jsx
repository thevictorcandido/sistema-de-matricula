import { useCallback, useEffect, useState } from 'react'
import painel from '../components/Painel.module.css'
import { api } from '../services/api.js'

export default function SecretariaUsuariosPage() {
  const [aba, setAba] = useState('ALUNOS')
  const [alunos, setAlunos] = useState([])
  const [professores, setProfessores] = useState([])
  const [cursos, setCursos] = useState([])
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const [modalAluno, setModalAluno] = useState(null)
  const [formAluno, setFormAluno] = useState({
    nome: '',
    email: '',
    login: '',
    senha: '',
    matricula: '',
    cursoId: '',
  })
  const [errosAluno, setErrosAluno] = useState({})

  const [modalProfessor, setModalProfessor] = useState(null)
  const [formProfessor, setFormProfessor] = useState({
    nome: '',
    email: '',
    login: '',
    senha: '',
    registroFuncional: '',
    titulacao: 'Doutor',
  })
  const [errosProfessor, setErrosProfessor] = useState({})

  const carregar = useCallback(async () => {
    setErro('')
    try {
      const [listaAlunos, listaProfessores, listaCursos] = await Promise.all([
        api.get('/api/usuarios/alunos'),
        api.get('/api/usuarios/professores'),
        api.get('/api/cursos'),
      ])
      setAlunos(listaAlunos)
      setProfessores(listaProfessores)
      setCursos(listaCursos)
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  async function salvarAluno(evento) {
    evento.preventDefault()
    setErrosAluno({})
    setErro('')
    try {
      if (modalAluno?.id) {
        await api.put(`/api/usuarios/alunos/${modalAluno.id}`, formAluno)
        setSucesso('Cadastro do aluno atualizado.')
      } else {
        await api.post('/api/usuarios/alunos', formAluno)
        setSucesso('Aluno cadastrado pela secretaria.')
      }
      setModalAluno(null)
      await carregar()
    } catch (e) {
      setErrosAluno(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  async function salvarProfessor(evento) {
    evento.preventDefault()
    setErrosProfessor({})
    setErro('')
    try {
      if (modalProfessor?.id) {
        await api.put(`/api/usuarios/professores/${modalProfessor.id}`, formProfessor)
        setSucesso('Cadastro do professor atualizado.')
      } else {
        await api.post('/api/usuarios/professores', formProfessor)
        setSucesso('Professor cadastrado pela secretaria.')
      }
      setModalProfessor(null)
      await carregar()
    } catch (e) {
      setErrosProfessor(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Professores e alunos</h1>
          <p className={painel.subtitulo}>
            A secretaria mantém as informações e credenciais de acesso do corpo docente e discente.
          </p>
        </div>
        <div className={painel.acoes}>
          <button
            type="button"
            className={painel.btn}
            onClick={() => {
              setFormProfessor({
                nome: '',
                email: '',
                login: '',
                senha: '',
                registroFuncional: '',
                titulacao: 'Doutor',
              })
              setErrosProfessor({})
              setModalProfessor({})
            }}
          >
            Cadastrar professor
          </button>
          <button
            type="button"
            className={`${painel.btn} ${painel.btnPrimario}`}
            onClick={() => {
              setFormAluno({
                nome: '',
                email: '',
                login: '',
                senha: '',
                matricula: '',
                cursoId: cursos[0]?.id ?? '',
              })
              setErrosAluno({})
              setModalAluno({})
            }}
          >
            Cadastrar aluno
          </button>
        </div>
      </div>

      {erro && (
        <div className={painel.alertaErro} role="alert">
          {erro}
        </div>
      )}
      {sucesso && (
        <div className={painel.alertaSucesso} role="status">
          {sucesso}
        </div>
      )}

      <div className={painel.abas} role="tablist">
        <button
          type="button"
          role="tab"
          aria-selected={aba === 'ALUNOS'}
          className={`${painel.aba} ${aba === 'ALUNOS' ? painel.abaAtiva : ''}`}
          onClick={() => setAba('ALUNOS')}
        >
          Alunos ({alunos.length})
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={aba === 'PROFESSORES'}
          className={`${painel.aba} ${aba === 'PROFESSORES' ? painel.abaAtiva : ''}`}
          onClick={() => setAba('PROFESSORES')}
        >
          Professores ({professores.length})
        </button>
      </div>

      {aba === 'ALUNOS' ? (
        <div className={painel.tabelaWrap}>
          <table className={painel.tabela}>
            <thead>
              <tr>
                <th>Matrícula</th>
                <th>Aluno</th>
                <th>Usuário</th>
                <th>Curso</th>
                <th>E-mail</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {alunos.map((a) => (
                <tr key={a.id}>
                  <td>
                    <span className={painel.codigoChip}>{a.matricula}</span>
                  </td>
                  <td>
                    <strong>{a.nome}</strong>
                  </td>
                  <td className="mono">{a.login}</td>
                  <td>{a.cursoNome}</td>
                  <td>{a.email}</td>
                  <td style={{ textAlign: 'right' }}>
                    <button
                      type="button"
                      className={painel.btn}
                      onClick={() => {
                        setFormAluno({
                          nome: a.nome,
                          email: a.email,
                          login: a.login,
                          senha: '',
                          matricula: a.matricula,
                          cursoId: a.cursoId,
                        })
                        setErrosAluno({})
                        setModalAluno(a)
                      }}
                    >
                      Editar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className={painel.tabelaWrap}>
          <table className={painel.tabela}>
            <thead>
              <tr>
                <th>Registro</th>
                <th>Professor</th>
                <th>Usuário</th>
                <th>Titulação</th>
                <th>E-mail</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {professores.map((p) => (
                <tr key={p.id}>
                  <td>
                    <span className={painel.codigoChip}>{p.registroFuncional}</span>
                  </td>
                  <td>
                    <strong>{p.nome}</strong>
                  </td>
                  <td className="mono">{p.login}</td>
                  <td>{p.titulacao}</td>
                  <td>{p.email}</td>
                  <td style={{ textAlign: 'right' }}>
                    <button
                      type="button"
                      className={painel.btn}
                      onClick={() => {
                        setFormProfessor({
                          nome: p.nome,
                          email: p.email,
                          login: p.login,
                          senha: '',
                          registroFuncional: p.registroFuncional,
                          titulacao: p.titulacao,
                        })
                        setErrosProfessor({})
                        setModalProfessor(p)
                      }}
                    >
                      Editar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modalAluno && (
        <div className={painel.modalOverlay} role="dialog" aria-modal="true" aria-label="Aluno">
          <div className={painel.modal}>
            <h2>{modalAluno.id ? 'Editar aluno' : 'Cadastrar aluno'}</h2>
            <form onSubmit={salvarAluno} className={painel.formGrid}>
              <div className={painel.campo}>
                <label htmlFor="aluno-nome">Nome completo</label>
                <input
                  id="aluno-nome"
                  className={painel.input}
                  value={formAluno.nome}
                  onChange={(e) => setFormAluno({ ...formAluno, nome: e.target.value })}
                  required
                />
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="aluno-matricula">Matrícula acadêmica</label>
                  <input
                    id="aluno-matricula"
                    className={painel.input}
                    value={formAluno.matricula}
                    onChange={(e) => setFormAluno({ ...formAluno, matricula: e.target.value })}
                    required
                  />
                  {errosAluno.matricula && (
                    <span className={painel.erroCampo}>{errosAluno.matricula}</span>
                  )}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="aluno-curso">Curso</label>
                  <select
                    id="aluno-curso"
                    className={painel.select}
                    value={formAluno.cursoId}
                    onChange={(e) => setFormAluno({ ...formAluno, cursoId: e.target.value })}
                    required
                  >
                    {cursos.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.codigo} · {c.nome}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
              <div className={painel.campo}>
                <label htmlFor="aluno-email">E-mail institucional</label>
                <input
                  id="aluno-email"
                  type="email"
                  className={painel.input}
                  value={formAluno.email}
                  onChange={(e) => setFormAluno({ ...formAluno, email: e.target.value })}
                  required
                />
                {errosAluno.email && <span className={painel.erroCampo}>{errosAluno.email}</span>}
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="aluno-login">Usuário de login</label>
                  <input
                    id="aluno-login"
                    className={painel.input}
                    value={formAluno.login}
                    onChange={(e) => setFormAluno({ ...formAluno, login: e.target.value })}
                    required
                  />
                  {errosAluno.login && <span className={painel.erroCampo}>{errosAluno.login}</span>}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="aluno-senha">
                    {modalAluno.id ? 'Nova senha (opcional)' : 'Senha inicial'}
                  </label>
                  <input
                    id="aluno-senha"
                    type="password"
                    className={painel.input}
                    value={formAluno.senha}
                    onChange={(e) => setFormAluno({ ...formAluno, senha: e.target.value })}
                    required={!modalAluno.id}
                  />
                  {errosAluno.senha && <span className={painel.erroCampo}>{errosAluno.senha}</span>}
                </div>
              </div>
              <div className={painel.modalRodape}>
                <button type="button" className={painel.btn} onClick={() => setModalAluno(null)}>
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Salvar aluno
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {modalProfessor && (
        <div className={painel.modalOverlay} role="dialog" aria-modal="true" aria-label="Professor">
          <div className={painel.modal}>
            <h2>{modalProfessor.id ? 'Editar professor' : 'Cadastrar professor'}</h2>
            <form onSubmit={salvarProfessor} className={painel.formGrid}>
              <div className={painel.campo}>
                <label htmlFor="prof-nome">Nome completo</label>
                <input
                  id="prof-nome"
                  className={painel.input}
                  value={formProfessor.nome}
                  onChange={(e) => setFormProfessor({ ...formProfessor, nome: e.target.value })}
                  required
                />
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="prof-registro">Registro funcional</label>
                  <input
                    id="prof-registro"
                    className={painel.input}
                    placeholder="Ex.: DOC-1250"
                    value={formProfessor.registroFuncional}
                    onChange={(e) =>
                      setFormProfessor({ ...formProfessor, registroFuncional: e.target.value })
                    }
                    required
                  />
                  {errosProfessor.registroFuncional && (
                    <span className={painel.erroCampo}>{errosProfessor.registroFuncional}</span>
                  )}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="prof-titulacao">Titulação</label>
                  <input
                    id="prof-titulacao"
                    className={painel.input}
                    value={formProfessor.titulacao}
                    onChange={(e) =>
                      setFormProfessor({ ...formProfessor, titulacao: e.target.value })
                    }
                    required
                  />
                </div>
              </div>
              <div className={painel.campo}>
                <label htmlFor="prof-email">E-mail institucional</label>
                <input
                  id="prof-email"
                  type="email"
                  className={painel.input}
                  value={formProfessor.email}
                  onChange={(e) => setFormProfessor({ ...formProfessor, email: e.target.value })}
                  required
                />
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="prof-login">Usuário de login</label>
                  <input
                    id="prof-login"
                    className={painel.input}
                    value={formProfessor.login}
                    onChange={(e) => setFormProfessor({ ...formProfessor, login: e.target.value })}
                    required
                  />
                  {errosProfessor.login && (
                    <span className={painel.erroCampo}>{errosProfessor.login}</span>
                  )}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="prof-senha">
                    {modalProfessor.id ? 'Nova senha (opcional)' : 'Senha inicial'}
                  </label>
                  <input
                    id="prof-senha"
                    type="password"
                    className={painel.input}
                    value={formProfessor.senha}
                    onChange={(e) => setFormProfessor({ ...formProfessor, senha: e.target.value })}
                    required={!modalProfessor.id}
                  />
                  {errosProfessor.senha && (
                    <span className={painel.erroCampo}>{errosProfessor.senha}</span>
                  )}
                </div>
              </div>
              <div className={painel.modalRodape}>
                <button
                  type="button"
                  className={painel.btn}
                  onClick={() => setModalProfessor(null)}
                >
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Salvar professor
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </section>
  )
}
