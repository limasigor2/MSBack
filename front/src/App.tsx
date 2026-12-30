import { useEffect, useRef, useState, type FormEvent } from 'react'
import PeopleAdmin from './PeopleAdmin'
import TeamDashboard from './TeamDashboard'
import { requestExit } from './exitGuard'
import { getSessionRoles, login, LoginError, type AuthSession } from './services/auth'
import './App.css'

function App() {
  const [notice, setNotice] = useState('')
  const [session, setSession] = useState<AuthSession | null>(null)
  const [accessDenied, setAccessDenied] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const submitting = useRef(false)

  useEffect(() => {
    if (!session) return

    let timer: ReturnType<typeof setTimeout>
    const expireSession = () => {
      const remaining = session.expiresAt - Date.now()
      if (remaining <= 0) {
        setSession(null)
        setNotice('Sua sessão expirou. Entre novamente.')
      } else {
        timer = setTimeout(expireSession, Math.min(remaining, 2_147_483_647))
      }
    }

    expireSession()
    return () => clearTimeout(timer)
  }, [session])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (submitting.current) return

    const form = event.currentTarget
    const formData = new FormData(form)
    const email = String(formData.get('email') ?? '').trim()
    const password = String(formData.get('password') ?? '')

    submitting.current = true
    setIsSubmitting(true)
    setNotice('')
    try {
      const authenticatedSession = await login(email, password)
      form.reset()
      setAccessDenied(false)
      setSession(authenticatedSession)
    } catch (error) {
      setNotice(
        error instanceof LoginError
          ? error.message
          : 'Ocorreu um erro inesperado. Tente novamente.',
      )
    } finally {
      submitting.current = false
      setIsSubmitting(false)
    }
  }

  if (session) {
    const roles = getSessionRoles(session.accessToken)
    const logout = () => {
      setSession(null)
      setNotice('')
    }

    const Dashboard = roles?.includes('ADMIN')
      ? PeopleAdmin
      : roles?.includes('MANAGER')
        ? TeamDashboard
        : null

    if (!Dashboard || accessDenied) {
      return (
        <main className="account-page">
          <section className="account-card">
            <p className="form-kicker">MS FORM</p>
            <h1>Bem-vindo</h1>
            <p>
              {!roles
                ? 'Não foi possível identificar seu perfil de acesso. Saia e entre novamente.'
                : accessDenied
                  ? 'Seu usuário não tem permissão para acessar esta área.'
                  : 'A área do seu perfil ainda não está disponível.'}
            </p>
            <button className="login-button account-logout" type="button" onClick={logout}>
              Sair
            </button>
          </section>
        </main>
      )
    }

    return (
      <Dashboard
        accessToken={session.accessToken}
        onLogout={() => requestExit(logout)}
        onAccessDenied={() => setAccessDenied(true)}
        onSessionInvalid={() => {
          setSession(null)
          setNotice('Sua sessão não é mais válida. Entre novamente.')
        }}
      />
    )
  }

  return (
    <main className="login-page">
      <section className="login-shell" aria-label="Acesso ao MS Form">
        <aside className="brand-panel">
          <div className="brand-lockup" aria-label="MS Serviços">
            <span className="brand-mark">
              MS<span>.</span>
            </span>
            <span className="brand-caption">SERVIÇOS</span>
          </div>

          <div className="brand-copy">
            <p className="brand-kicker">ÁREA DO COLABORADOR</p>
            <h1>MS Form</h1>
            <p>
              Plataforma digital de formulários da MS Serviços. Entre com suas
              credenciais para continuar.
            </p>
          </div>

          <p className="brand-footer">ENGENHARIA ELÉTRICA</p>
        </aside>

        <div className="form-panel">
          <div className="login-content">
            <div className="form-heading">
              <p className="form-kicker">BEM-VINDO</p>
              <h2>Entrar</h2>
              <p>Informe seu e-mail e senha para acessar o sistema.</p>
            </div>

            <form className="login-form" onSubmit={handleSubmit}>
              <div className="field">
                <label htmlFor="email">E-mail</label>
                <div className="input-wrap">
                  <svg viewBox="0 0 24 24" aria-hidden="true">
                    <rect x="3.5" y="5" width="17" height="14" rx="2" />
                    <path d="m4.5 7 7.5 5.5L19.5 7" />
                  </svg>
                  <input
                    id="email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    placeholder="nome@empresa.com"
                    disabled={isSubmitting}
                    required
                  />
                </div>
              </div>

              <div className="field">
                <label htmlFor="password">Senha</label>
                <div className="input-wrap">
                  <svg viewBox="0 0 24 24" aria-hidden="true">
                    <rect x="4.5" y="10" width="15" height="11" rx="2" />
                    <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                    <path d="M12 14.5v2" />
                  </svg>
                  <input
                    id="password"
                    name="password"
                    type="password"
                    autoComplete="current-password"
                    placeholder="Digite sua senha"
                    disabled={isSubmitting}
                    required
                  />
                </div>
              </div>

              <button
                className="login-button"
                type="submit"
                disabled={isSubmitting}
              >
                <span>{isSubmitting ? 'Entrando...' : 'Entrar no sistema'}</span>
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M5 12h14" />
                  <path d="m13 6 6 6-6 6" />
                </svg>
              </button>
              <p className="login-notice" role="status" aria-live="polite">
                {notice}
              </p>
            </form>
          </div>
        </div>
      </section>
    </main>
  )
}

export default App
