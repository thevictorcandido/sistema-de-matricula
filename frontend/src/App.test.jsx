import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import App from './App.jsx'

describe('App', () => {
  it('exibe o título inicial do sistema', () => {
    render(
      <MemoryRouter>
        <App />
      </MemoryRouter>,
    )
    expect(screen.getByRole('heading', { name: /Sistema de Matrículas/i })).toBeInTheDocument()
  })
})
