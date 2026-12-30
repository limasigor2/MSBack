export interface AuthSession {
  accessToken: string
  tokenType: 'Bearer'
  expiresAt: number
}

export class LoginError extends Error {
  constructor(message: string) {
    super(message)
    this.name = 'LoginError'
  }
}

// JWT claims are used only to select the interface; the API enforces authorization.
export function getSessionRoles(accessToken: string): string[] | null {
  const parts = accessToken.split('.')
  if (parts.length !== 3 || !parts[1] || !/^[A-Za-z0-9_-]+$/.test(parts[1])) {
    return null
  }

  try {
    const encoded = parts[1].replace(/-/g, '+').replace(/_/g, '/')
    const decoded = atob(encoded)
    const bytes = Uint8Array.from(decoded, (character) => character.charCodeAt(0))
    const claims: unknown = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes))
    if (
      typeof claims !== 'object' ||
      claims === null ||
      !('roles' in claims) ||
      !Array.isArray(claims.roles) ||
      claims.roles.length === 0 ||
      !claims.roles.every((role: unknown) => typeof role === 'string')
    ) {
      return null
    }
    return claims.roles
  } catch {
    return null
  }
}

export async function login(email: string, password: string): Promise<AuthSession> {
  const requestedAt = Date.now()
  let response: Response

  try {
    response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify({ email, password }),
    })
  } catch {
    throw new LoginError('Não foi possível conectar à API. Verifique sua conexão e tente novamente.')
  }

  if (response.status === 401) {
    throw new LoginError('E-mail ou senha inválidos.')
  }

  if (response.status === 400) {
    throw new LoginError('Confira os dados informados e tente novamente.')
  }

  if (!response.ok) {
    throw new LoginError('Não foi possível entrar no momento. Tente novamente mais tarde.')
  }

  let data: unknown
  try {
    data = await response.json()
  } catch {
    throw new LoginError('A API retornou uma resposta de autenticação inválida.')
  }

  if (
    typeof data !== 'object' ||
    data === null ||
    !('accessToken' in data) ||
    typeof data.accessToken !== 'string' ||
    !data.accessToken.trim() ||
    !('tokenType' in data) ||
    data.tokenType !== 'Bearer' ||
    !('expiresIn' in data) ||
    typeof data.expiresIn !== 'number' ||
    !Number.isSafeInteger(data.expiresIn) ||
    data.expiresIn <= 0 ||
    !Number.isSafeInteger(requestedAt + data.expiresIn * 1000)
  ) {
    throw new LoginError('A API retornou uma resposta de autenticação inválida.')
  }

  const expiresAt = requestedAt + data.expiresIn * 1000
  if (expiresAt <= Date.now()) {
    throw new LoginError('A sessão recebida já expirou. Tente entrar novamente.')
  }

  return { accessToken: data.accessToken, tokenType: data.tokenType, expiresAt }
}
