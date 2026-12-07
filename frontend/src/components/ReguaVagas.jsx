import styles from './ReguaVagas.module.css'

export default function ReguaVagas({ total = 0, minimo = 3, maximo = 60 }) {
  const percentual = Math.min(100, Math.max(0, (total / maximo) * 100))
  const posicaoMinimo = Math.min(100, (minimo / maximo) * 100)
  const faltaQuorum = total < minimo
  const lotada = total >= maximo

  const legenda = lotada ? 'encerrada' : faltaQuorum ? `faltam ${minimo - total}` : `mín. ${minimo}`

  const classeBarra = lotada
    ? `${styles.preenchimento} ${styles.lotada}`
    : faltaQuorum
      ? `${styles.preenchimento} ${styles.aviso}`
      : styles.preenchimento

  return (
    <section
      className={styles.wrap}
      aria-label={`Ocupação da turma: ${total} de ${maximo} vagas (mínimo ${minimo})`}
    >
      <div className={styles.topo}>
        <span className="mono">
          {total}/{maximo}
        </span>
        <span className={styles.legenda}>{legenda}</span>
      </div>
      <div className={styles.barra}>
        <span
          className={styles.marcaMinimo}
          style={{ left: `${posicaoMinimo}%` }}
          title={`Quórum mínimo: ${minimo} alunos`}
        />
        <div className={classeBarra} style={{ width: `${percentual}%` }} />
      </div>
    </section>
  )
}
