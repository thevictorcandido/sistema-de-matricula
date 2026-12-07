import { formatarMoeda } from '../utils/formatadores.js'
import styles from './PainelSlotsSemestre.module.css'

const INDICES_OBRIGATORIAS = [1, 2, 3, 4]
const INDICES_OPTATIVAS = [1, 2]

export default function PainelSlotsSemestre({
  semestreCodigo,
  periodoAberto,
  itens = [],
  totalCreditos = 0,
  valorPrevisto = 0,
  ultimoProtocoloCobranca = null,
  aoCancelar,
  ocupadoId = null,
}) {
  const itensVisiveis = itens.filter((i) => i.status !== 'CANCELADA_PELO_ALUNO')
  const obrigatorias = itensVisiveis.filter((i) => i.tipoOpcao === 'OBRIGATORIA')
  const optativas = itensVisiveis.filter((i) => i.tipoOpcao === 'OPTATIVA')

  const ativasObrigatorias = obrigatorias.filter(
    (i) => i.status === 'MATRICULADA' || i.status === 'CONFIRMADA',
  ).length
  const ativasOptativas = optativas.filter(
    (i) => i.status === 'MATRICULADA' || i.status === 'CONFIRMADA',
  ).length

  return (
    <aside className={styles.card} aria-label="Minha matrícula 4 + 2">
      <h2 className={styles.titulo}>Minha matrícula · {semestreCodigo ?? 'Semestre'}</h2>
      <p className={styles.sub}>
        Alterações notificam automaticamente o sistema de cobranças da universidade.
      </p>

      <div className={styles.secao}>
        <div className={styles.cabecalhoSecao}>
          <span>1ª opção (obrigatórias)</span>
          <span className="mono">{ativasObrigatorias} de 4</span>
        </div>

        {INDICES_OBRIGATORIAS.map((numero, idx) => {
          const item = obrigatorias[idx]
          if (!item) {
            return (
              <div key={`obr-vazio-${numero}`} className={`${styles.slot} ${styles.slotVazio}`}>
                {numero}º espaço obrigatório disponível
              </div>
            )
          }
          const turmaCancelada = item.status === 'DISCIPLINA_CANCELADA'
          return (
            <div
              key={item.ofertaDisciplinaId}
              className={`${styles.slot} ${turmaCancelada ? styles.slotCancelado : ''}`}
            >
              <div className={styles.info}>
                <strong>
                  <span className="mono">{item.disciplinaCodigo}</span> · {item.disciplinaNome}
                </strong>
                <small>
                  {item.creditos} cr. · {formatarMoeda(item.valor)}
                  {turmaCancelada ? ' · Turma cancelada (< 3)' : ''}
                  {item.status === 'CONFIRMADA' ? ' · Confirmada' : ''}
                </small>
              </div>
              {periodoAberto && item.status === 'MATRICULADA' && (
                <button
                  type="button"
                  className={styles.btnCancelar}
                  aria-label={`Cancelar matrícula em ${item.disciplinaCodigo}`}
                  disabled={ocupadoId === item.ofertaDisciplinaId}
                  onClick={() => aoCancelar(item.ofertaDisciplinaId)}
                >
                  Cancelar
                </button>
              )}
            </div>
          )
        })}
      </div>

      <div className={styles.secao}>
        <div className={styles.cabecalhoSecao}>
          <span>Alternativas (optativas)</span>
          <span className="mono">{ativasOptativas} de 2</span>
        </div>

        {INDICES_OPTATIVAS.map((numero, idx) => {
          const item = optativas[idx]
          if (!item) {
            return (
              <div key={`opt-vazio-${numero}`} className={`${styles.slot} ${styles.slotVazio}`}>
                {numero}º espaço optativo disponível
              </div>
            )
          }
          const turmaCancelada = item.status === 'DISCIPLINA_CANCELADA'
          return (
            <div
              key={item.ofertaDisciplinaId}
              className={`${styles.slot} ${styles.slotOptativa} ${
                turmaCancelada ? styles.slotCancelado : ''
              }`}
            >
              <div className={styles.info}>
                <strong>
                  <span className="mono">{item.disciplinaCodigo}</span> · {item.disciplinaNome}
                </strong>
                <small>
                  {item.creditos} cr. · {formatarMoeda(item.valor)}
                  {turmaCancelada ? ' · Turma cancelada (< 3)' : ''}
                  {item.status === 'CONFIRMADA' ? ' · Confirmada' : ''}
                </small>
              </div>
              {periodoAberto && item.status === 'MATRICULADA' && (
                <button
                  type="button"
                  className={styles.btnCancelar}
                  aria-label={`Cancelar matrícula em ${item.disciplinaCodigo}`}
                  disabled={ocupadoId === item.ofertaDisciplinaId}
                  onClick={() => aoCancelar(item.ofertaDisciplinaId)}
                >
                  Cancelar
                </button>
              )}
            </div>
          )
        })}
      </div>

      <div className={styles.rodapeCobranca}>
        <div className={styles.linhaResumo}>
          <span>Créditos ativos</span>
          <strong className="mono">{totalCreditos} cr.</strong>
        </div>
        <div className={styles.linhaResumo}>
          <span>Protocolo de cobrança</span>
          <span className="mono">{ultimoProtocoloCobranca ?? '—'}</span>
        </div>
        <div className={`${styles.linhaResumo} ${styles.total}`}>
          <span>Total cobrável</span>
          <span className="mono">{formatarMoeda(valorPrevisto)}</span>
        </div>
      </div>
    </aside>
  )
}
