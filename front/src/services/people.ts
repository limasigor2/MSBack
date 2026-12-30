export type PersonRole = 'MANAGER' | 'EMPLOYEE'

export interface PersonRequest {
  name: string
  email: string
  phone: string
}

export class PersonError extends Error {
  readonly status?: number

  constructor(message: string, status?: number) {
    super(message)
    this.name = 'PersonError'
    this.status = status
  }
}

const endpoints: Record<PersonRole, string> = {
  MANAGER: '/api/admin/managers',
  EMPLOYEE: '/api/admin/employees',
}

const unconfirmedMessage =
  'Não foi possível confirmar o cadastro. Verifique se a pessoa já foi criada antes de tentar novamente.'

export async function createPerson(
  role: PersonRole,
  person: PersonRequest,
  accessToken: string,
  signal?: AbortSignal,
): Promise<void> {
  let response: Response

  try {
    response = await fetch(endpoints[role], {
      method: 'POST',
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        Authorization: `Bearer ${accessToken}`,
      },
      body: JSON.stringify(person),
      signal,
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new PersonError(unconfirmedMessage)
  }

  switch (response.status) {
    case 201:
      return
    case 400:
      throw new PersonError('Confira os dados informados e tente novamente.', 400)
    case 401:
      throw new PersonError('Sua sessão não é mais válida. Entre novamente.', 401)
    case 403:
      throw new PersonError('Você não tem permissão para cadastrar pessoas.', 403)
    case 409:
      throw new PersonError('Já existe uma pessoa cadastrada com este e-mail.', 409)
    default:
      throw new PersonError(unconfirmedMessage, response.status)
  }
}
