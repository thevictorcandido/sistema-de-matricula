import { expect, test } from '@playwright/test'

// Os três perfis compartilham a mesma API em memória: a ordem importa (a secretaria encerra o período por último).
test.describe.configure({ mode: 'serial' })

async function entrar(page, login) {
  await page.goto('/entrar')
  await page.getByLabel('Usuário').fill(login)
  await page.getByLabel('Senha').fill('senha123')
  await page.getByRole('button', { name: 'Entrar', exact: true }).click()
}

function vigiarConsole(page) {
  const erros = []
  page.on('console', (msg) => {
    if (msg.type() === 'error') erros.push(msg.text())
  })
  page.on('pageerror', (err) => erros.push(err.message))
  return erros
}

test('sem sessão, qualquer rota interna volta para Entrar e a API responde 401', async ({
  page,
  request,
}) => {
  await page.goto('/matricula')
  await expect(page.getByRole('heading', { name: 'Entrar' })).toBeVisible()

  const resposta = await request.get('/api/cobrancas/minhas')
  expect(resposta.status()).toBe(401)
})

test('servidor de desenvolvimento não expõe .env nem .git', async ({ request }) => {
  for (const caminho of ['/.env', '/.git/config', '/backend/.env']) {
    const resposta = await request.get(caminho)
    const corpo = await resposta.text()
    expect(corpo).not.toContain('MONGODB_URI')
    expect(corpo).not.toContain('[core]')
  }
})

test('aluno matricula-se como 1ª opção, recebe protocolo de cobrança e cancela', async ({
  page,
}) => {
  await entrar(page, 'lucas')
  await expect(page.getByRole('heading', { name: /Matrícula do semestre 2027-1/ })).toBeVisible()
  const erros = vigiarConsole(page)

  const painel = page.getByRole('complementary', { name: 'Minha matrícula 4 + 2' })
  await expect(painel.getByText('2 de 4')).toBeVisible()

  const linha = page.getByRole('row', { name: /ESW201/ })
  await linha.getByRole('button', { name: '+ 1ª opção' }).click()

  await expect(page.getByRole('status')).toContainText('COB-20271-')
  await expect(painel.getByText('3 de 4')).toBeVisible()
  await expect(linha.getByRole('button', { name: 'Matriculado' })).toBeDisabled()

  await painel.getByRole('button', { name: 'Cancelar matrícula em ESW201' }).click()
  await expect(page.getByRole('status')).toContainText('Matrícula cancelada')
  await expect(painel.getByText('2 de 4')).toBeVisible()

  await page.getByRole('link', { name: 'Comprovante e cobranças' }).click()
  await expect(page.getByRole('heading', { name: /Comprovante/ })).toBeVisible()
  await expect(page.getByText(/Cancelamento de matrícula em ESW201/)).toBeVisible()

  expect(erros).toEqual([])
})

test('aluno não acessa área da secretaria', async ({ page }) => {
  await entrar(page, 'lucas')
  await expect(page.getByRole('heading', { name: /Matrícula do semestre/ })).toBeVisible()
  await page.goto('/secretaria/curriculo')
  await expect(
    page.getByRole('heading', { name: 'Você não tem acesso a esta página' }),
  ).toBeVisible()
})

test('professor vê a lista nominal de alunos matriculados na turma', async ({ page }) => {
  await entrar(page, 'aramuni')
  await expect(page.getByRole('heading', { name: 'Minhas disciplinas' })).toBeVisible()
  const erros = vigiarConsole(page)

  await page.getByRole('button', { name: /ESW204/ }).click()
  const tabela = page.getByRole('table')
  await expect(tabela.getByText('3 aluno(s) matriculado(s)')).toBeVisible()
  await expect(tabela.getByText('Lucas Andrade')).toBeVisible()
  await expect(tabela.getByText('Gabriel Tavares')).toBeVisible()
  await expect(tabela.getByText('Alternativa (optativa)')).toBeVisible()

  expect(erros).toEqual([])
})

test('nenhuma tela principal rola na horizontal em celular de 390px', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 })
  const telas = [
    ['lucas', ['/matricula', '/comprovante']],
    ['aramuni', ['/professor/disciplinas']],
    ['secretaria', ['/secretaria/curriculo', '/secretaria/cursos', '/secretaria/usuarios']],
  ]
  for (const [login, rotas] of telas) {
    await entrar(page, login)
    await expect(page).not.toHaveURL(/\/entrar/)
    for (const rota of rotas) {
      await page.goto(rota)
      await page.waitForLoadState('networkidle')
      const excesso = await page.evaluate(
        () => document.documentElement.scrollWidth - document.documentElement.clientWidth,
      )
      expect(excesso, `rolagem horizontal em ${rota}`).toBeLessThanOrEqual(0)
    }
    await page.context().clearCookies()
  }
})

test('secretaria encerra o período: turma com 3 fica ativa e com 2 é cancelada', async ({
  page,
}) => {
  await entrar(page, 'secretaria')
  await expect(page.getByRole('heading', { name: /Currículo e período/ })).toBeVisible()
  const erros = vigiarConsole(page)

  await page.getByRole('button', { name: 'Encerrar período e consolidar' }).click()
  const dialogo = page.getByRole('dialog', { name: 'Confirmar encerramento do período' })
  await expect(dialogo).toBeVisible()
  await dialogo.getByRole('button', { name: 'Confirmar encerramento' }).click()

  await expect(page.getByRole('status')).toContainText('sistema de cobranças notificado')
  await expect(page.getByRole('row', { name: /ESW204/ })).toContainText('Ativa no semestre')
  await expect(page.getByRole('row', { name: /ESW211/ })).toContainText('Cancelada')

  await page.getByRole('link', { name: 'Cobranças notificadas' }).click()
  await expect(page.getByText(/Consolidação de encerramento/).first()).toBeVisible()

  expect(erros).toEqual([])
})
