import { useCallback, useEffect, useState } from 'react'
import painel from '../components/Painel.module.css'
import { api } from '../services/api.js'
import { formatarMoeda } from '../utils/formatadores.js'

export default function SecretariaCursosPage() {
  const [aba, setAba] = useState('DISCIPLINAS')
  const [cursos, setCursos] = useState([])
  const [disciplinas, setDisciplinas] = useState([])
  const [filtroCursoId, setFiltroCursoId] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const [modalCurso, setModalCurso] = useState(null)
  const [formCurso, setFormCurso] = useState({ codigo: '', nome: '', creditosTotais: 240 })
  const [errosCurso, setErrosCurso] = useState({})

  const [modalDisciplina, setModalDisciplina] = useState(null)
  const [formDisciplina, setFormDisciplina] = useState({
    codigo: '',
    nome: '',
    creditos: 4,
    valorMatricula: '540.00',
    cursoId: '',
  })
  const [errosDisciplina, setErrosDisciplina] = useState({})

  const carregarTudo = useCallback(async () => {
    setErro('')
    try {
      const [listaCursos, listaDisciplinas] = await Promise.all([
        api.get('/api/cursos'),
        api.get('/api/disciplinas'),
      ])
      setCursos(listaCursos)
      setDisciplinas(listaDisciplinas)
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregarTudo()
  }, [carregarTudo])

  async function salvarCurso(evento) {
    evento.preventDefault()
    setErrosCurso({})
    setErro('')
    try {
      const payload = {
        codigo: formCurso.codigo,
        nome: formCurso.nome,
        creditosTotais: Number(formCurso.creditosTotais),
      }
      if (modalCurso?.id) {
        await api.put(`/api/cursos/${modalCurso.id}`, payload)
        setSucesso('Curso atualizado.')
      } else {
        await api.post('/api/cursos', payload)
        setSucesso('Curso cadastrado.')
      }
      setModalCurso(null)
      await carregarTudo()
    } catch (e) {
      setErrosCurso(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  async function excluirCurso(id) {
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/api/cursos/${id}`)
      setSucesso('Curso excluído.')
      await carregarTudo()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function salvarDisciplina(evento) {
    evento.preventDefault()
    setErrosDisciplina({})
    setErro('')
    try {
      const payload = {
        codigo: formDisciplina.codigo,
        nome: formDisciplina.nome,
        creditos: Number(formDisciplina.creditos),
        valorMatricula: Number(formDisciplina.valorMatricula),
        cursoId: formDisciplina.cursoId,
        ativaCatalogo: true,
      }
      if (modalDisciplina?.id) {
        await api.put(`/api/disciplinas/${modalDisciplina.id}`, payload)
        setSucesso('Disciplina atualizada.')
      } else {
        await api.post('/api/disciplinas', payload)
        setSucesso('Disciplina cadastrada.')
      }
      setModalDisciplina(null)
      await carregarTudo()
    } catch (e) {
      setErrosDisciplina(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  async function excluirDisciplina(id) {
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/api/disciplinas/${id}`)
      setSucesso('Disciplina excluída.')
      await carregarTudo()
    } catch (e) {
      setErro(e.message)
    }
  }

  const disciplinasVisiveis = filtroCursoId
    ? disciplinas.filter((d) => d.cursoId === filtroCursoId)
    : disciplinas

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Cursos e disciplinas</h1>
          <p className={painel.subtitulo}>
            Cada curso possui nome, créditos exigidos e um conjunto de disciplinas para compor o
            currículo semestral.
          </p>
        </div>
        <div className={painel.acoes}>
          <button
            type="button"
            className={painel.btn}
            onClick={() => {
              setFormCurso({ codigo: '', nome: '', creditosTotais: 240 })
              setErrosCurso({})
              setModalCurso({})
            }}
          >
            Novo curso
          </button>
          <button
            type="button"
            className={`${painel.btn} ${painel.btnPrimario}`}
            onClick={() => {
              setFormDisciplina({
                codigo: '',
                nome: '',
                creditos: 4,
                valorMatricula: '540.00',
                cursoId: cursos[0]?.id ?? '',
              })
              setErrosDisciplina({})
              setModalDisciplina({})
            }}
          >
            Nova disciplina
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
          aria-selected={aba === 'DISCIPLINAS'}
          className={`${painel.aba} ${aba === 'DISCIPLINAS' ? painel.abaAtiva : ''}`}
          onClick={() => setAba('DISCIPLINAS')}
        >
          Disciplinas ({disciplinas.length})
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={aba === 'CURSOS'}
          className={`${painel.aba} ${aba === 'CURSOS' ? painel.abaAtiva : ''}`}
          onClick={() => setAba('CURSOS')}
        >
          Cursos ({cursos.length})
        </button>
      </div>

      {aba === 'DISCIPLINAS' ? (
        <>
          <div className={painel.barraFiltros}>
            <label htmlFor="filtro-curso" style={{ fontSize: '13px', fontWeight: 500 }}>
              Curso:
            </label>
            <select
              id="filtro-curso"
              className={painel.select}
              value={filtroCursoId}
              onChange={(e) => setFiltroCursoId(e.target.value)}
            >
              <option value="">Todos os cursos</option>
              {cursos.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.codigo} · {c.nome}
                </option>
              ))}
            </select>
          </div>

          <div className={painel.tabelaWrap}>
            <table className={painel.tabela}>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th>Curso</th>
                  <th className={painel.num}>Créditos</th>
                  <th className={painel.num}>Valor semestral</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {disciplinasVisiveis.map((d) => (
                  <tr key={d.id}>
                    <td>
                      <span className={painel.codigoChip}>{d.codigo}</span>
                    </td>
                    <td>
                      <strong>{d.nome}</strong>
                    </td>
                    <td>{d.cursoNome}</td>
                    <td className={painel.num}>{d.creditos}</td>
                    <td className={painel.num}>{formatarMoeda(d.valorMatricula)}</td>
                    <td style={{ textAlign: 'right' }}>
                      <div className={painel.acoes} style={{ justifyContent: 'flex-end' }}>
                        <button
                          type="button"
                          className={painel.btn}
                          onClick={() => {
                            setFormDisciplina({
                              codigo: d.codigo,
                              nome: d.nome,
                              creditos: d.creditos,
                              valorMatricula: String(d.valorMatricula),
                              cursoId: d.cursoId,
                            })
                            setErrosDisciplina({})
                            setModalDisciplina(d)
                          }}
                        >
                          Editar
                        </button>
                        <button
                          type="button"
                          className={`${painel.btn} ${painel.btnPerigo}`}
                          onClick={() => excluirDisciplina(d.id)}
                        >
                          Excluir
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      ) : (
        <div className={painel.tabelaWrap}>
          <table className={painel.tabela}>
            <thead>
              <tr>
                <th>Código</th>
                <th>Nome do curso</th>
                <th className={painel.num}>Total de créditos</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {cursos.map((c) => (
                <tr key={c.id}>
                  <td>
                    <span className={painel.codigoChip}>{c.codigo}</span>
                  </td>
                  <td>
                    <strong>{c.nome}</strong>
                  </td>
                  <td className={painel.num}>{c.creditosTotais}</td>
                  <td style={{ textAlign: 'right' }}>
                    <div className={painel.acoes} style={{ justifyContent: 'flex-end' }}>
                      <button
                        type="button"
                        className={painel.btn}
                        onClick={() => {
                          setFormCurso({
                            codigo: c.codigo,
                            nome: c.nome,
                            creditosTotais: c.creditosTotais,
                          })
                          setErrosCurso({})
                          setModalCurso(c)
                        }}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className={`${painel.btn} ${painel.btnPerigo}`}
                        onClick={() => excluirCurso(c.id)}
                      >
                        Excluir
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modalCurso && (
        <div className={painel.modalOverlay} role="dialog" aria-modal="true" aria-label="Curso">
          <div className={painel.modal}>
            <h2>{modalCurso.id ? 'Editar curso' : 'Novo curso'}</h2>
            <form onSubmit={salvarCurso} className={painel.formGrid}>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="curso-codigo">Código</label>
                  <input
                    id="curso-codigo"
                    className={painel.input}
                    value={formCurso.codigo}
                    onChange={(e) => setFormCurso({ ...formCurso, codigo: e.target.value })}
                    required
                  />
                  {errosCurso.codigo && (
                    <span className={painel.erroCampo}>{errosCurso.codigo}</span>
                  )}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="curso-creditos">Créditos totais</label>
                  <input
                    id="curso-creditos"
                    type="number"
                    min="1"
                    className={painel.input}
                    value={formCurso.creditosTotais}
                    onChange={(e) => setFormCurso({ ...formCurso, creditosTotais: e.target.value })}
                    required
                  />
                </div>
              </div>
              <div className={painel.campo}>
                <label htmlFor="curso-nome">Nome do curso</label>
                <input
                  id="curso-nome"
                  className={painel.input}
                  value={formCurso.nome}
                  onChange={(e) => setFormCurso({ ...formCurso, nome: e.target.value })}
                  required
                />
              </div>
              <div className={painel.modalRodape}>
                <button type="button" className={painel.btn} onClick={() => setModalCurso(null)}>
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Salvar curso
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {modalDisciplina && (
        <div
          className={painel.modalOverlay}
          role="dialog"
          aria-modal="true"
          aria-label="Disciplina"
        >
          <div className={painel.modal}>
            <h2>{modalDisciplina.id ? 'Editar disciplina' : 'Nova disciplina'}</h2>
            <form onSubmit={salvarDisciplina} className={painel.formGrid}>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="disc-codigo">Código</label>
                  <input
                    id="disc-codigo"
                    className={painel.input}
                    placeholder="Ex.: ESW215"
                    value={formDisciplina.codigo}
                    onChange={(e) =>
                      setFormDisciplina({ ...formDisciplina, codigo: e.target.value })
                    }
                    required
                  />
                  {errosDisciplina.codigo && (
                    <span className={painel.erroCampo}>{errosDisciplina.codigo}</span>
                  )}
                </div>
                <div className={painel.campo}>
                  <label htmlFor="disc-curso">Curso</label>
                  <select
                    id="disc-curso"
                    className={painel.select}
                    value={formDisciplina.cursoId}
                    onChange={(e) =>
                      setFormDisciplina({ ...formDisciplina, cursoId: e.target.value })
                    }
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
                <label htmlFor="disc-nome">Nome da disciplina</label>
                <input
                  id="disc-nome"
                  className={painel.input}
                  value={formDisciplina.nome}
                  onChange={(e) => setFormDisciplina({ ...formDisciplina, nome: e.target.value })}
                  required
                />
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="disc-creditos">Créditos</label>
                  <input
                    id="disc-creditos"
                    type="number"
                    min="1"
                    className={painel.input}
                    value={formDisciplina.creditos}
                    onChange={(e) =>
                      setFormDisciplina({ ...formDisciplina, creditos: e.target.value })
                    }
                    required
                  />
                </div>
                <div className={painel.campo}>
                  <label htmlFor="disc-valor">Valor semestral (R$)</label>
                  <input
                    id="disc-valor"
                    type="number"
                    step="0.01"
                    min="0"
                    className={painel.input}
                    value={formDisciplina.valorMatricula}
                    onChange={(e) =>
                      setFormDisciplina({ ...formDisciplina, valorMatricula: e.target.value })
                    }
                    required
                  />
                </div>
              </div>
              <div className={painel.modalRodape}>
                <button
                  type="button"
                  className={painel.btn}
                  onClick={() => setModalDisciplina(null)}
                >
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Salvar disciplina
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </section>
  )
}
