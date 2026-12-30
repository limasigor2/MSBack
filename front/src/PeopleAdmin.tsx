import { useEffect, useRef, useState, type FormEvent } from 'react'
import { createPerson, PersonError, type PersonRole } from './services/people'
import TeamDetail from './TeamDetail'
import type { TeamSummary } from './services/teams'
import { requestExit } from './exitGuard'
import './PeopleAdmin.css'

const roleLabels: Record<PersonRole, string> = {
  MANAGER: 'Gerente',
  EMPLOYEE: 'Técnico',
}

interface PeopleAdminProps {
  accessToken: string
  onLogout: () => void
  onAccessDenied: () => void
  onSessionInvalid: () => void
}

function PeopleAdmin({ accessToken, onLogout, onAccessDenied, onSessionInvalid }: PeopleAdminProps) {
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState<'error' | 'success'>('error')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const request = useRef<AbortController | null>(null)
  const [section, setSection] = useState<'people' | 'teams'>('people')
  const [teams, setTeams] = useState<TeamSummary[] | null>(null)
  const [teamsError, setTeamsError] = useState('')
  const [selectedTeam, setSelectedTeam] = useState<TeamSummary | null>(null)
  const sessionInvalid = useRef(onSessionInvalid)
  const accessDenied = useRef(onAccessDenied)

  useEffect(() => () => request.current?.abort(), [])

  useEffect(() => {
    sessionInvalid.current = onSessionInvalid
    accessDenied.current = onAccessDenied
  })

  useEffect(() => {
    if (section !== 'teams') return
    const controller = new AbortController()
    fetch('/api/admin/teams', {
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${accessToken}`,
      },
      signal: controller.signal,
    })
      .then(async (response) => {
        if (response.status === 401) {
          sessionInvalid.current()
          return
        }
        if (response.status === 403) {
          accessDenied.current()
          return
        }
        if (!response.ok) throw new Error('Não foi possível carregar as equipes.')
        setTeams(await response.json() as TeamSummary[])
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setTeamsError(error instanceof Error ? error.message : 'Não foi possível carregar as equipes.')
        }
      })
    return () => controller.abort()
  }, [section, accessToken])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (request.current) return

    const form = event.currentTarget
    const data = new FormData(form)
    const role = String(data.get('role') ?? '') as PersonRole
    const person = {
      name: String(data.get('name') ?? '').trim(),
      email: String(data.get('email') ?? '').trim(),
      phone: String(data.get('phone') ?? '').trim(),
    }

    if (!roleLabels[role] || !person.name || !person.email || !person.phone) {
      setMessageType('error')
      setMessage('Preencha perfil, nome, e-mail e telefone.')
      return
    }

    const controller = new AbortController()
    request.current = controller
    setIsSubmitting(true)
    setMessage('')

    try {
      await createPerson(role, person, accessToken, controller.signal)
      if (controller.signal.aborted) return
      form.reset()
      setMessageType('success')
      setMessage(`${roleLabels[role]} cadastrado com sucesso.`)
    } catch (error) {
      if (controller.signal.aborted) return
      if (error instanceof PersonError && error.status === 401) {
        sessionInvalid.current()
        return
      }
      if (error instanceof PersonError && error.status === 403) {
        accessDenied.current()
        return
      }
      setMessageType('error')
      setMessage(
        error instanceof PersonError
          ? error.message
          : 'Ocorreu um erro inesperado. Não foi possível confirmar o cadastro.',
      )
    } finally {
      if (request.current === controller) {
        request.current = null
        if (!controller.signal.aborted) setIsSubmitting(false)
      }
    }
  }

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
          <p className="admin-nav-label">ADMINISTRAÇÃO</p>
          <button type="button" className={section === 'people' ? 'admin-nav-current' : 'admin-nav-button'} onClick={() => requestExit(() => {
            setSection('people')
            setSelectedTeam(null)
          })}>
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <circle cx="9" cy="8" r="3" />
              <path d="M3.5 19v-1.5a5.5 5.5 0 0 1 11 0V19M16 5.5a3 3 0 0 1 0 5.8M17 13a5 5 0 0 1 3.5 4.8V19" />
            </svg>
            Pessoas
          </button>
          <button type="button" className={section === 'teams' ? 'admin-nav-current' : 'admin-nav-button'} onClick={() => {
            setTeamsError('')
            setSection('teams')
          }}>
            Times
          </button>
        </aside>

        <main className="admin-main">
          {section === 'teams' ? (
            selectedTeam ? (
              <TeamDetail
                key={selectedTeam.id}
                formsOnly
                summary={selectedTeam}
                accessToken={accessToken}
                onBack={() => setSelectedTeam(null)}
                onChange={(updated) => setSelectedTeam(updated)}
                onSessionInvalid={onSessionInvalid}
              />
            ) : (
              <div className="team-content">
                <div className="admin-heading">
                  <p className="admin-eyebrow">ADMINISTRAÇÃO / TIMES</p>
                  <h1>Todos os times</h1>
                  <p>Selecione uma equipe para acessar seus formulários.</p>
                </div>
                <p className="manager-message manager-message--error team-error" role="alert">{teamsError}</p>
                <section className="manager-card team-section" aria-label="Lista de times">
                  {!teams ? (
                    !teamsError && <p className="team-muted">Carregando times...</p>
                  ) : teams.length === 0 ? (
                    <p className="team-muted">Não há equipes disponíveis.</p>
                  ) : (
                    <ul className="team-list">
                      {teams.map((team) => (
                        <li key={team.id}>
                          <button type="button" onClick={() => setSelectedTeam(team)}>
                            <span>{team.name}</span>
                            <small>{team.active ? 'Ver formulários →' : 'Excluído'}</small>
                          </button>
                        </li>
                      ))}
                    </ul>
                  )}
                </section>
              </div>
            )
          ) : (
          <div className="admin-content">
            <div className="admin-heading">
              <p className="admin-eyebrow">ADMINISTRAÇÃO / PESSOAS</p>
              <h1>Cadastrar pessoa</h1>
              <p>Adicione um gerente ou técnico preenchendo os dados abaixo.</p>
            </div>

            <section className="manager-card" aria-labelledby="manager-form-title">
              <div className="manager-card-heading">
                <span className="manager-icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24">
                    <circle cx="9" cy="8" r="3" />
                    <path d="M3.5 19v-1.5a5.5 5.5 0 0 1 11 0V19M18 10v6M15 13h6" />
                  </svg>
                </span>
                <div>
                  <h2 id="manager-form-title">Dados da pessoa</h2>
                  <p>Todos os campos são obrigatórios.</p>
                </div>
              </div>

              <form className="manager-form" onSubmit={handleSubmit}>
                <div className="field">
                  <label htmlFor="person-role">Perfil</label>
                  <div className="input-wrap">
                    <select id="person-role" name="role" defaultValue="" disabled={isSubmitting} required>
                      <option value="" disabled>Selecione o perfil</option>
                      {Object.entries(roleLabels).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </div>
                </div>

                <div className="field">
                  <label htmlFor="manager-name">Nome completo</label>
                  <div className="input-wrap">
                    <input
                      id="manager-name"
                      name="name"
                      type="text"
                      autoComplete="name"
                      placeholder="Nome da pessoa"
                      disabled={isSubmitting}
                      required
                    />
                  </div>
                </div>

                <div className="field">
                  <label htmlFor="manager-email">E-mail</label>
                  <div className="input-wrap">
                    <input
                      id="manager-email"
                      name="email"
                      type="email"
                      autoComplete="email"
                      placeholder="nome@empresa.com"
                      maxLength={254}
                      disabled={isSubmitting}
                      required
                    />
                  </div>
                </div>

                <div className="field">
                  <label htmlFor="manager-phone">Telefone</label>
                  <div className="input-wrap">
                    <input
                      id="manager-phone"
                      name="phone"
                      type="tel"
                      autoComplete="tel"
                      placeholder="(00) 00000-0000"
                      disabled={isSubmitting}
                      required
                    />
                  </div>
                </div>

                <p className="manager-help">
                  O cadastro não cria uma senha. As credenciais devem ser
                  provisionadas pelo processo operacional da empresa.
                </p>

                <div className="manager-actions">
                  <button className="login-button manager-submit" type="submit" disabled={isSubmitting}>
                    {isSubmitting ? 'Cadastrando...' : 'Cadastrar'}
                  </button>
                </div>
                <p
                  className={`manager-message manager-message--${messageType}`}
                  role="status"
                  aria-live="polite"
                >
                  {message}
                </p>
              </form>
            </section>
          </div>
          )}
        </main>
      </div>
    </div>
  )
}

export default PeopleAdmin
