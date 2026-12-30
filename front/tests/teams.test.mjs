import assert from 'node:assert/strict'
import { afterEach, mock, test } from 'node:test'
import { loadService } from './load-service.mjs'

const { addEmployees, getTeam, removeEmployee, searchEmployees, TeamError } =
  await loadService('../src/services/teams.ts')

afterEach(() => mock.restoreAll())

test('inclui, remove e busca funcionários com token Bearer', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async (_url, { method }) =>
    method === 'DELETE' ? new Response(null, { status: 204 }) : Response.json([]),
  )
  await addEmployees(3, [7, 8], 'token-ficticio')
  await removeEmployee(3, 9, 'token-ficticio')
  await searchEmployees('ana & bia', 'token-ficticio')

  const calls = fetchMock.mock.calls.map(({ arguments: [url, options] }) => [options.method, url])
  assert.deepEqual(calls, [
    ['POST', '/api/teams/3/employees/7'],
    ['POST', '/api/teams/3/employees/8'],
    ['DELETE', '/api/teams/3/employees/9'],
    ['GET', '/api/employees/lookup?search=ana+%26+bia'],
  ])
  assert.equal(fetchMock.mock.calls[0].arguments[1].headers.Authorization, 'Bearer token-ficticio')
})

test('interrompe as inclusões na primeira falha', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => new Response(null, { status: 400 }))
  await assert.rejects(addEmployees(3, [7, 8], 'token-ficticio'), TeamError)
  assert.equal(fetchMock.mock.callCount(), 1)
})

test('rejeita erros da API e respostas sem a lista de membros', async () => {
  const fetchMock = mock.method(globalThis, 'fetch', async () => new Response(null, { status: 403 }))
  await assert.rejects(getTeam(3, 'token-ficticio'), (error) =>
    error instanceof TeamError && error.status === 403,
  )
  fetchMock.mock.mockImplementation(async () => Response.json({ id: 3, name: 'A', active: true }))
  await assert.rejects(getTeam(3, 'token-ficticio'), TeamError)
})
