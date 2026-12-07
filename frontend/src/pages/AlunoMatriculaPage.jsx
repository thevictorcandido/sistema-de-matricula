import { useCallback, useEffect, useMemo, useState } from 'react'
import painel from '../components/Painel.module.css'
import PainelSlotsSemestre from '../components/PainelSlotsSemestre.jsx'
import ReguaVagas from '../components/ReguaVagas.jsx'
import SeloOferta from '../components/SeloOferta.jsx'
import { useAuth } from '../contexts/AuthContext.jsx'
import { api } from '../services/api.js'
import { formatarData, formatarMoeda } from '../utils/formatadores.js'
import styles from './AlunoMatriculaPage.module.css'

export default function AlunoMatriculaPage() {
  const { usuario } = useAuth()
  const [semestres, setSemestres] = useState([])
  const [semestreId, setSemestreId] = useState('')
  const [ofertas, setOfertas] = useState([])
  const [inscricao, setInscricao] = useState(null)
  const [escopoCurso, setEscopoCurso] = useState('TODOS')
  const [busca, setBusca] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [ocupadoId, setOcupadoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregarSemestre = useCallback(async (idSemestre) => {
    if (!idSemestre) return
    const [listaOfertas, dadosInscricao] = await Promise.all([
      api.get(`/api/semestres/${idSemestre}/ofertas`),
      api.get(`/api/matriculas/semestre/${idSemestre}`),
    ])
    setOfertas(listaOfertas)
    setInscricao(dadosInscricao)
  }, [])

  useEffect(() => {
    let ativo = true
    setCarregando(true)
    api
      .get('/api/semestres')
      .then(async (lista) => {
        if (!ativo) return
        setSemestres(lista)
        const preferido =
          lista.find((s) => s.status === 'MATRICULAS_ABERTAS')?.id ?? lista[0]?.id ?? ''
        setSemestreId(preferido)
        if (preferido) {
          await carregarSemestre(preferido)
        }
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
  }, [carregarSemestre])

  const semestreAtual = useMemo(
    () => semestres.find((s) => s.id === semestreId) ?? null,
    [semestres, semestreId],
  )

  const periodoAberto = semestreAtual?.status === 'MATRICULAS_ABERTAS'

  const idsMatriculadosAtivos = useMemo(() => {
    const conjunto = new Set()
    for (const item of inscricao?.itens ?? []) {
      if (item.status === 'MATRICULADA' || item.status === 'CONFIRMADA') {
        conjunto.add(item.ofertaDisciplinaId)
      }
    }
    return conjunto
  }, [inscricao])

  const ofertasFiltradas = useMemo(() => {
    const termo = busca.trim().toLowerCase()
    return ofertas.filter((o) => {
      if (escopoCurso === 'MEU_CURSO' && o.cursoId !== usuario?.cursoId) return false
      if (!termo) return true
      return (
        o.disciplinaCodigo?.toLowerCase().includes(termo) ||
        o.disciplinaNome?.toLowerCase().includes(termo) ||
        o.professorNome?.toLowerCase().includes(termo)
      )
    })
  }, [ofertas, escopoCurso, busca, usuario])

  async function handleMatricular(ofertaId, tipoOpcao) {
    if (!semestreAtual) return
    setOcupadoId(ofertaId)
    setErro('')
    setSucesso('')
    try {
      const atualizada = await api.post(`/api/matriculas/semestre/${semestreAtual.id}/itens`, {
        ofertaDisciplinaId: ofertaId,
        tipoOpcao,
      })
      setInscricao(atualizada)
      const listaOfertas = await api.get(`/api/semestres/${semestreAtual.id}/ofertas`)
      setOfertas(listaOfertas)
      setSucesso(
        `Matrícula registrada. Cobrança notificada pelo protocolo ${atualizada.ultimoProtocoloCobranca}.`,
      )
    } catch (e) {
      setErro(e.message)
      await carregarSemestre(semestreAtual.id)
    } finally {
      setOcupadoId(null)
    }
  }

  async function handleCancelar(ofertaId) {
    if (!semestreAtual) return
    setOcupadoId(ofertaId)
    setErro('')
    setSucesso('')
    try {
      const atualizada = await api.delete(
        `/api/matriculas/semestre/${semestreAtual.id}/itens/${ofertaId}`,
      )
      setInscricao(atualizada)
      const listaOfertas = await api.get(`/api/semestres/${semestreAtual.id}/ofertas`)
      setOfertas(listaOfertas)
      setSucesso(
        `Matrícula cancelada. Cobrança atualizada sob o protocolo ${atualizada.ultimoProtocoloCobranca}.`,
      )
    } catch (e) {
      setErro(e.message)
    } finally {
      setOcupadoId(null)
    }
  }

  const limiteObrigatorias = (inscricao?.totalObrigatoriasAtivas ?? 0) >= 4
  const limiteOptativas = (inscricao?.totalOptativasAtivas ?? 0) >= 2

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Matrícula do semestre {semestreAtual?.codigo ?? ''}</h1>
          <p className={painel.subtitulo}>
            Matricule-se em até 4 disciplinas obrigatórias (1ª opção, do seu curso) e até 2
            alternativas (optativas). Turmas com menos de 3 inscritos ao fim do período são
            canceladas.
          </p>
        </div>
        {semestres.length > 1 && (
          <div className={painel.acoes}>
            <label htmlFor="aluno-semestre" style={{ fontSize: '13px', fontWeight: 500 }}>
              Semestre:
            </label>
            <select
              id="aluno-semestre"
              className={painel.select}
              value={semestreId}
              onChange={(e) => {
                setSemestreId(e.target.value)
                carregarSemestre(e.target.value)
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

      {semestreAtual && (
        <div className={painel.faixaComando}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
            <span
              className={`${painel.selo} ${periodoAberto ? painel.seloVerde : painel.seloNeutro}`}
            >
              {periodoAberto
                ? 'Período de matrículas aberto'
                : semestreAtual.status === 'ENCERRADO'
                  ? 'Período encerrado e consolidado'
                  : 'Período ainda não iniciado'}
            </span>
            <span style={{ fontSize: '12px', color: 'var(--muted)' }}>
              Vigência: <span className="mono">{formatarData(semestreAtual.inicioMatricula)}</span>{' '}
              a <span className="mono">{formatarData(semestreAtual.fimMatricula)}</span>
            </span>
          </div>
          <span style={{ fontSize: '12px', color: 'var(--muted)' }}>
            Curso vinculado: <strong>{usuario?.cursoNome}</strong>
          </span>
        </div>
      )}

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

      <div className={styles.grade}>
        <div>
          <div className={painel.barraFiltros}>
            <input
              type="search"
              className={painel.input}
              style={{ width: '280px', maxWidth: '100%' }}
              placeholder="Buscar código, disciplina ou professor"
              aria-label="Buscar disciplinas ofertadas"
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
            />
            <select
              aria-label="Filtrar escopo de curso"
              className={painel.select}
              value={escopoCurso}
              onChange={(e) => setEscopoCurso(e.target.value)}
            >
              <option value="TODOS">Todas as ofertas do semestre</option>
              <option value="MEU_CURSO">Somente disciplinas do meu curso</option>
            </select>
          </div>

          {carregando ? (
            <p style={{ color: 'var(--muted)' }}>Carregando currículo ofertado...</p>
          ) : ofertasFiltradas.length === 0 ? (
            <div className={painel.vazio}>Nenhuma oferta encontrada neste semestre.</div>
          ) : (
            <div className={painel.tabelaWrap}>
              <table className={painel.tabela}>
                <thead>
                  <tr>
                    <th>Disciplina</th>
                    <th>Professor · Horário</th>
                    <th className={painel.num}>Créd.</th>
                    <th className={painel.num}>Valor</th>
                    <th>Ocupação (3..60)</th>
                    <th>Situação</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {ofertasFiltradas.map((oferta) => {
                    const jaMatriculado = idsMatriculadosAtivos.has(oferta.id)
                    const semVaga =
                      oferta.status !== 'ABERTA' || oferta.totalMatriculados >= oferta.maximoAlunos
                    const ehDoMeuCurso = oferta.cursoId === usuario?.cursoId
                    const carregandoEsta = ocupadoId === oferta.id

                    return (
                      <tr key={oferta.id}>
                        <td>
                          <span className={painel.codigoChip}>{oferta.disciplinaCodigo}</span>{' '}
                          <strong>{oferta.disciplinaNome}</strong>
                          <div style={{ fontSize: '12px', color: 'var(--muted)' }}>
                            {oferta.cursoNome}
                          </div>
                        </td>
                        <td>
                          {oferta.professorNome}
                          <div style={{ fontSize: '12px', color: 'var(--muted)' }}>
                            {oferta.horario}
                          </div>
                        </td>
                        <td className={painel.num}>{oferta.creditos}</td>
                        <td className={painel.num}>{formatarMoeda(oferta.valorMatricula)}</td>
                        <td>
                          <ReguaVagas
                            total={oferta.totalMatriculados}
                            minimo={oferta.minimoAlunos}
                            maximo={oferta.maximoAlunos}
                          />
                        </td>
                        <td>
                          <SeloOferta
                            status={oferta.status}
                            totalMatriculados={oferta.totalMatriculados}
                            minimoAlunos={oferta.minimoAlunos}
                          />
                        </td>
                        <td>
                          <div className={styles.botoesOferta}>
                            {jaMatriculado ? (
                              <button type="button" className={painel.btn} disabled>
                                Matriculado
                              </button>
                            ) : !periodoAberto ? (
                              <button type="button" className={painel.btn} disabled>
                                Período fechado
                              </button>
                            ) : semVaga ? (
                              <button type="button" className={painel.btn} disabled>
                                Encerrada
                              </button>
                            ) : (
                              <>
                                {ehDoMeuCurso && (
                                  <button
                                    type="button"
                                    className={`${painel.btn} ${painel.btnPrimario}`}
                                    disabled={limiteObrigatorias || carregandoEsta}
                                    title={
                                      limiteObrigatorias
                                        ? 'Limite de 4 obrigatórias atingido'
                                        : 'Matricular como 1ª opção (obrigatória)'
                                    }
                                    onClick={() => handleMatricular(oferta.id, 'OBRIGATORIA')}
                                  >
                                    + 1ª opção
                                  </button>
                                )}
                                <button
                                  type="button"
                                  className={painel.btn}
                                  disabled={limiteOptativas || carregandoEsta}
                                  title={
                                    limiteOptativas
                                      ? 'Limite de 2 optativas atingido'
                                      : 'Matricular como alternativa (optativa)'
                                  }
                                  onClick={() => handleMatricular(oferta.id, 'OPTATIVA')}
                                >
                                  + Optativa
                                </button>
                              </>
                            )}
                          </div>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <PainelSlotsSemestre
          semestreCodigo={semestreAtual?.codigo}
          periodoAberto={Boolean(periodoAberto)}
          itens={inscricao?.itens ?? []}
          totalCreditos={inscricao?.totalCreditos ?? 0}
          valorPrevisto={inscricao?.valorPrevisto ?? 0}
          ultimoProtocoloCobranca={inscricao?.ultimoProtocoloCobranca}
          aoCancelar={handleCancelar}
          ocupadoId={ocupadoId}
        />
      </div>
    </section>
  )
}
