import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../App.jsx'

describe('EntrarPage', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('autentica usuário e navega para a área do perfil correspondente', async () => {
    const user = userEvent.setup()
    vi.stubGlobal(
      'fetch',
      vi.fn((url) => {
        if (url === '/api/auth/me') {
          return Promise.resolve({
            ok: false,
            status: 401,
            text: () => Promise.resolve(JSON.stringify({ mensagem: 'Sessão não autenticada.' })),
          })
        }
        if (url === '/api/auth/login') {
          return Promise.resolve({
            ok: true,
            status: 200,
            text: () =>
              Promise.resolve(
                JSON.stringify({
                  id: 'u1',
                  login: 'secretaria',
                  nome: 'Ana Paula Martins',
                  perfil: 'SECRETARIA',
                  setor: 'Secretaria Acadêmica Geral',
                }),
              ),
          })
        }
        return Promise.resolve({ ok: true, status: 200, text: () => Promise.resolve('[]') })
      }),
    )

    render(
      <MemoryRouter initialEntries={['/entrar']}>
        <App />
      </MemoryRouter>,
    )

    await screen.findByRole('heading', { name: 'Entrar' })
    await user.type(screen.getByLabelText('Usuário'), 'secretaria')
    await user.type(screen.getByLabelText('Senha'), 'senha123')
    await user.click(screen.getByRole('button', { name: 'Entrar' }))

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Currículo e período/i })).toBeInTheDocument()
    })
  })

  it('exibe mensagem genérica quando credenciais são inválidas', async () => {
    const user = userEvent.setup()
    vi.stubGlobal(
      'fetch',
      vi.fn((url) => {
        if (url === '/api/auth/login') {
          return Promise.resolve({
            ok: false,
            status: 401,
            text: () =>
              Promise.resolve(JSON.stringify({ mensagem: 'Usuário ou senha incorretos.' })),
          })
        }
        return Promise.resolve({
          ok: false,
          status: 401,
          text: () => Promise.resolve(JSON.stringify({ mensagem: 'Sessão não autenticada.' })),
        })
      }),
    )

    render(
      <MemoryRouter initialEntries={['/entrar']}>
        <App />
      </MemoryRouter>,
    )

    await screen.findByRole('heading', { name: 'Entrar' })
    await user.type(screen.getByLabelText('Usuário'), 'lucas')
    await user.type(screen.getByLabelText('Senha'), 'errada')
    await user.click(screen.getByRole('button', { name: 'Entrar' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Usuário ou senha incorretos.')
  })
})
