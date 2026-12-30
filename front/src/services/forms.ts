export type QuestionType =
  | 'MULTIPLE_CHOICE'
  | 'SINGLE_CHOICE'
  | 'IMAGE'
  | 'STARS'
  | 'SEVERITY'
  | 'TEXT'

export interface FormImage {
  mediaType: 'image/jpeg' | 'image/png'
  dataBase64: string
}

export interface FormOption {
  id: string
  label: string
}

export interface FormQuestion {
  id: string
  type: QuestionType
  prompt: string
  promptImage: FormImage | null
  answerImage: FormImage | null
  required: boolean
  options: FormOption[]
  scaleLabels: string[]
}

export interface FormSection {
  id: string
  title: string
  questions: FormQuestion[]
}

export interface FormDocument {
  title: string
  description: string
  sections: FormSection[]
}

export interface FormSummary {
  id: string
  title: string
  status: 'DRAFT'
}

export interface FormDraft {
  id: string
  teamId: number
  status: 'DRAFT'
  document: FormDocument
}

export class FormError extends Error {
  readonly status?: number
  readonly code?: string

  constructor(message: string, status?: number, code?: string) {
    super(message)
    this.name = 'FormError'
    this.status = status
    this.code = code
  }
}

async function request(
  url: string,
  accessToken: string,
  options: { method?: string; body?: unknown; headers?: Record<string, string>; signal?: AbortSignal } = {},
) {
  let response: Response
  try {
    response = await fetch(url, {
      method: options.method ?? 'GET',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${accessToken}`,
        ...(options.body === undefined ? {} : { 'Content-Type': 'application/json' }),
        ...options.headers,
      },
      body: options.body === undefined ? undefined : JSON.stringify({ document: options.body }),
      signal: options.signal,
    })
  } catch (error) {
    if (options.signal?.aborted) throw error
    throw new FormError('Não foi possível concluir a operação. Sua edição continua na tela.')
  }

  if (!response.ok) {
    let code: string | undefined
    let message = 'Não foi possível concluir a operação.'
    try {
      const body = await response.json() as { error?: string; message?: string }
      code = body.error
      message = body.message ?? message
    } catch {
      // Keep the generic message for non-JSON failures.
    }
    throw new FormError(message, response.status, code)
  }
  return response
}

export async function listForms(teamId: number, accessToken: string, signal?: AbortSignal) {
  const response = await request(`/api/teams/${teamId}/forms`, accessToken, { signal })
  return await response.json() as FormSummary[]
}

export async function getDraft(teamId: number, formId: string, accessToken: string, signal?: AbortSignal) {
  const response = await request(
    `/api/teams/${teamId}/forms/${formId}/draft`,
    accessToken,
    { signal },
  )
  const draft = await response.json() as FormDraft
  const etag = response.headers.get('ETag')
  if (!etag) throw new FormError('A API não retornou a versão atual do rascunho.')
  return { draft, etag }
}

export async function saveDraft(
  teamId: number,
  formId: string,
  document: FormDocument,
  accessToken: string,
  precondition: { type: 'create' } | { type: 'update'; etag: string },
) {
  const header: Record<string, string> = precondition.type === 'create'
    ? { 'If-None-Match': '*' }
    : { 'If-Match': precondition.etag }
  const response = await request(
    `/api/teams/${teamId}/forms/${formId}/draft`,
    accessToken,
    { method: 'PUT', body: document, headers: header },
  )
  let draft: FormDraft
  try {
    draft = await response.json() as FormDraft
  } catch {
    throw new FormError('A resposta do salvamento não pôde ser confirmada.')
  }
  const etag = response.headers.get('ETag')
  if (!etag) throw new FormError('A API não confirmou a versão salva do rascunho.')
  return { draft, etag }
}
