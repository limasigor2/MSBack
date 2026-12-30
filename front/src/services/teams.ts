export interface TeamSummary {
  id: number
  name: string
  active: boolean
}

export interface TeamPerson {
  id: number
  name: string
  email: string
  active: boolean
}

export interface Team extends TeamSummary {
  managers: TeamPerson[]
  employees: TeamPerson[]
}

export interface Employee {
  id: number
  name: string
  email: string
  phone: string
}

export class TeamError extends Error {
  readonly status?: number

  constructor(message: string, status?: number) {
    super(message)
    this.name = 'TeamError'
    this.status = status
  }
}

const errorMessages: Record<number, string> = {
  400: 'A operação não é válida. Atualize os dados e tente novamente.',
  401: 'Sua sessão não é mais válida. Entre novamente.',
  403: 'Você não tem permissão para esta operação.',
  404: 'Registro não encontrado. Atualize os dados e tente novamente.',
}

const unconfirmedMessage =
  'Não foi possível concluir a operação. Atualize a página e confira os dados antes de tentar novamente.'

async function request(
  url: string,
  accessToken: string,
  { method = 'GET', body, signal }: { method?: string; body?: unknown; signal?: AbortSignal } = {},
): Promise<Response> {
  let response: Response

  try {
    response = await fetch(url, {
      method,
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${accessToken}`,
        ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
      },
      body: body === undefined ? undefined : JSON.stringify(body),
      signal,
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new TeamError(unconfirmedMessage)
  }

  if (!response.ok) {
    throw new TeamError(errorMessages[response.status] ?? unconfirmedMessage, response.status)
  }
  return response
}

async function readJson<T>(response: Response): Promise<T> {
  try {
    return (await response.json()) as T
  } catch {
    throw new TeamError(unconfirmedMessage, response.status)
  }
}

export async function listTeams(accessToken: string, signal?: AbortSignal) {
  return readJson<TeamSummary[]>(await request('/api/teams', accessToken, { signal }))
}

export async function getTeam(id: number, accessToken: string, signal?: AbortSignal) {
  const team = await readJson<Team>(await request(`/api/teams/${id}`, accessToken, { signal }))
  if (!Array.isArray(team.employees) || !Array.isArray(team.managers)) {
    throw new TeamError('A API não retornou os membros do time. Verifique se o backend está atualizado.')
  }
  return team
}

export async function createTeam(name: string, accessToken: string) {
  return readJson<Team>(
    await request('/api/teams', accessToken, { method: 'POST', body: { name } }),
  )
}

export async function renameTeam(id: number, name: string, accessToken: string) {
  return readJson<Team>(
    await request(`/api/teams/${id}`, accessToken, { method: 'PUT', body: { name } }),
  )
}

export async function deleteTeam(id: number, accessToken: string) {
  await request(`/api/teams/${id}`, accessToken, { method: 'DELETE' })
}

export async function removeEmployee(teamId: number, employeeId: number, accessToken: string) {
  await request(`/api/teams/${teamId}/employees/${employeeId}`, accessToken, { method: 'DELETE' })
}

// A API vincula uma pessoa por chamada; em caso de falha, parte das inclusões pode ter sido salva.
export async function addEmployees(teamId: number, employeeIds: number[], accessToken: string) {
  for (const employeeId of employeeIds) {
    await request(`/api/teams/${teamId}/employees/${employeeId}`, accessToken, { method: 'POST' })
  }
}

export async function searchEmployees(search: string, accessToken: string, signal?: AbortSignal) {  const query = new URLSearchParams({ search })
  return readJson<Employee[]>(
    await request(`/api/employees/lookup?${query}`, accessToken, { signal }),
  )
}
