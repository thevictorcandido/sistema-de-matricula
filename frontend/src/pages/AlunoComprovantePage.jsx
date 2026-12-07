import { useEffect, useState } from 'react'
import painel from '../components/Painel.module.css'
import { api } from '../services/api.js'
import { formatarDataHora, formatarMoeda } from '../utils/formatadores.js'

const ROTULO_ITEM = {
  MATRICULADA: { texto: 'Matriculada (aguardando fechamento)', classe: 'seloVerde' },
  CONFIRMADA: { texto: 'Confirmada no semestre', classe: 'seloVerde' },
  DISCIPLINA_CANCELADA: { texto: 'Turma cancelada (< 3 inscritos)', classe: 'seloVermelho' },
  CANCELADA_PELO_ALUNO: { texto: 'Cancelada pelo aluno', classe: 'seloNeutro' },
}

export default function AlunoComprovantePage() {
  const [inscricao, setInscricao] = useState(null)
  const [cobrancas, setCobrancas] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    let ativo = true
    setCarregando(true)
    Promise.all([api.get('/api/semestres'), api.get('/api/cobrancas/minhas')])
      .then(async ([semestres, listaCobrancas]) => {
        if (!ativo) return
        setCobrancas(listaCobrancas)
        const principal = semestres[0]?.id
        if (principal) {
          const dados = await api.get(`/api/matriculas/semestre/${principal}`)
          if (ativo) setInscricao(dados)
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
  }, [])

  return (
    <section>
      <div className={painel.cabecalho}>
        <div>
          <h1 className={painel.titulo}>Comprovante e notificações de cobrança</h1>
          <p className={painel.subtitulo}>
            Situação consolidada das suas disciplinas no semestre e histórico enviado ao sistema de
            cobranças.
          </p>
        </div>
      </div>

      {erro && (
        <div className={painel.alertaErro} role="alert">
          {erro}
        </div>
      )}

      {carregando ? (
        <p style={{ color: 'var(--muted)' }}>Carregando comprovante...</p>
      ) : (
        <>
          <h2 style={{ fontSize: '16px', margin: '0 0 10px' }}>
            Disciplinas registradas · {inscricao?.semestreCodigo ?? '—'}
          </h2>

          {!inscricao || inscricao.itens.length === 0 ? (
            <div className={painel.vazio} style={{ marginBottom: '24px' }}>
              Você ainda não possui disciplinas registradas neste semestre.
            </div>
          ) : (
            <div className={painel.tabelaWrap} style={{ marginBottom: '28px' }}>
              <table className={painel.tabela}>
                <thead>
                  <tr>
                    <th>Código</th>
                    <th>Disciplina</th>
                    <th>Modalidade</th>
                    <th className={painel.num}>Créditos</th>
                    <th className={painel.num}>Valor</th>
                    <th>Situação</th>
                  </tr>
                </thead>
                <tbody>
                  {inscricao.itens.map((item) => {
                    const info = ROTULO_ITEM[item.status] ?? {
                      texto: item.status,
                      classe: 'seloNeutro',
                    }
                    return (
                      <tr key={`${item.ofertaDisciplinaId}-${item.status}`}>
                        <td>
                          <span className={painel.codigoChip}>{item.disciplinaCodigo}</span>
                        </td>
                        <td>
                          <strong>{item.disciplinaNome}</strong>
                        </td>
                        <td>
                          {item.tipoOpcao === 'OBRIGATORIA'
                            ? '1ª opção (obrigatória)'
                            : 'Alternativa (optativa)'}
                        </td>
                        <td className={painel.num}>{item.creditos}</td>
                        <td className={painel.num}>{formatarMoeda(item.valor)}</td>
                        <td>
                          <span className={`${painel.selo} ${painel[info.classe]}`}>
                            {info.texto}
                          </span>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}

          <h2 style={{ fontSize: '16px', margin: '0 0 10px' }}>
            Notificações enviadas ao sistema de cobranças
          </h2>

          {cobrancas.length === 0 ? (
            <div className={painel.vazio}>Nenhuma notificação de cobrança registrada.</div>
          ) : (
            <div className={painel.tabelaWrap}>
              <table className={painel.tabela}>
                <thead>
                  <tr>
                    <th>Protocolo</th>
                    <th>Semestre</th>
                    <th>Evento gerador</th>
                    <th className={painel.num}>Créditos</th>
                    <th className={painel.num}>Valor cobrado</th>
                    <th>Enviada em</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {cobrancas.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <span className={painel.codigoChip}>{c.protocolo}</span>
                      </td>
                      <td className="mono">{c.semestreCodigo}</td>
                      <td>{c.motivo}</td>
                      <td className={painel.num}>{c.totalCreditos}</td>
                      <td className={painel.num}>{formatarMoeda(c.valorTotal)}</td>
                      <td className="mono">{formatarDataHora(c.enviadaEm ?? c.criadaEm)}</td>
                      <td>
                        <span className={`${painel.selo} ${painel.seloVerde}`}>
                          Notificada ({c.status})
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </section>
  )
}
