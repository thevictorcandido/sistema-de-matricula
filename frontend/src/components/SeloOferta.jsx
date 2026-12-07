import painel from './Painel.module.css'

export default function SeloOferta({ status, totalMatriculados = 0, minimoAlunos = 3 }) {
  if (status === 'CANCELADA') {
    return (
      <span className={`${painel.selo} ${painel.seloVermelho}`}>
        Cancelada (&lt; {minimoAlunos} inscritos)
      </span>
    )
  }
  if (status === 'ATIVA') {
    return <span className={`${painel.selo} ${painel.seloVerde}`}>Ativa no semestre</span>
  }
  if (status === 'LOTADA' || totalMatriculados >= 60) {
    return <span className={`${painel.selo} ${painel.seloNeutro}`}>Encerrada · 60/60</span>
  }
  if (totalMatriculados < minimoAlunos) {
    return (
      <span className={`${painel.selo} ${painel.seloAmbar}`}>
        Aberta · falta quórum (&lt; {minimoAlunos})
      </span>
    )
  }
  return <span className={`${painel.selo} ${painel.seloVerde}`}>Aberta · quórum atingido</span>
}
