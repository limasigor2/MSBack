import assert from 'node:assert/strict'
import { afterEach, mock, test } from 'node:test'
import { loadService } from './load-service.mjs'

const { getSessionRoles, login, LoginError } = await loadService('../src/services/auth.ts')

afterEach(() => mock.restoreAll())

test('identifica os perfis no token para selecionar a interface', () => {
  const token = (claims) => `header.${Buffer.from(JSON.stringify(claims)).toString('base64url')}.signature`
  assert.deepEqual(getSessionRoles(token({ roles: ['ADMIN'] })), ['ADMIN'])
  assert.deepEqual(getSessionRoles(token({ roles: ['MANAGER'] })), ['MANAGER'])
  assert.deepEqual(getSessionRoles(token({ roles: ['EMPLOYEE'] })), ['EMPLOYEE'])
})

test('não identifica como administrador tokens malformados ou sem perfis válidos', () => {
  const token = (claims) => `header.${Buffer.from(JSON.stringify(claims)).toString('base64url')}.signature`
  assert.equal(getSessionRoles('token-invalido'), null)
  assert.equal(getSessionRoles('header.%%%%.signature'), null)
  assert.equal(getSessionRoles(token({})), null)
  assert.equal(getSessionRoles(token({ roles: 'ADMIN' })), null)
  assert.equal(getSessionRoles(token({ roles: ['ADMIN', 1] })), null)
  assert.equal(getSessionRoles(token({ roles: [] })), null)
})

test('envia as credenciais e recebe uma sessão Bearer', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () =>
    Response.json({ accessToken: 'token-ficticio', tokenType: 'Bearer', expiresIn: 900 }),
  )
  const startedAt = Date.now()
  const session = await login('teste@example.com', 'senha-ficticia')

  assert.equal(fetchMock.mock.calls[0].arguments[0], '/api/auth/login')
  const options = fetchMock.mock.calls[0].arguments[1]
  assert.equal(options.method, 'POST')
  assert.deepEqual(JSON.parse(options.body), {
    email: 'teste@example.com',
    password: 'senha-ficticia',
  })
  assert.equal(session.accessToken, 'token-ficticio')
  assert.equal(session.tokenType, 'Bearer')
  assert.ok(session.expiresAt >= startedAt + 900_000)
})

test('trata credenciais inválidas e indisponibilidade da API', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => new Response(null, { status: 401 }))
  await assert.rejects(login('teste@example.com', 'senha'), {
    name: 'LoginError',
    message: 'E-mail ou senha inválidos.',
  })

  fetchMock.mock.mockImplementation(async () => {
    throw new TypeError('Network error')
  })
  await assert.rejects(login('teste@example.com', 'senha'), {
    name: 'LoginError',
    message: 'Não foi possível conectar à API. Verifique sua conexão e tente novamente.',
  })
})

test('rejeita uma resposta de sucesso sem token válido', async () => {
  mock.method(globalThis, 'fetch', async () =>
    Response.json({ accessToken: '', tokenType: 'Bearer', expiresIn: 900 }),
  )
  await assert.rejects(login('teste@example.com', 'senha'), (error) =>
    error instanceof LoginError &&
    error.message === 'A API retornou uma resposta de autenticação inválida.',
  )
})
