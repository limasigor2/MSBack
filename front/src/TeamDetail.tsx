import { useEffect, useRef, useState, type FormEvent } from 'react'
import {
  addEmployees,
  deleteTeam,
  getTeam,
  removeEmployee,
  renameTeam,
  searchEmployees,
  TeamError,
  type Employee,
  type Team,
  type TeamSummary,
} from './services/teams'
import FormEditor from './FormEditor'
import { FormError, listForms, type FormSummary } from './services/forms'

interface TeamDetailProps {
  summary: TeamSummary
  accessToken: string
  onBack: () => void
  onChange: (team: TeamSummary) => void
  onSessionInvalid: () => void
  // A gestão de funcionários é exclusiva de gerentes; a API a nega à administração.
  formsOnly?: boolean
}

function TeamDetail({ summary, accessToken, onBack, onChange, onSessionInvalid, formsOnly = false }: TeamDetailProps) {
  const { id } = summary
  const [team, setTeam] = useState<Team | null>(null)
  const [employees, setEmployees] = useState<Employee[] | null>(null)
  const [selected, setSelected] = useState<Set<number>>(new Set())
  const [search, setSearch] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [isBusy, setIsBusy] = useState(false)
  const [forms, setForms] = useState<FormSummary[] | null>(null)
  const [formsError, setFormsError] = useState('')
  const [view, setView] = useState<'detail' | 'forms' | 'editor'>('detail')
  const [editorFormId, setEditorFormId] = useState<string | undefined>()
  const formsRequest = useRef<AbortController | null>(null)
  const busy = useRef(false)
  const sessionInvalid = useRef(onSessionInvalid)

  useEffect(() => {
    sessionInvalid.current = onSessionInvalid
  })

  function showError(cause: unknown) {
    if (cause instanceof TeamError && cause.status === 401) {
      sessionInvalid.current()
      return
    }
    setError(cause instanceof TeamError ? cause.message : 'Ocorreu um erro inesperado.')
  }

  useEffect(() => {
    if (!summary.active || formsOnly) return

    const controller = new AbortController()
    Promise.all([
      getTeam(id, accessToken, controller.signal),
      searchEmployees('', accessToken, controller.signal),
    ])
      .then(([loadedTeam, loadedEmployees]) => {
        setTeam(loadedTeam)
        setEmployees(loadedEmployees)
      })
      .catch((cause) => {
        if (!controller.signal.aborted) showError(cause)
      })
    return () => controller.abort()
  }, [id, summary.active, formsOnly, accessToken])

  useEffect(() => {
    refreshForms()
    return () => formsRequest.current?.abort()
  }, [id, summary.active, accessToken])

  function refreshForms() {
    formsRequest.current?.abort()
    const controller = new AbortController()
    formsRequest.current = controller
    setFormsError('')
    listForms(id, accessToken, controller.signal)
      .then(setForms)
      .catch((cause) => {
        if (!controller.signal.aborted) {
          if (cause instanceof FormError && cause.status === 401) {
            sessionInvalid.current()
            return
          }
          setFormsError(cause instanceof Error ? cause.message : 'Não foi possível carregar os formulários.')
        }
      })
  }

  const memberIds = new Set(team?.employees.map((employee) => employee.id))
  const candidates = (employees ?? []).filter((employee) => !memberIds.has(employee.id))
  const toAdd = candidates.filter((employee) => selected.has(employee.id)).map((employee) => employee.id)

  const term = search.trim().toLocaleLowerCase('pt-BR')
  // Os já selecionados continuam visíveis para não se perderem ao mudar a pesquisa.
  const results = candidates
    .filter(
      (employee) =>
        selected.has(employee.id) ||
        (term !== '' &&
          [employee.name, employee.email, employee.phone].some((value) =>
            value.toLocaleLowerCase('pt-BR').includes(term),
          )),
    )
    .sort((a, b) => a.name.localeCompare(b.name, 'pt-BR'))

  async function run(action: () => Promise<void>) {
    if (busy.current) return

    busy.current = true
    setIsBusy(true)
    setError('')
    setSuccess('')
    try {
      await action()
    } catch (cause) {
      showError(cause)
    } finally {
      busy.current = false
      setIsBusy(false)
    }
  }

  function handleRename(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const name = String(new FormData(event.currentTarget).get('name') ?? '').trim()
    if (!name) {
      setError('Informe o nome do time.')
      return
    }
    run(async () => {
      const updated = await renameTeam(id, name, accessToken)
      setTeam(updated)
      onChange({ id, name: updated.name, active: updated.active })
    })
  }

  function handleDelete() {
    if (!window.confirm(`Excluir o time "${summary.name}"? Somente um administrador poderá restaurá-lo.`)) {
      return
    }
    run(async () => {
      await deleteTeam(id, accessToken)
      onChange({ ...summary, active: false })
    })
  }

  function handleToggle(employeeId: number) {
    const next = new Set(selected)
    if (!next.delete(employeeId)) next.add(employeeId)
    setSelected(next)
    setSuccess('')
  }

  function handleSave() {
    run(async () => {
      try {
        await addEmployees(id, toAdd, accessToken)
      } catch (cause) {
        // Recarrega para refletir o que foi salvo, mantendo a seleção para nova tentativa.
        if (!(cause instanceof TeamError && cause.status === 401)) {
          await getTeam(id, accessToken).then(setTeam, () => {})
        }
        throw cause
      }
      setTeam(await getTeam(id, accessToken))
      setSelected(new Set())
      setSearch('')
      setSuccess('Time salvo com sucesso.')
    })
  }

  function handleRemove(employeeId: number, name: string) {
    if (!window.confirm(`Remover ${name} deste time?`)) return
    run(async () => {
      await removeEmployee(id, employeeId, accessToken)
      setTeam((current) =>
        current && {
          ...current,
          employees: current.employees.filter((employee) => employee.id !== employeeId),
        },
      )
      setSuccess(`${name} foi removido do time.`)
    })
  }

  function handleBack() {
    if (toAdd.length === 0 || window.confirm('Sair sem salvar os funcionários selecionados?')) onBack()
  }

  const backButton = (
    <button className="team-back" type="button" onClick={handleBack} disabled={isBusy}>
      ← Meus times
    </button>
  )

  if (view === 'editor') {
    return (
      <FormEditor
        teamId={id}
        teamName={summary.name}
        accessToken={accessToken}
        formId={editorFormId}
        onBack={() => {
          refreshForms()
          setView('forms')
        }}
        onSessionInvalid={onSessionInvalid}
      />
    )
  }

  if (view === 'forms') {
    return (
      <main className="team-forms-page">
        <button type="button" className="team-back" onClick={() => setView('detail')}>← Detalhes do time</button>
        <div className="admin-heading">
          <p className="admin-eyebrow">GESTÃO / TIMES / FORMULÁRIOS</p>
          <h1>Formulários de {summary.name}</h1>
        </div>
        <p className="manager-message manager-message--error team-error" role="alert">{formsError}</p>
        <section className="manager-card team-section" aria-labelledby="forms-list-title">
          <div className="team-forms-heading">
            <h2 id="forms-list-title">Rascunhos</h2>
            {summary.active && (
              <button type="button" className="team-button" onClick={() => {
                setEditorFormId(undefined)
                setView('editor')
              }}>Novo formulário</button>
            )}
          </div>
          {!forms ? (
            !formsError && <p className="team-muted">Carregando formulários...</p>
          ) : forms.length === 0 ? (
            <p className="team-muted">Nenhum formulário nesta equipe.</p>
          ) : (
            <ul className="team-list">
              {forms.map((form) => (
                <li key={form.id}>
                  <button type="button" onClick={() => {
                    setEditorFormId(form.id)
                    setView('editor')
                  }}>
                    <span>{form.title}</span>
                    <small>Rascunho →</small>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>
      </main>
    )
  }

  if (!summary.active || formsOnly) {
    return (
      <>
        {backButton}
        <section className="manager-card">
          <h1 className="team-title">{summary.name}</h1>
          {!summary.active && (
            <p className="team-muted">
              Este time foi excluído. Somente um administrador pode restaurá-lo.
            </p>
          )}
          <button type="button" className="team-button" onClick={() => setView('forms')}>
            Ver formulários
          </button>
        </section>
      </>
    )
  }

  return (
    <>
      {backButton}
      <div className="admin-heading">
        <p className="admin-eyebrow">GESTÃO / TIMES / DETALHES</p>
        <h1 className="team-title">{summary.name}</h1>
      </div>

      <p className="manager-message manager-message--error team-error" role="alert">
        {error}
      </p>

      {!team || !employees ? (
        !error && <p className="team-muted">Carregando time...</p>
      ) : (
        <div className="team-detail">
          <section className="manager-card team-section" aria-label="Dados do time">
            <form className="team-inline-form" onSubmit={handleRename}>
              <div className="field">
                <label htmlFor="team-name">Nome do time</label>
                <div className="input-wrap">
                  <input id="team-name" name="name" defaultValue={team.name} disabled={isBusy} required />
                </div>
              </div>
              <button className="team-button" type="submit" disabled={isBusy}>
                Renomear
              </button>
              <button
                className="team-button team-button--danger"
                type="button"
                onClick={handleDelete}
                disabled={isBusy}
              >
                Excluir time
              </button>
            </form>
            <p className="team-muted">
              Gerentes: {team.managers.map((manager) => manager.name).join(', ')}
            </p>
          </section>

          <section className="manager-card team-section" aria-labelledby="team-forms-title">
            <h2 id="team-forms-title">Formulários</h2>
            <p className="team-muted">
              {forms === null ? 'Carregando formulários...' : `${forms.length} rascunho(s) desta equipe`}
            </p>
            <button type="button" className="team-button" onClick={() => setView('forms')}>
              Ver formulários
            </button>
          </section>

          <section className="manager-card team-section" aria-labelledby="team-members-title">
            <h2 id="team-members-title">Funcionários do time ({team.employees.length})</h2>
            {team.employees.length === 0 ? (
              <p className="team-muted">Nenhum funcionário neste time.</p>
            ) : (
              <ul className="team-people">
                {team.employees.map((employee) => (
                  <li key={employee.id}>
                    <span>
                      <strong>{employee.name}</strong>
                      <small>{employee.email}</small>
                    </span>
                    <button
                      className="team-trash"
                      type="button"
                      aria-label={`Remover ${employee.name}`}
                      title="Remover do time"
                      onClick={() => handleRemove(employee.id, employee.name)}
                      disabled={isBusy}
                    >
                      <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5" />
                      </svg>
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </section>

          <section className="manager-card team-section" aria-labelledby="team-add-title">
            <h2 id="team-add-title">Adicionar funcionários</h2>
            <div className="field">
              <label htmlFor="employee-search">Pesquisar por nome, e-mail ou telefone</label>
              <div className="input-wrap">
                <input
                  id="employee-search"
                  type="search"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                />
              </div>
            </div>

            {results.length === 0 ? (
              term !== '' && (
                <p className="team-muted" role="status">
                  Nenhum funcionário disponível encontrado.
                </p>
              )
            ) : (
              <ul className="team-people">
                {results.map((employee) => (
                  <li key={employee.id}>
                    <label>
                      <input
                        type="checkbox"
                        checked={selected.has(employee.id)}
                        onChange={() => handleToggle(employee.id)}
                        disabled={isBusy}
                      />
                      <span>
                        <strong>{employee.name}</strong>
                        <small>{employee.email} · {employee.phone}</small>
                      </span>
                    </label>
                  </li>
                ))}
              </ul>
            )}

            <div className="team-save">
              <p className="team-muted" role="status">
                {toAdd.length > 0 ? `${toAdd.length} selecionado(s), ainda não salvo(s).` : success}
              </p>
              <button
                className="team-button"
                type="button"
                onClick={handleSave}
                disabled={isBusy || toAdd.length === 0}
              >
                {isBusy ? 'Salvando...' : 'Salvar'}
              </button>
            </div>
          </section>
        </div>
      )}
    </>
  )
}

export default TeamDetail
