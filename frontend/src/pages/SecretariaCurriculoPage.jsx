import { useCallback, useEffect, useMemo, useState } from 'react'
import painel from '../components/Painel.module.css'
import ReguaVagas from '../components/ReguaVagas.jsx'
import SeloOferta from '../components/SeloOferta.jsx'
import { api } from '../services/api.js'
import { formatarData } from '../utils/formatadores.js'

const ROTULO_STATUS_SEMESTRE = {
  PLANEJADO: 'Planejado (matrículas fechadas)',
  MATRICULAS_ABERTAS: 'Matrículas abertas',
  ENCERRADO: 'Período encerrado e consolidado',
}

export default function SecretariaCurriculoPage() {
  const [semestres, setSemestres] = useState([])
  const [semestreId, setSemestreId] = useState('')
  const [ofertas, setOfertas] = useState([])
  const [disciplinas, setDisciplinas] = useState([])
  const [professores, setProfessores] = useState([])
  const [filtroSituacao, setFiltroSituacao] = useState('TODAS')
  const [busca, setBusca] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const [modalSemestreAberto, setModalSemestreAberto] = useState(false)
  const [formSemestre, setFormSemestre] = useState({
    codigo: '',
    inicioMatricula: '',
    fimMatricula: '',
    abrirImediatamente: true,
  })
  const [errosSemestre, setErrosSemestre] = useState({})

  const [modalOfertaAberta, setModalOfertaAberta] = useState(false)
  const [formOferta, setFormOferta] = useState({
    disciplinaId: '',
    professorId: '',
    horario: 'Seg/Qua · 19:00',
  })
  const [errosOferta, setErrosOferta] = useState({})

  const [confirmandoEncerramento, setConfirmandoEncerramento] = useState(false)

  const carregarOfertas = useCallback(async (idSemestre) => {
    if (!idSemestre) {
      setOfertas([])
      return
    }
    const listaOfertas = await api.get(`/api/semestres/${idSemestre}/ofertas`)
    setOfertas(listaOfertas)
  }, [])

  const carregarDadosBase = useCallback(async () => {
    setCarregando(true)
    setErro('')
    try {
      const [listaSemestres, listaDisciplinas, listaProfessores] = await Promise.all([
        api.get('/api/semestres'),
        api.get('/api/disciplinas'),
        api.get('/api/usuarios/professores'),
      ])
      setSemestres(listaSemestres)
      setDisciplinas(listaDisciplinas)
      setProfessores(listaProfessores)
      const inicial = listaSemestres[0]?.id ?? ''
      setSemestreId(inicial)
      if (inicial) {
        await carregarOfertas(inicial)
      }
    } catch (e) {
      setErro(e.message)
    } finally {
      setCarregando(false)
    }
  }, [carregarOfertas])

  useEffect(() => {
    carregarDadosBase()
  }, [carregarDadosBase])

  const semestreAtual = useMemo(
    () => semestres.find((s) => s.id === semestreId) ?? null,
    [semestres, semestreId],
  )

  const resumo = useMemo(() => {
    const todas = ofertas.length
    const quorum = ofertas.filter((o) => o.totalMatriculados >= o.minimoAlunos).length
    const risco = ofertas.filter((o) => o.totalMatriculados < o.minimoAlunos).length
    const lotadas = ofertas.filter((o) => o.totalMatriculados >= o.maximoAlunos).length
    return { todas, quorum, risco, lotadas }
  }, [ofertas])

  const ofertasFiltradas = useMemo(() => {
    const termo = busca.trim().toLowerCase()
    return ofertas.filter((o) => {
      if (filtroSituacao === 'QUORUM' && o.totalMatriculados < o.minimoAlunos) return false
      if (filtroSituacao === 'RISCO' && o.totalMatriculados >= o.minimoAlunos) return false
      if (filtroSituacao === 'LOTADAS' && o.totalMatriculados < o.maximoAlunos) return false
      if (!termo) return true
      return (
        o.disciplinaCodigo?.toLowerCase().includes(termo) ||
        o.disciplinaNome?.toLowerCase().includes(termo) ||
        o.professorNome?.toLowerCase().includes(termo) ||
        o.cursoNome?.toLowerCase().includes(termo)
      )
    })
  }, [ofertas, filtroSituacao, busca])

  async function handleTrocarSemestre(novoId) {
    setSemestreId(novoId)
    setSucesso('')
    setErro('')
    try {
      await carregarOfertas(novoId)
    } catch (e) {
      setErro(e.message)
    }
  }

  async function handleCriarSemestre(evento) {
    evento.preventDefault()
    setErrosSemestre({})
    setErro('')
    try {
      const criado = await api.post('/api/semestres', formSemestre)
      const atualizados = await api.get('/api/semestres')
      setSemestres(atualizados)
      setSemestreId(criado.id)
      await carregarOfertas(criado.id)
      setModalSemestreAberto(false)
      setSucesso(`Semestre ${criado.codigo} criado com sucesso.`)
    } catch (e) {
      setErrosSemestre(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  async function handleAbrirPeriodo() {
    if (!semestreAtual) return
    setErro('')
    setSucesso('')
    try {
      await api.post(`/api/semestres/${semestreAtual.id}/abrir`)
      const atualizados = await api.get('/api/semestres')
      setSemestres(atualizados)
      setSucesso(`Período de matrículas de ${semestreAtual.codigo} aberto.`)
    } catch (e) {
      setErro(e.message)
    }
  }

  async function handleEncerrarPeriodo() {
    if (!semestreAtual) return
    setErro('')
    setSucesso('')
    try {
      await api.post(`/api/semestres/${semestreAtual.id}/encerrar`)
      const atualizados = await api.get('/api/semestres')
      setSemestres(atualizados)
      await carregarOfertas(semestreAtual.id)
      setConfirmandoEncerramento(false)
      setSucesso(
        `Período ${semestreAtual.codigo} encerrado: turmas consolidadas e sistema de cobranças notificado.`,
      )
    } catch (e) {
      setConfirmandoEncerramento(false)
      setErro(e.message)
    }
  }

  async function handleCriarOferta(evento) {
    evento.preventDefault()
    if (!semestreAtual) return
    setErrosOferta({})
    setErro('')
    try {
      await api.post(`/api/semestres/${semestreAtual.id}/ofertas`, formOferta)
      await carregarOfertas(semestreAtual.id)
      setModalOfertaAberta(false)
      setSucesso('Disciplina adicionada ao currículo do semestre.')
    } catch (e) {
      setErrosOferta(e.campos ?? {})
      if (!e.campos || Object.keys(e.campos).length === 0) setErro(e.message)
    }
  }

  async function handleRemoverOferta(ofertaId) {
    if (!semestreAtual) return
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/api/semestres/${semestreAtual.id}/ofertas/${ofertaId}`)
      await carregarOfertas(semestreAtual.id)
      setSucesso('Oferta removida do currículo.')
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Currículo e período de matrículas</h1>
          <p className={painel.subtitulo}>
            Gere o currículo do semestre, acompanhe a ocupação das turmas e consolide o fechamento
            (mínimo de 3 e máximo de 60 inscritos).
          </p>
        </div>
        <div className={painel.acoes}>
          <button
            type="button"
            className={painel.btn}
            onClick={() => {
              setFormSemestre({
                codigo: '',
                inicioMatricula: '2027-07-01',
                fimMatricula: '2027-07-25',
                abrirImediatamente: true,
              })
              setErrosSemestre({})
              setModalSemestreAberto(true)
            }}
          >
            Novo semestre
          </button>
          {semestreAtual && semestreAtual.status !== 'ENCERRADO' && (
            <button
              type="button"
              className={`${painel.btn} ${painel.btnPrimario}`}
              onClick={() => {
                setFormOferta({
                  disciplinaId: disciplinas[0]?.id ?? '',
                  professorId: professores[0]?.id ?? '',
                  horario: 'Seg/Qua · 19:00',
                })
                setErrosOferta({})
                setModalOfertaAberta(true)
              }}
            >
              Ofertar disciplina
            </button>
          )}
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

      {semestreAtual && (
        <div className={painel.faixaComando}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flexWrap: 'wrap' }}>
            <label htmlFor="seletor-semestre" style={{ fontWeight: 600, fontSize: '13px' }}>
              Semestre:
            </label>
            <select
              id="seletor-semestre"
              className={painel.select}
              value={semestreId}
              onChange={(e) => handleTrocarSemestre(e.target.value)}
            >
              {semestres.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.codigo}
                </option>
              ))}
            </select>
            <span
              className={`${painel.selo} ${
                semestreAtual.status === 'MATRICULAS_ABERTAS'
                  ? painel.seloVerde
                  : semestreAtual.status === 'ENCERRADO'
                    ? painel.seloNeutro
                    : painel.seloAmbar
              }`}
            >
              {ROTULO_STATUS_SEMESTRE[semestreAtual.status]}
            </span>
            <span style={{ fontSize: '12px', color: 'var(--muted)' }}>
              Janela: <span className="mono">{formatarData(semestreAtual.inicioMatricula)}</span> a{' '}
              <span className="mono">{formatarData(semestreAtual.fimMatricula)}</span>
            </span>
          </div>

          <div className={painel.acoes}>
            {semestreAtual.status === 'PLANEJADO' && (
              <button type="button" className={painel.btn} onClick={handleAbrirPeriodo}>
                Abrir matrículas
              </button>
            )}
            {semestreAtual.status === 'MATRICULAS_ABERTAS' && (
              <button
                type="button"
                className={`${painel.btn} ${painel.btnPerigo}`}
                onClick={() => setConfirmandoEncerramento(true)}
              >
                Encerrar período e consolidar
              </button>
            )}
          </div>
        </div>
      )}

      <section className={painel.contadores} aria-label="Filtrar turmas por situação">
        <button
          type="button"
          className={`${painel.contador} ${filtroSituacao === 'TODAS' ? painel.contadorAtivo : ''}`}
          onClick={() => setFiltroSituacao('TODAS')}
        >
          <span>Todas as ofertas</span>
          <strong>{resumo.todas}</strong>
        </button>
        <button
          type="button"
          className={`${painel.contador} ${filtroSituacao === 'QUORUM' ? painel.contadorAtivo : ''}`}
          onClick={() => setFiltroSituacao('QUORUM')}
        >
          <span>Quórum atingido (&ge; 3)</span>
          <strong>{resumo.quorum}</strong>
        </button>
        <button
          type="button"
          className={`${painel.contador} ${filtroSituacao === 'RISCO' ? painel.contadorAtivo : ''}`}
          onClick={() => setFiltroSituacao('RISCO')}
        >
          <span>Abaixo de 3 (cancelamento)</span>
          <strong>{resumo.risco}</strong>
        </button>
        <button
          type="button"
          className={`${painel.contador} ${filtroSituacao === 'LOTADAS' ? painel.contadorAtivo : ''}`}
          onClick={() => setFiltroSituacao('LOTADAS')}
        >
          <span>Lotadas (60/60)</span>
          <strong>{resumo.lotadas}</strong>
        </button>
      </section>

      <div className={painel.barraFiltros}>
        <input
          type="search"
          className={painel.input}
          style={{ width: '320px', maxWidth: '100%' }}
          placeholder="Filtrar código, disciplina, curso ou professor"
          aria-label="Filtrar currículo"
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
        />
      </div>

      {carregando ? (
        <p style={{ color: 'var(--muted)' }}>Carregando currículo...</p>
      ) : ofertasFiltradas.length === 0 ? (
        <div className={painel.vazio}>Nenhuma disciplina ofertada corresponde ao filtro atual.</div>
      ) : (
        <div className={painel.tabelaWrap}>
          <table className={painel.tabela}>
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina · Curso</th>
                <th>Professor · Horário</th>
                <th className={painel.num}>Créd.</th>
                <th>Ocupação</th>
                <th>Situação</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {ofertasFiltradas.map((oferta) => (
                <tr key={oferta.id}>
                  <td>
                    <span className={painel.codigoChip}>{oferta.disciplinaCodigo}</span>
                  </td>
                  <td>
                    <strong>{oferta.disciplinaNome}</strong>
                    <div style={{ fontSize: '12px', color: 'var(--muted)' }}>
                      {oferta.cursoNome}
                    </div>
                  </td>
                  <td>
                    {oferta.professorNome}
                    <div style={{ fontSize: '12px', color: 'var(--muted)' }}>{oferta.horario}</div>
                  </td>
                  <td className={painel.num}>{oferta.creditos}</td>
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
                  <td style={{ textAlign: 'right' }}>
                    {semestreAtual?.status !== 'ENCERRADO' && oferta.totalMatriculados === 0 && (
                      <button
                        type="button"
                        className={`${painel.btn} ${painel.btnPerigo}`}
                        onClick={() => handleRemoverOferta(oferta.id)}
                      >
                        Remover
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modalSemestreAberto && (
        <div
          className={painel.modalOverlay}
          role="dialog"
          aria-modal="true"
          aria-label="Novo semestre"
        >
          <div className={painel.modal}>
            <h2>Novo semestre letivo</h2>
            <p className={painel.subtitulo}>
              Defina o código do semestre e o período oficial de matrículas.
            </p>
            <form onSubmit={handleCriarSemestre} className={painel.formGrid}>
              <div className={painel.campo}>
                <label htmlFor="sem-codigo">Código do semestre</label>
                <input
                  id="sem-codigo"
                  className={painel.input}
                  placeholder="Ex.: 2027-2"
                  value={formSemestre.codigo}
                  onChange={(e) => setFormSemestre({ ...formSemestre, codigo: e.target.value })}
                  required
                />
                {errosSemestre.codigo && (
                  <span className={painel.erroCampo}>{errosSemestre.codigo}</span>
                )}
              </div>
              <div className={painel.formLinhaDupla}>
                <div className={painel.campo}>
                  <label htmlFor="sem-inicio">Início das matrículas</label>
                  <input
                    id="sem-inicio"
                    type="date"
                    className={painel.input}
                    value={formSemestre.inicioMatricula}
                    onChange={(e) =>
                      setFormSemestre({ ...formSemestre, inicioMatricula: e.target.value })
                    }
                    required
                  />
                </div>
                <div className={painel.campo}>
                  <label htmlFor="sem-fim">Fim das matrículas</label>
                  <input
                    id="sem-fim"
                    type="date"
                    className={painel.input}
                    value={formSemestre.fimMatricula}
                    onChange={(e) =>
                      setFormSemestre({ ...formSemestre, fimMatricula: e.target.value })
                    }
                    required
                  />
                </div>
              </div>
              <label
                style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '13px' }}
              >
                <input
                  type="checkbox"
                  checked={formSemestre.abrirImediatamente}
                  onChange={(e) =>
                    setFormSemestre({ ...formSemestre, abrirImediatamente: e.target.checked })
                  }
                />
                Iniciar com período de matrículas aberto
              </label>
              <div className={painel.modalRodape}>
                <button
                  type="button"
                  className={painel.btn}
                  onClick={() => setModalSemestreAberto(false)}
                >
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Criar semestre
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {modalOfertaAberta && (
        <div
          className={painel.modalOverlay}
          role="dialog"
          aria-modal="true"
          aria-label="Ofertar disciplina"
        >
          <div className={painel.modal}>
            <h2>Ofertar disciplina em {semestreAtual?.codigo}</h2>
            <form onSubmit={handleCriarOferta} className={painel.formGrid}>
              <div className={painel.campo}>
                <label htmlFor="of-disciplina">Disciplina do catálogo</label>
                <select
                  id="of-disciplina"
                  className={painel.select}
                  value={formOferta.disciplinaId}
                  onChange={(e) => setFormOferta({ ...formOferta, disciplinaId: e.target.value })}
                  required
                >
                  {disciplinas.map((d) => (
                    <option key={d.id} value={d.id}>
                      {d.codigo} · {d.nome} ({d.cursoNome})
                    </option>
                  ))}
                </select>
                {errosOferta.disciplinaId && (
                  <span className={painel.erroCampo}>{errosOferta.disciplinaId}</span>
                )}
              </div>
              <div className={painel.campo}>
                <label htmlFor="of-professor">Professor responsável</label>
                <select
                  id="of-professor"
                  className={painel.select}
                  value={formOferta.professorId}
                  onChange={(e) => setFormOferta({ ...formOferta, professorId: e.target.value })}
                  required
                >
                  {professores.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.nome} ({p.registroFuncional})
                    </option>
                  ))}
                </select>
              </div>
              <div className={painel.campo}>
                <label htmlFor="of-horario">Horário da turma</label>
                <input
                  id="of-horario"
                  className={painel.input}
                  value={formOferta.horario}
                  onChange={(e) => setFormOferta({ ...formOferta, horario: e.target.value })}
                  required
                />
              </div>
              <div className={painel.modalRodape}>
                <button
                  type="button"
                  className={painel.btn}
                  onClick={() => setModalOfertaAberta(false)}
                >
                  Cancelar
                </button>
                <button type="submit" className={`${painel.btn} ${painel.btnPrimario}`}>
                  Adicionar ao currículo
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {confirmandoEncerramento && semestreAtual && (
        <div
          className={painel.modalOverlay}
          role="dialog"
          aria-modal="true"
          aria-label="Confirmar encerramento do período"
        >
          <div className={painel.modal}>
            <h2>Encerrar matrículas de {semestreAtual.codigo}?</h2>
            <p style={{ color: 'var(--muted)', margin: '8px 0 12px' }}>
              Esta ação consolida definitivamente o currículo do semestre seguinte:
            </p>
            <ul style={{ margin: '0 0 14px', paddingLeft: '18px', lineHeight: 1.6 }}>
              <li>
                <strong>{resumo.quorum} disciplina(s)</strong> com 3 ou mais inscritos ficarão{' '}
                <strong>Ativas</strong>.
              </li>
              <li>
                <strong>{resumo.risco} disciplina(s)</strong> com menos de 3 inscritos serão{' '}
                <strong>Canceladas</strong>.
              </li>
              <li>
                O sistema de cobranças receberá a notificação consolidada de todos os alunos
                inscritos.
              </li>
            </ul>
            <div className={painel.modalRodape}>
              <button
                type="button"
                className={painel.btn}
                onClick={() => setConfirmandoEncerramento(false)}
              >
                Voltar
              </button>
              <button
                type="button"
                className={`${painel.btn} ${painel.btnPerigoSolido}`}
                onClick={handleEncerrarPeriodo}
              >
                Confirmar encerramento
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
