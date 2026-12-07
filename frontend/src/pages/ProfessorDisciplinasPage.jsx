import { useCallback, useEffect, useMemo, useState } from 'react'
import painel from '../components/Painel.module.css'
import ReguaVagas from '../components/ReguaVagas.jsx'
import SeloOferta from '../components/SeloOferta.jsx'
import { api } from '../services/api.js'
import { formatarDataHora } from '../utils/formatadores.js'
import styles from './ProfessorDisciplinasPage.module.css'

export default function ProfessorDisciplinasPage() {
  const [semestres, setSemestres] = useState([])
  const [semestreId, setSemestreId] = useState('')
  const [ofertas, setOfertas] = useState([])
  const [ofertaId, setOfertaId] = useState('')
  const [alunos, setAlunos] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [carregandoAlunos, setCarregandoAlunos] = useState(false)
  const [erro, setErro] = useState('')

  const carregarAlunos = useCallback(async (idOferta) => {
    if (!idOferta) {
      setAlunos([])
      return
    }
    setCarregandoAlunos(true)
    try {
      setAlunos(await api.get(`/api/professor/ofertas/${idOferta}/alunos`))
    } catch (e) {
      setErro(e.message)
    } finally {
      setCarregandoAlunos(false)
    }
  }, [])

  const carregarOfertas = useCallback(
    async (idSemestre) => {
      const lista = await api.get(
        `/api/professor/ofertas${idSemestre ? `?semestreId=${idSemestre}` : ''}`,
      )
      setOfertas(lista)
      const primeira = lista[0]?.id ?? ''
      setOfertaId(primeira)
      await carregarAlunos(primeira)
    },
    [carregarAlunos],
  )

  useEffect(() => {
    let ativo = true
    api
      .get('/api/semestres')
      .then(async (lista) => {
        if (!ativo) return
        setSemestres(lista)
        const inicial = lista[0]?.id ?? ''
        setSemestreId(inicial)
        await carregarOfertas(inicial)
      })
      .catch((e) => {
        if (ativo) setErro(e.message)
      })
      .finally(() => {
        if (ativo) setCarregando(false)
      })
    return () => {
      ativo = false
    }
  }, [carregarOfertas])

  const ofertaAtual = useMemo(() => ofertas.find((o) => o.id === ofertaId), [ofertas, ofertaId])

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Minhas disciplinas</h1>
          <p className={painel.subtitulo}>
            Turmas sob sua responsabilidade e os alunos matriculados em cada uma.
          </p>
        </div>
        {semestres.length > 0 && (
          <div className={painel.acoes}>
            <label htmlFor="prof-semestre" style={{ fontSize: '13px', fontWeight: 500 }}>
              Semestre:
            </label>
            <select
              id="prof-semestre"
              className={painel.select}
              value={semestreId}
              onChange={(e) => {
                setSemestreId(e.target.value)
                carregarOfertas(e.target.value).catch((err) => setErro(err.message))
              }}
            >
              {semestres.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.codigo}
                </option>
              ))}
            </select>
          </div>
        )}
      </div>

      {erro && (
        <div className={painel.alertaErro} role="alert">
          {erro}
        </div>
      )}

      {carregando ? (
        <p style={{ color: 'var(--muted)' }}>Carregando suas turmas...</p>
      ) : ofertas.length === 0 ? (
        <div className={painel.vazio}>Você não tem disciplinas atribuídas neste semestre.</div>
      ) : (
        <div className={styles.grade}>
          <nav className={styles.lista} aria-label="Turmas do semestre">
            {ofertas.map((o) => (
              <button
                key={o.id}
                type="button"
                aria-pressed={o.id === ofertaId}
                className={`${styles.turma} ${o.id === ofertaId ? styles.turmaAtiva : ''}`}
                onClick={() => {
                  setOfertaId(o.id)
                  carregarAlunos(o.id)
                }}
              >
                <span className={styles.turmaNome}>
                  <span className={painel.codigoChip}>{o.disciplinaCodigo}</span> {o.disciplinaNome}
                </span>
                <span className={styles.turmaMeta}>{o.horario}</span>
                <ReguaVagas
                  total={o.totalMatriculados}
                  minimo={o.minimoAlunos}
                  maximo={o.maximoAlunos}
                />
              </button>
            ))}
          </nav>

          <div>
            {ofertaAtual && (
              <div className={painel.faixaComando}>
                <div>
                  <strong>
                    {ofertaAtual.disciplinaCodigo} · {ofertaAtual.disciplinaNome}
                  </strong>
                  <div style={{ fontSize: '12px', color: 'var(--muted)' }}>
                    {ofertaAtual.cursoNome} · {ofertaAtual.creditos} créditos ·{' '}
                    {ofertaAtual.horario}
                  </div>
                </div>
                <SeloOferta
                  status={ofertaAtual.status}
                  totalMatriculados={ofertaAtual.totalMatriculados}
                  minimoAlunos={ofertaAtual.minimoAlunos}
                />
              </div>
            )}

            {carregandoAlunos ? (
              <p style={{ color: 'var(--muted)' }}>Carregando alunos...</p>
            ) : alunos.length === 0 ? (
              <div className={painel.vazio}>Nenhum aluno matriculado nesta turma até agora.</div>
            ) : (
              <div className={painel.tabelaWrap}>
                <table className={painel.tabela}>
                  <caption style={{ textAlign: 'left', padding: '0 0 8px', fontSize: '13px' }}>
                    {alunos.length} aluno(s) matriculado(s)
                  </caption>
                  <thead>
                    <tr>
                      <th>Matrícula</th>
                      <th>Aluno</th>
                      <th>Curso</th>
                      <th>E-mail</th>
                      <th>Modalidade</th>
                      <th>Inscrito em</th>
                    </tr>
                  </thead>
                  <tbody>
                    {alunos.map((a) => (
                      <tr key={a.alunoId}>
                        <td className="mono">{a.matricula}</td>
                        <td>
                          <strong>{a.nome}</strong>
                        </td>
                        <td>{a.cursoNome}</td>
                        <td>{a.email}</td>
                        <td>
                          <span
                            className={`${painel.selo} ${
                              a.tipoOpcao === 'OBRIGATORIA' ? painel.seloVerde : painel.seloContorno
                            }`}
                          >
                            {a.tipoOpcao === 'OBRIGATORIA'
                              ? '1ª opção (obrigatória)'
                              : 'Alternativa (optativa)'}
                          </span>
                        </td>
                        <td className="mono">{formatarDataHora(a.dataRegistro)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </section>
  )
}
