import { useEffect, useRef, useState, type FormEvent } from 'react'
import TeamDetail from './TeamDetail'
import { createTeam, listTeams, TeamError, type TeamSummary } from './services/teams'
import './PeopleAdmin.css'
import './TeamDashboard.css'

interface TeamDashboardProps {
  accessToken: string
  onLogout: () => void
  onAccessDenied: () => void
  onSessionInvalid: () => void
}

function TeamDashboard({ accessToken, onLogout, onAccessDenied, onSessionInvalid }: TeamDashboardProps) {
  const [teams, setTeams] = useState<TeamSummary[] | null>(null)
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [isCreating, setIsCreating] = useState(false)
  const creating = useRef(false)
  const callbacks = useRef({ onAccessDenied, onSessionInvalid })

  useEffect(() => {
    callbacks.current = { onAccessDenied, onSessionInvalid }
  })

  function showError(cause: unknown) {
    if (cause instanceof TeamError && cause.status === 401) {
      callbacks.current.onSessionInvalid()
    } else if (cause instanceof TeamError && cause.status === 403) {
      callbacks.current.onAccessDenied()
    } else {
      setError(cause instanceof TeamError ? cause.message : 'Ocorreu um erro inesperado.')
    }
  }

  useEffect(() => {
    const controller = new AbortController()
    listTeams(accessToken, controller.signal)
      .then(setTeams)
      .catch((cause) => {
        if (!controller.signal.aborted) showError(cause)
      })
    return () => controller.abort()
  }, [accessToken])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (creating.current) return

    const form = event.currentTarget
    const name = String(new FormData(form).get('name') ?? '').trim()
    if (!name) {
      setError('Informe o nome do time.')
      return
    }

    creating.current = true
    setIsCreating(true)
    setError('')
    try {
      const { id, active, name: createdName } = await createTeam(name, accessToken)
      form.reset()
      setTeams((current) => [...(current ?? []), { id, active, name: createdName }])
      setSelectedId(id)
    } catch (cause) {
      showError(cause)
    } finally {
      creating.current = false
      setIsCreating(false)
    }
  }

  const sortedTeams = [...(teams ?? [])].sort(
    (a, b) => Number(b.active) - Number(a.active) || a.name.localeCompare(b.name, 'pt-BR'),
  )
  const selected = teams?.find((team) => team.id === selectedId)

  return (
    <div className="admin-page">
      <header className="admin-header">
        <div className="admin-brand" aria-label="MS Form">
          <span className="admin-brand-mark">MS<span>.</span></span>
          <span className="admin-brand-name">Form</span>
        </div>
        <button className="admin-logout" type="button" onClick={onLogout}>
          Sair
        </button>
      </header>

      <div className="admin-layout">
        <aside className="admin-sidebar">
          <p className="admin-nav-label">GESTÃO</p>
          <div className="admin-nav-current" aria-current="page">
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <circle cx="9" cy="8" r="3" />
              <path d="M3.5 19v-1.5a5.5 5.5 0 0 1 11 0V19M16 5.5a3 3 0 0 1 0 5.8M17 13a5 5 0 0 1 3.5 4.8V19" />
            </svg>
            Meus times
          </div>
        </aside>

        <main className="admin-main">
          <div className="team-content">
            {selected ? (
              <TeamDetail
                key={selected.id}
                summary={selected}
                accessToken={accessToken}
                onBack={() => setSelectedId(null)}
                onChange={(updated) =>
                  setTeams((current) =>
                    current && current.map((team) => (team.id === updated.id ? updated : team)),
                  )
                }
                onSessionInvalid={onSessionInvalid}
              />
            ) : (
              <>
                <div className="admin-heading">
                  <p className="admin-eyebrow">GESTÃO / TIMES</p>
                  <h1>Meus times</h1>
                  <p>Crie um time ou abra um existente para ver os detalhes.</p>
                </div>

                <p className="manager-message manager-message--error team-error" role="alert">
                  {error}
                </p>

                <section className="manager-card team-section" aria-label="Lista de times">
                  <form className="team-inline-form" onSubmit={handleCreate}>
                    <div className="field">
                      <label htmlFor="new-team-name">Novo time</label>
                      <div className="input-wrap">
                        <input
                          id="new-team-name"
                          name="name"
                          placeholder="Nome do time"
                          disabled={!teams || isCreating}
                          required
                        />
                      </div>
                    </div>
                    <button className="team-button" type="submit" disabled={!teams || isCreating}>
                      {isCreating ? 'Criando...' : 'Criar time'}
                    </button>
                  </form>

                  {!teams ? (
                    !error && <p className="team-muted">Carregando times...</p>
                  ) : teams.length === 0 ? (
                    <p className="team-muted">Você ainda não tem times.</p>
                  ) : (
                    <ul className="team-list">
                      {sortedTeams.map((team) => (
                        <li key={team.id}>
                          <button type="button" onClick={() => setSelectedId(team.id)}>
                            <span>{team.name}</span>
                            <small>{team.active ? 'Ver detalhes →' : 'Excluído'}</small>
                          </button>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>
              </>
            )}
          </div>
        </main>
      </div>
    </div>
  )
}

export default TeamDashboard
