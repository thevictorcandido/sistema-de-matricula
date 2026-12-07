import { useEffect, useMemo, useState } from 'react'
import painel from '../components/Painel.module.css'
import { api } from '../services/api.js'
import { formatarDataHora, formatarMoeda } from '../utils/formatadores.js'

export default function SecretariaCobrancasPage() {
  const [cobrancas, setCobrancas] = useState([])
  const [semestres, setSemestres] = useState([])
  const [semestreId, setSemestreId] = useState('')
  const [busca, setBusca] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true
    setCarregando(true)
    Promise.all([api.get('/api/semestres'), api.get('/api/cobrancas')])
      .then(([listaSemestres, listaCobrancas]) => {
        if (!ativo) return
        setSemestres(listaSemestres)
        setCobrancas(listaCobrancas)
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
  }, [])

  const filtradas = useMemo(() => {
    const termo = busca.trim().toLowerCase()
    return cobrancas.filter((c) => {
      if (semestreId && c.semestreId !== semestreId) return false
      if (!termo) return true
      return (
        c.protocolo?.toLowerCase().includes(termo) ||
        c.alunoNome?.toLowerCase().includes(termo) ||
        c.alunoMatricula?.toLowerCase().includes(termo)
      )
    })
  }, [cobrancas, semestreId, busca])

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Cobranças notificadas</h1>
          <p className={painel.subtitulo}>
            Registro auditável (Outbox) de todas as notificações emitidas pelo sistema de matrículas
            ao sistema financeiro.
          </p>
        </div>
      </div>

      {erro && (
        <div className={painel.alertaErro} role="alert">
          {erro}
        </div>
      )}

      <div className={painel.barraFiltros}>
        <input
          type="search"
          className={painel.input}
          style={{ width: '300px', maxWidth: '100%' }}
          placeholder="Buscar protocolo, aluno ou matrícula"
          aria-label="Buscar notificações de cobrança"
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
        />
        <select
          aria-label="Filtrar por semestre"
          className={painel.select}
          value={semestreId}
          onChange={(e) => setSemestreId(e.target.value)}
        >
          <option value="">Todos os semestres</option>
          {semestres.map((s) => (
            <option key={s.id} value={s.id}>
              {s.codigo}
            </option>
          ))}
        </select>
      </div>

      {carregando ? (
        <p style={{ color: 'var(--muted)' }}>Carregando eventos de cobrança...</p>
      ) : filtradas.length === 0 ? (
        <div className={painel.vazio}>Nenhuma notificação encontrada.</div>
      ) : (
        <div className={painel.tabelaWrap}>
          <table className={painel.tabela}>
            <thead>
              <tr>
                <th>Protocolo</th>
                <th>Aluno</th>
                <th>Semestre</th>
                <th>Motivo</th>
                <th className={painel.num}>Créd.</th>
                <th className={painel.num}>Valor total</th>
                <th>Data de envio</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {filtradas.map((c) => (
                <tr key={c.id}>
                  <td>
                    <span className={painel.codigoChip}>{c.protocolo}</span>
                  </td>
                  <td>
                    <strong>{c.alunoNome}</strong>
                    <div className="mono" style={{ fontSize: '12px', color: 'var(--muted)' }}>
                      {c.alunoMatricula}
                    </div>
                  </td>
                  <td className="mono">{c.semestreCodigo}</td>
                  <td>{c.motivo}</td>
                  <td className={painel.num}>{c.totalCreditos}</td>
                  <td className={painel.num}>{formatarMoeda(c.valorTotal)}</td>
                  <td className="mono">{formatarDataHora(c.enviadaEm ?? c.criadaEm)}</td>
                  <td>
                    <span className={`${painel.selo} ${painel.seloVerde}`}>{c.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
