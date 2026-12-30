import assert from 'node:assert/strict'
import { afterEach, mock, test } from 'node:test'
import { loadService } from './load-service.mjs'

const { createPerson, PersonError } = await loadService('../src/services/people.ts')
const person = { name: 'Ana Silva', email: 'ana@example.com', phone: '555-0100' }

afterEach(() => mock.restoreAll())

test('cadastra no endpoint do perfil com token Bearer e os campos do contrato', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => new Response(null, { status: 201 }))
  const controller = new AbortController()
  await createPerson('MANAGER', person, 'token-ficticio', controller.signal)
  await createPerson('EMPLOYEE', person, 'token-ficticio')

  const [url, options] = fetchMock.mock.calls[0].arguments
  assert.equal(url, '/api/admin/managers')
  assert.equal(fetchMock.mock.calls[1].arguments[0], '/api/admin/employees')
  assert.equal(options.method, 'POST')
  assert.equal(options.headers.Authorization, 'Bearer token-ficticio')
  assert.equal(options.headers['Content-Type'], 'application/json')
  assert.deepEqual(JSON.parse(options.body), person)
  assert.equal(options.signal, controller.signal)
})

test('trata erros previstos pela API sem indicar sucesso', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => new Response(null, { status: 400 }))
  for (const [status, message] of [
    [400, 'Confira os dados informados e tente novamente.'],
    [401, 'Sua sessão não é mais válida. Entre novamente.'],
    [403, 'Você não tem permissão para cadastrar pessoas.'],
    [409, 'Já existe uma pessoa cadastrada com este e-mail.'],
  ]) {
    fetchMock.mock.mockImplementation(async () => new Response(null, { status }))
    await assert.rejects(createPerson('EMPLOYEE', person, 'token-ficticio'), (error) =>
      error instanceof PersonError && error.status === status && error.message === message,
    )
  }
})

test('não confirma cadastro quando há falha de rede ou resposta inesperada', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => {
    throw new TypeError('Network error')
  })
  const message = 'Não foi possível confirmar o cadastro. Verifique se a pessoa já foi criada antes de tentar novamente.'
  await assert.rejects(createPerson('EMPLOYEE', person, 'token-ficticio'), { name: 'PersonError', message })
  fetchMock.mock.mockImplementation(async () => new Response(null, { status: 500 }))
  await assert.rejects(createPerson('EMPLOYEE', person, 'token-ficticio'), { name: 'PersonError', message })
})
