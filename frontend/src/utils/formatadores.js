const formatadorMoeda = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

export function formatarMoeda(valor) {
  const numero = Number(valor ?? 0)
  return formatadorMoeda.format(Number.isFinite(numero) ? numero : 0)
}

export function formatarData(isoDate) {
  if (!isoDate) return '—'
  const partes = String(isoDate).slice(0, 10).split('-')
  if (partes.length !== 3) return String(isoDate)
  return `${partes[2]}/${partes[1]}/${partes[0]}`
}

export function formatarDataHora(isoInstant) {
  if (!isoInstant) return '—'
  const data = new Date(isoInstant)
  if (Number.isNaN(data.getTime())) return String(isoInstant)
  return new Intl.DateTimeFormat('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
  }).format(data)
}
