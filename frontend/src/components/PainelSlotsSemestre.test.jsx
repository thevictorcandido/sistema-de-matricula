import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import PainelSlotsSemestre from './PainelSlotsSemestre.jsx'

describe('PainelSlotsSemestre', () => {
  it('exibe os 4 espaços obrigatórios, 2 optativos e aciona cancelamento no período aberto', async () => {
    const user = userEvent.setup()
    const aoCancelar = vi.fn()

    render(
      <PainelSlotsSemestre
        semestreCodigo="2027-1"
        periodoAberto={true}
        itens={[
          {
            ofertaDisciplinaId: 'of-1',
            disciplinaCodigo: 'ESW204',
            disciplinaNome: 'Aplicações Web',
            creditos: 4,
            valor: 540,
            tipoOpcao: 'OBRIGATORIA',
            status: 'MATRICULADA',
          },
          {
            ofertaDisciplinaId: 'of-2',
            disciplinaCodigo: 'CCO301',
            disciplinaNome: 'Inteligência Artificial',
            creditos: 4,
            valor: 540,
            tipoOpcao: 'OPTATIVA',
            status: 'MATRICULADA',
          },
        ]}
        totalCreditos={8}
        valorPrevisto={1080}
        ultimoProtocoloCobranca="COB-20271-ABCD1234"
        aoCancelar={aoCancelar}
      />,
    )

    expect(screen.getByText('1 de 4')).toBeInTheDocument()
    expect(screen.getByText('1 de 2')).toBeInTheDocument()
    expect(screen.getByText('COB-20271-ABCD1234')).toBeInTheDocument()
    expect(screen.getByText('2º espaço obrigatório disponível')).toBeInTheDocument()

    const botoesCancelar = screen.getAllByRole('button', { name: 'Cancelar' })
    await user.click(botoesCancelar[0])
    expect(aoCancelar).toHaveBeenCalledWith('of-1')
  })
})
