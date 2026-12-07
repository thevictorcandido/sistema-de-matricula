import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import ReguaVagas from './ReguaVagas.jsx'

describe('ReguaVagas', () => {
  it('mostra quantos alunos faltam quando abaixo do quórum mínimo de 3', () => {
    render(<ReguaVagas total={2} minimo={3} maximo={60} />)
    expect(screen.getByLabelText(/Ocupação da turma: 2 de 60/i)).toBeInTheDocument()
    expect(screen.getByText('2/60')).toBeInTheDocument()
    expect(screen.getByText('faltam 1')).toBeInTheDocument()
  })

  it('indica encerramento ao atingir 60 vagas', () => {
    render(<ReguaVagas total={60} minimo={3} maximo={60} />)
    expect(screen.getByText('60/60')).toBeInTheDocument()
    expect(screen.getByText('encerrada')).toBeInTheDocument()
  })
})
