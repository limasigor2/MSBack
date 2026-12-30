import { useEffect, useRef, useState, type ChangeEvent } from 'react'
import {
  getDraft,
  saveDraft,
  FormError,
  type FormDocument,
  type FormDraft,
  type FormQuestion,
  type FormSection,
  type QuestionType,
} from './services/forms'
import { setExitGuard } from './exitGuard'
import './FormEditor.css'

interface FormEditorProps {
  teamId: number
  teamName: string
  accessToken: string
  formId?: string
  onBack: () => void
  onSessionInvalid: () => void
}

const severityLabels = ['leve', 'menor', 'média', 'maior', 'extrema']

function createQuestion(type: QuestionType = 'TEXT'): FormQuestion {
  return {
    id: crypto.randomUUID(),
    type,
    prompt: '',
    promptImage: null,
    answerImage: null,
    required: false,
    options: type === 'MULTIPLE_CHOICE' || type === 'SINGLE_CHOICE'
      ? [{ id: crypto.randomUUID(), label: '' }, { id: crypto.randomUUID(), label: '' }]
      : [],
    scaleLabels: type === 'SEVERITY'
      ? [...severityLabels]
      : type === 'STARS'
        ? ['1', '2', '3', '4', '5']
        : [],
  }
}

function createDocument(): FormDocument {
  return {
    title: '',
    description: '',
    sections: [{ id: crypto.randomUUID(), title: '', questions: [createQuestion()] }],
  }
}

function normalizeDocument(document: FormDocument): FormDocument {
  if (Array.isArray(document.sections) && document.sections.length > 0) {
    return {
      title: typeof document.title === 'string' ? document.title : '',
      description: typeof document.description === 'string' ? document.description : '',
      sections: document.sections.map((section) => ({
        ...section,
        title: typeof section.title === 'string' ? section.title : '',
        questions: Array.isArray(section.questions)
          ? section.questions.map((question) => ({
              ...question,
              prompt: typeof question.prompt === 'string' ? question.prompt : '',
              required: Boolean(question.required),
              options: Array.isArray(question.options) ? question.options : [],
              scaleLabels: Array.isArray(question.scaleLabels) ? question.scaleLabels : [],
            }))
          : [createQuestion()],
      })),
    }
  }
  return {
    title: typeof document.title === 'string' ? document.title : '',
    description: typeof document.description === 'string' ? document.description : '',
    sections: [{
      id: crypto.randomUUID(),
      title: '',
      questions: [createQuestion()],
    }],
  }
}

function moveItem<T>(items: T[], from: number, to: number) {
  if (to < 0 || to >= items.length) return items
  const copy = [...items]
  const [item] = copy.splice(from, 1)
  copy.splice(to, 0, item)
  return copy
}

function canonicalize(value: unknown): unknown {
  if (Array.isArray(value)) return value.map(canonicalize)
  if (value !== null && typeof value === 'object') {
    return Object.fromEntries(
      Object.entries(value).sort(([left], [right]) => left.localeCompare(right))
        .map(([key, item]) => [key, canonicalize(item)]),
    )
  }
  return value
}

function sameDocument(left: FormDocument, right: FormDocument) {
  return JSON.stringify(canonicalize(left)) === JSON.stringify(canonicalize(right))
}

function isUnconfirmedSaveError(error: unknown) {
  return error instanceof FormError && (error.status === undefined || error.status >= 500)
}

type DraftSaveOutcome =
  | { type: 'saved'; etag: string }
  | { type: 'conflict'; draft: FormDraft; etag: string }
  | { type: 'conflict-unavailable'; error: unknown }

function ConflictDocumentView({ label, document }: { label: string; document: FormDocument }) {
  return (
    <details className="form-conflict-reference" open>
      <summary>{label}</summary>
      <p><strong>Título:</strong> {document.title || 'Sem título'}</p>
      <p><strong>Descrição:</strong> {document.description || 'Sem descrição'}</p>
      <ol>
        {document.sections.map((section) => (
          <li key={section.id}>
            <strong>{section.title || 'Seção sem título'}</strong>
            <ul>
              {section.questions.map((question) => (
                <li key={question.id}>
                  <p>{question.prompt || 'Pergunta sem enunciado'}</p>
                  <p>Tipo: {question.type}; {question.required ? 'obrigatória' : 'opcional'}</p>
                  {question.options.length > 0 && (
                    <ul>{question.options.map((option) => <li key={option.id}>{option.label || 'Alternativa sem texto'}</li>)}</ul>
                  )}
                  {question.scaleLabels.length > 0 && (
                    <ol>{question.scaleLabels.map((label, index) => <li key={index}>{label}</li>)}</ol>
                  )}
                  {question.promptImage && (
                    <>
                      <p>Imagem do enunciado: {question.promptImage.mediaType}</p>
                      <img
                        className="form-preview-image"
                        src={`data:${question.promptImage.mediaType};base64,${question.promptImage.dataBase64}`}
                        alt="Imagem local do enunciado"
                      />
                    </>
                  )}
                  {question.answerImage && (
                    <>
                      <p>Imagem da resposta: {question.answerImage.mediaType}</p>
                      <img
                        className="form-preview-image"
                        src={`data:${question.answerImage.mediaType};base64,${question.answerImage.dataBase64}`}
                        alt="Imagem local da resposta"
                      />
                    </>
                  )}
                </li>
              ))}
            </ul>
          </li>
        ))}
      </ol>
    </details>
  )
}

function FormEditor({
  teamId,
  teamName,
  accessToken,
  formId: existingFormId,
  onBack,
  onSessionInvalid,
}: FormEditorProps) {
  const [formId] = useState(() => existingFormId ?? crypto.randomUUID())
  const [initialDocument] = useState<FormDocument>(() => createDocument())
  const [document, setDocument] = useState<FormDocument>(initialDocument)
  const documentRef = useRef(initialDocument)
  const [etag, setEtag] = useState<string | null>(null)
  const [savedDocument, setSavedDocument] = useState<FormDocument | null>(null)
  const [loading, setLoading] = useState(Boolean(existingFormId))
  const [loadingError, setLoadingError] = useState('')
  const [saveError, setSaveError] = useState('')
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [preview, setPreview] = useState(false)
  const [activeSection, setActiveSection] = useState(0)
  const [activeQuestion, setActiveQuestion] = useState(0)
  const [pendingExit, setPendingExit] = useState<(() => void) | null>(null)
  const [conflictReference, setConflictReference] = useState<FormDocument | null>(null)
  const conflictReferenceRef = useRef<FormDocument | null>(null)
  const [reappliedReferences, setReappliedReferences] = useState<FormDocument[]>([])
  const [conflictLoading, setConflictLoading] = useState(false)
  const [conflictLoadError, setConflictLoadError] = useState('')
  const savingRef = useRef(false)
  const sessionInvalid = useRef(onSessionInvalid)

  const dirty = savedDocument
    ? JSON.stringify(document) !== JSON.stringify(savedDocument)
    : JSON.stringify(document) !== JSON.stringify(initialDocument)
  const hasLocalWork = dirty || conflictReference !== null

  function setWorkingDocument(next: FormDocument) {
    documentRef.current = next
    setDocument(next)
  }

  function setConflictReferenceValue(next: FormDocument | null) {
    conflictReferenceRef.current = next
    setConflictReference(next)
  }

  useEffect(() => {
    sessionInvalid.current = onSessionInvalid
  })

  useEffect(() => {
    if (!hasLocalWork) return
    const warnBeforeUnload = (event: BeforeUnloadEvent) => event.preventDefault()
    window.addEventListener('beforeunload', warnBeforeUnload)
    const clearExitGuard = setExitGuard((proceed) => {
      setPreview(false)
      setPendingExit(() => proceed)
    })
    return () => {
      window.removeEventListener('beforeunload', warnBeforeUnload)
      clearExitGuard()
    }
  }, [hasLocalWork])

  useEffect(() => {
    if (!existingFormId) return
    const controller = new AbortController()
    getDraft(teamId, existingFormId, accessToken, controller.signal)
      .then(({ draft, etag: loadedEtag }) => {
        const loadedDocument = normalizeDocument(draft.document)
        setWorkingDocument(loadedDocument)
        setSavedDocument(loadedDocument)
        setEtag(loadedEtag)
      })
      .catch((error) => {
        if (controller.signal.aborted) return
        if (error instanceof FormError && error.status === 401) sessionInvalid.current()
        setLoadingError(error instanceof FormError ? error.message : 'Não foi possível carregar o rascunho.')
      })
      .finally(() => setLoading(false))
    return () => controller.abort()
  }, [existingFormId, teamId, accessToken])

  function updateDocument(next: FormDocument) {
    setWorkingDocument(next)
    setSaved(false)
    setSaveError('')
  }

  function updateSection(index: number, update: Partial<FormSection>) {
    const sections = document.sections.map((section, sectionIndex) =>
      sectionIndex === index ? { ...section, ...update } : section,
    )
    updateDocument({ ...document, sections })
  }

  function updateQuestion(sectionIndex: number, questionIndex: number, update: Partial<FormQuestion>) {
    const sections = [...document.sections]
    sections[sectionIndex] = {
      ...sections[sectionIndex],
      questions: sections[sectionIndex].questions.map((question, index) =>
        index === questionIndex ? { ...question, ...update } : question,
      ),
    }
    updateDocument({ ...document, sections })
  }

  function addSection() {
    const section: FormSection = {
      id: crypto.randomUUID(),
      title: '',
      questions: [createQuestion()],
    }
    updateDocument({ ...document, sections: [...document.sections, section] })
    setActiveSection(document.sections.length)
    setActiveQuestion(0)
  }

  function removeSection(index: number) {
    if (document.sections.length === 1) return
    const sections = document.sections.filter((_, sectionIndex) => sectionIndex !== index)
    updateDocument({ ...document, sections })
    setActiveSection(Math.max(0, Math.min(index, sections.length - 1)))
  }

  async function saveSnapshot(snapshot: FormDocument): Promise<DraftSaveOutcome> {
    const precondition = existingFormId || etag
      ? { type: 'update' as const, etag: etag ?? '' }
      : { type: 'create' as const }

    async function readCurrentDraft(): Promise<DraftSaveOutcome> {
      const current = await getDraft(teamId, formId, accessToken)
      return sameDocument(normalizeDocument(current.draft.document), snapshot)
        ? { type: 'saved', etag: current.etag }
        : { type: 'conflict', draft: current.draft, etag: current.etag }
    }

    try {
      const result = await saveDraft(teamId, formId, snapshot, accessToken, precondition)
      return { type: 'saved', etag: result.etag }
    } catch (error) {
      if (error instanceof FormError && error.status === 412) {
        try {
          return await readCurrentDraft()
        } catch (readError) {
          return { type: 'conflict-unavailable', error: readError }
        }
      }
      if (!isUnconfirmedSaveError(error)) throw error

      try {
        return await readCurrentDraft()
      } catch (readError) {
        if (precondition.type !== 'create' || !(readError instanceof FormError) || readError.status !== 404) {
          throw readError
        }
      }

      try {
        const retry = await saveDraft(teamId, formId, snapshot, accessToken, { type: 'create' })
        return { type: 'saved', etag: retry.etag }
      } catch (retryError) {
        if (!(retryError instanceof FormError && retryError.status === 412) && !isUnconfirmedSaveError(retryError)) {
          throw retryError
        }
        try {
          return await readCurrentDraft()
        } catch (readError) {
          return { type: 'conflict-unavailable', error: readError }
        }
      }
    }
  }

  function applyCurrentDraft(current: { draft: FormDraft; etag: string }) {
    const latest = normalizeDocument(current.draft.document)
    setWorkingDocument(latest)
    setSavedDocument(latest)
    setEtag(current.etag)
    setSaved(true)
    setActiveSection((index) => Math.min(index, latest.sections.length - 1))
    setActiveQuestion(0)
  }

  function preserveConflictReference() {
    const local = documentRef.current
    const original = conflictReferenceRef.current
    if (!original) {
      setConflictReferenceValue(local)
      return
    }
    // Sem edições sobre a base não há trabalho reaplicado, apenas o conteúdo do servidor.
    if (sameDocument(local, savedDocument ?? initialDocument) || sameDocument(local, original)) return
    setReappliedReferences((references) =>
      references.some((reference) => sameDocument(reference, local)) ? references : [...references, local],
    )
  }

  function showConflict(current: { draft: FormDraft; etag: string }) {
    preserveConflictReference()
    setConflictLoadError('')
    setPendingExit(null)
    applyCurrentDraft(current)
    setSaveError('O rascunho mudou em outra sessão. A versão mais recente está aberta para edição; compare e reaplique suas alterações locais.')
  }

  async function retryConflictLoad() {
    if (conflictLoading || savingRef.current) return
    setConflictLoading(true)
    setConflictLoadError('')
    try {
      showConflict(await getDraft(teamId, formId, accessToken))
    } catch (error) {
      if (error instanceof FormError && error.status === 401) sessionInvalid.current()
      setConflictLoadError(error instanceof FormError ? error.message : 'Não foi possível carregar a versão mais recente.')
    } finally {
      setConflictLoading(false)
    }
  }

  async function handleSave(exitAfterSave: (() => void) | null = null) {
    if (savingRef.current || conflictLoading) return
    const snapshot = documentRef.current
    savingRef.current = true
    setSaving(true)
    setSaveError('')
    try {
      const outcome = await saveSnapshot(snapshot)
      if (outcome.type === 'conflict') {
        showConflict(outcome)
      } else if (outcome.type === 'conflict-unavailable') {
        preserveConflictReference()
        setPendingExit(null)
        setSaved(false)
        setConflictLoadError(
          outcome.error instanceof FormError
            ? outcome.error.message
            : 'Não foi possível carregar a versão mais recente.',
        )
        if (outcome.error instanceof FormError && outcome.error.status === 401) sessionInvalid.current()
      } else {
        setEtag(outcome.etag)
        setSavedDocument(snapshot)
        const unchanged = sameDocument(documentRef.current, snapshot)
        setSaved(unchanged)
        setConflictLoadError('')
        if (exitAfterSave && unchanged) {
          setPendingExit(null)
          exitAfterSave()
        } else if (exitAfterSave) {
          setPendingExit(() => exitAfterSave)
          setSaveError('Há alterações feitas durante o salvamento. Revise-as antes de sair.')
        } else if (unchanged && !conflictReferenceRef.current) {
          setPendingExit(null)
        }
      }
    } catch (error) {
      if (error instanceof FormError && error.status === 401) sessionInvalid.current()
      else if (error instanceof FormError && error.code === 'team_inactive') {
        setSaveError('Este time está inativo. O rascunho não pode ser salvo.')
      } else {
        setSaveError(error instanceof FormError ? error.message : 'Não foi possível salvar.')
      }
    } finally {
      savingRef.current = false
      setSaving(false)
    }
  }

  function handleBack() {
    if (hasLocalWork) setPendingExit(() => onBack)
    else onBack()
  }

  function discardConflictReference() {
    if (!window.confirm('Descartar a referência local de recuperação?')) return
    setConflictReferenceValue(null)
    setReappliedReferences([])
  }

  async function handleImage(
    event: ChangeEvent<HTMLInputElement>,
    sectionId: string,
    questionId: string,
    field: 'promptImage' | 'answerImage',
  ) {
    const input = event.currentTarget
    const file = input.files?.[0]
    if (!file) return
    input.value = ''
    if (!['image/jpeg', 'image/png'].includes(file.type)) {
      setSaveError('Use uma imagem JPEG ou PNG.')
      return
    }
    if (file.size > 1_048_576) {
      setSaveError('A imagem excede o limite de 1 MiB.')
      return
    }
    try {
      const data = await fileToBase64(file)
      const current = documentRef.current
      if (!current.sections.some((section) =>
        section.id === sectionId && section.questions.some((question) => question.id === questionId),
      )) return
      const next = {
        ...current,
        sections: current.sections.map((section) =>
          section.id === sectionId
            ? {
                ...section,
                questions: section.questions.map((question) =>
                  question.id === questionId
                    ? {
                        ...question,
                        [field]: {
                          mediaType: file.type as 'image/jpeg' | 'image/png',
                          dataBase64: data,
                        },
                      }
                    : question,
                ),
              }
            : section,
        ),
      }
      updateDocument(next)
    } catch {
      setSaveError('Não foi possível ler a imagem selecionada.')
    }
  }

  if (loading) return <p className="form-editor-state">Carregando rascunho...</p>
  if (loadingError) {
    return (
      <section className="form-editor-state form-editor-error" role="alert">
        <p>{loadingError}</p>
        <button type="button" className="form-button" onClick={onBack}>Voltar</button>
      </section>
    )
  }

  if (preview) {
    const incomplete = document.sections.some((section) =>
      section.title.trim() === '' ||
      section.questions.length === 0 ||
      section.questions.some((question) => question.prompt.trim() === ''),
    )
    return (
      <main className="form-preview-page">
        <header className="form-preview-header">
          <button type="button" className="form-back" onClick={() => setPreview(false)}>← Voltar ao editor</button>
          <span>Prévia</span>
        </header>
        <section className="form-preview-sheet" aria-label="Prévia do formulário">
          {incomplete && (
            <p className="form-warning" role="status">
              Esta prévia contém campos incompletos. O rascunho não foi salvo nem publicado.
            </p>
          )}
          <h1>{document.title.trim() || 'Sem título'}</h1>
          {document.description && <p className="form-preview-description">{document.description}</p>}
          {document.sections.map((section, sectionIndex) => (
            <section className="form-preview-section" key={section.id}>
              <h2>{sectionIndex + 1}. {section.title || 'Seção sem título'}</h2>
              {section.questions.map((question) => (
                <div className="form-preview-question" key={question.id}>
                  <p>
                    {question.prompt || 'Pergunta sem enunciado'}
                    {question.required && <strong aria-label="obrigatória"> *</strong>}
                  </p>
                  {question.promptImage && (
                    <img
                      className="form-preview-image"
                      src={`data:${question.promptImage.mediaType};base64,${question.promptImage.dataBase64}`}
                      alt=""
                    />
                  )}
                  {question.type === 'MULTIPLE_CHOICE' && (
                    <div>{question.options.map((option) => (
                      <label key={option.id}><input type="checkbox" /> {option.label || 'Alternativa sem texto'}</label>
                    ))}</div>
                  )}
                  {question.type === 'SINGLE_CHOICE' && (
                    <div>{question.options.map((option) => (
                      <label key={option.id}><input type="radio" name={question.id} /> {option.label || 'Alternativa sem texto'}</label>
                    ))}</div>
                  )}
                  {question.type === 'TEXT' && <textarea aria-label={question.prompt} />}
                  {(question.type === 'STARS' || question.type === 'SEVERITY') && (
                    <div className="form-preview-scale">
                      {question.scaleLabels.map((label, index) => (
                        <label key={index}><input type="radio" name={question.id} /><span>{index + 1}</span><small>{label}</small></label>
                      ))}
                    </div>
                  )}
                  {question.type === 'IMAGE' && <input type="file" accept="image/jpeg,image/png" />}
                </div>
              ))}
            </section>
          ))}
        </section>
      </main>
    )
  }

  const section = document.sections[activeSection] ?? document.sections[0]

  return (
    <main className="form-editor">
      <header className="form-editor-header">
        <div>
          <button type="button" className="form-back" onClick={handleBack}>← {teamName}</button>
          <p className="form-kicker">Rascunho {saved && !dirty ? '· salvo' : '· alterações pendentes'}</p>
        </div>
        <div className="form-editor-actions">
          <button type="button" className="form-button form-button--secondary" onClick={() => setPreview(true)}>
            Pré-visualizar
          </button>
          <button type="button" className="form-button" onClick={() => { void handleSave() }} disabled={saving}>
            {saving ? 'Salvando...' : 'Salvar rascunho'}
          </button>
        </div>
      </header>

      {(saveError || (saved && !dirty)) && (
        <p className={saveError ? 'form-notice form-notice--error' : 'form-notice'} role="status">
          {saveError || 'Rascunho salvo.'}
        </p>
      )}

      {conflictReference && (
        <section className="form-conflict" aria-labelledby="conflict-title">
          <h2 id="conflict-title">O rascunho mudou em outra sessão</h2>
          <p>
            {conflictLoading || conflictLoadError
              ? 'A versão salva mais recente ainda não foi carregada. Seu conteúdo local continua no editor.'
              : 'A versão salva mais recente está aberta para edição abaixo. Compare-a com seu trabalho local e reaplique manualmente as alterações desejadas antes de salvar.'}
          </p>
          {conflictLoading && <p role="status">Carregando a versão mais recente...</p>}
          {conflictLoadError && (
            <div role="alert">
              <p>{conflictLoadError}</p>
              <button type="button" className="form-button form-button--secondary" onClick={retryConflictLoad} disabled={saving || conflictLoading}>
                Tentar carregar a versão atual
              </button>
            </div>
          )}
          <ConflictDocumentView label="Sua versão local original" document={conflictReference} />
          {reappliedReferences.map((reference, index) => (
            <ConflictDocumentView key={index} label={`Seu trabalho reaplicado (${index + 1})`} document={reference} />
          ))}
          <button type="button" className="form-button form-button--danger" onClick={discardConflictReference}>
            Descartar referência local
          </button>
        </section>
      )}

      <div className="form-editor-layout">
        <aside className="form-section-index" aria-label="Seções">
          <label htmlFor="section-select">Seção ativa</label>
          <select
            id="section-select"
            value={activeSection}
            onChange={(event) => {
              setActiveSection(Number(event.target.value))
              setActiveQuestion(0)
            }}
          >
            {document.sections.map((item, index) => (
              <option key={item.id} value={index}>{index + 1}. {item.title || 'Sem título'}</option>
            ))}
          </select>
          <ol>
            {document.sections.map((item, index) => (
              <li key={item.id}>
                <button type="button" className={index === activeSection ? 'active' : ''} onClick={() => setActiveSection(index)}>
                  {index + 1}. {item.title || 'Sem título'}
                </button>
                <button type="button" aria-label={`Mover seção ${index + 1} para cima`} disabled={index === 0} onClick={() => {
                  updateDocument({ ...document, sections: moveItem(document.sections, index, index - 1) })
                  setActiveSection(index - 1)
                }}>↑</button>
                <button type="button" aria-label={`Mover seção ${index + 1} para baixo`} disabled={index === document.sections.length - 1} onClick={() => {
                  updateDocument({ ...document, sections: moveItem(document.sections, index, index + 1) })
                  setActiveSection(index + 1)
                }}>↓</button>
              </li>
            ))}
          </ol>
          <button type="button" className="form-button form-button--secondary" onClick={addSection}>+ Adicionar seção</button>
        </aside>

        <div className="form-editor-workspace">
          <section className="form-card">
            <label htmlFor="form-title">Título do formulário</label>
            <input id="form-title" value={document.title} onChange={(event) => updateDocument({ ...document, title: event.target.value })} />
            <label htmlFor="form-description">Descrição</label>
            <textarea id="form-description" value={document.description} onChange={(event) => updateDocument({ ...document, description: event.target.value })} />
          </section>

          <section className="form-card">
            <div className="form-section-heading">
              <div>
                <label htmlFor="section-title">Título da seção</label>
                <input id="section-title" value={section.title} onChange={(event) => updateSection(activeSection, { title: event.target.value })} />
              </div>
              <button type="button" className="form-remove" disabled={document.sections.length === 1} onClick={() => removeSection(activeSection)}>Remover seção</button>
            </div>

            {section.questions.map((question, questionIndex) => (
              <article className={questionIndex === activeQuestion ? 'form-question form-question--active' : 'form-question'} key={question.id}>
                <div className="form-question-heading">
                  <label htmlFor={`question-prompt-${question.id}`}>Enunciado</label>
                  <select
                    aria-label={`Tipo da pergunta ${questionIndex + 1}`}
                    value={question.type}
                    onChange={(event) => {
                      const type = event.target.value as QuestionType
                      updateQuestion(activeSection, questionIndex, {
                        type,
                        options: type === 'MULTIPLE_CHOICE' || type === 'SINGLE_CHOICE'
                          ? question.options.length ? question.options : [{ id: crypto.randomUUID(), label: '' }, { id: crypto.randomUUID(), label: '' }]
                          : [],
                        scaleLabels: type === 'SEVERITY' ? [...severityLabels] : type === 'STARS' ? ['1', '2', '3', '4', '5'] : [],
                      })
                    }}
                  >
                    <option value="MULTIPLE_CHOICE">Múltipla escolha</option>
                    <option value="SINGLE_CHOICE">Escolha única</option>
                    <option value="IMAGE">Imagem</option>
                    <option value="STARS">Estrelas</option>
                    <option value="SEVERITY">Severidade</option>
                    <option value="TEXT">Texto livre</option>
                  </select>
                </div>
                <input
                  id={`question-prompt-${question.id}`}
                  value={question.prompt}
                  onFocus={() => setActiveQuestion(questionIndex)}
                  onChange={(event) => updateQuestion(activeSection, questionIndex, { prompt: event.target.value })}
                />
                <div className="form-question-tools">
                  <label><input type="checkbox" checked={question.required} onChange={(event) => updateQuestion(activeSection, questionIndex, { required: event.target.checked })} /> Obrigatória</label>
                  <button type="button" aria-label={`Mover pergunta ${questionIndex + 1} para cima`} disabled={questionIndex === 0} onClick={() => {
                    updateSection(activeSection, { questions: moveItem(section.questions, questionIndex, questionIndex - 1) })
                    setActiveQuestion(questionIndex - 1)
                  }}>↑</button>
                  <button type="button" aria-label={`Mover pergunta ${questionIndex + 1} para baixo`} disabled={questionIndex === section.questions.length - 1} onClick={() => {
                    updateSection(activeSection, { questions: moveItem(section.questions, questionIndex, questionIndex + 1) })
                    setActiveQuestion(questionIndex + 1)
                  }}>↓</button>
                  <button type="button" onClick={() => {
                    updateSection(activeSection, { questions: section.questions.filter((_, index) => index !== questionIndex) })
                    setActiveQuestion(Math.max(0, questionIndex - 1))
                  }}>Remover</button>
                </div>

                {(question.type === 'MULTIPLE_CHOICE' || question.type === 'SINGLE_CHOICE') && (
                  <div className="form-options">
                    {question.options.map((option, optionIndex) => (
                      <div key={option.id}>
                        <span aria-hidden="true">{question.type === 'MULTIPLE_CHOICE' ? '▢' : '○'}</span>
                        <input aria-label={`Alternativa ${optionIndex + 1}`} value={option.label} onChange={(event) => {
                          const options = question.options.map((item, index) => index === optionIndex ? { ...item, label: event.target.value } : item)
                          updateQuestion(activeSection, questionIndex, { options })
                        }} />
                        <button type="button" aria-label={`Mover alternativa ${optionIndex + 1} para cima`} disabled={optionIndex === 0} onClick={() => updateQuestion(activeSection, questionIndex, { options: moveItem(question.options, optionIndex, optionIndex - 1) })}>↑</button>
                        <button type="button" aria-label={`Mover alternativa ${optionIndex + 1} para baixo`} disabled={optionIndex === question.options.length - 1} onClick={() => updateQuestion(activeSection, questionIndex, { options: moveItem(question.options, optionIndex, optionIndex + 1) })}>↓</button>
                        <button type="button" aria-label={`Remover alternativa ${optionIndex + 1}`} onClick={() => updateQuestion(activeSection, questionIndex, { options: question.options.filter((_, index) => index !== optionIndex) })}>×</button>
                      </div>
                    ))}
                    <button type="button" className="form-text-button" onClick={() => updateQuestion(activeSection, questionIndex, { options: [...question.options, { id: crypto.randomUUID(), label: '' }] })}>+ Adicionar alternativa</button>
                  </div>
                )}

                {(question.type === 'STARS' || question.type === 'SEVERITY') && (
                  <div className="form-scale">
                    {question.scaleLabels.map((label, index) => (
                      <label key={index}>{index + 1}<input value={label} onChange={(event) => {
                        const scaleLabels = [...question.scaleLabels]
                        scaleLabels[index] = event.target.value
                        updateQuestion(activeSection, questionIndex, { scaleLabels })
                      }} /></label>
                    ))}
                  </div>
                )}

                {question.type === 'IMAGE' && (
                  <div className="form-image-fields">
                    <label>Imagem no enunciado<input type="file" accept="image/jpeg,image/png" onChange={(event) => handleImage(event, section.id, question.id, 'promptImage')} /></label>
                    <label>Imagem da resposta<input type="file" accept="image/jpeg,image/png" onChange={(event) => handleImage(event, section.id, question.id, 'answerImage')} /></label>
                  </div>
                )}
              </article>
            ))}
            <button type="button" className="form-button form-button--secondary" onClick={() => {
              updateSection(activeSection, { questions: [...section.questions, createQuestion()] })
              setActiveQuestion(section.questions.length)
            }}>+ Adicionar pergunta</button>
          </section>
        </div>
      </div>

      {pendingExit && (
        <div className="form-dialog-backdrop" role="presentation">
          <section className="form-dialog" role="dialog" aria-modal="true" aria-labelledby="exit-title">
            <h2 id="exit-title">{dirty ? 'Há alterações não salvas' : 'Há uma referência local de recuperação'}</h2>
            <p>
              {!conflictReference
                ? 'Salve, descarte as alterações ou continue editando.'
                : dirty
                  ? 'Ao sair, a referência local de recuperação será descartada, mesmo que você salve.'
                  : 'Ao sair, a referência local de recuperação será descartada.'}
            </p>
            <div>
              {dirty && (
                <button type="button" className="form-button" onClick={() => handleSave(pendingExit)} disabled={saving || conflictLoading}>
                  Salvar e sair
                </button>
              )}
              <button type="button" className="form-button form-button--danger" onClick={() => pendingExit()} disabled={saving}>
                {!conflictReference
                  ? 'Descartar alterações e sair'
                  : dirty ? 'Descartar trabalho e referência e sair' : 'Descartar referência e sair'}
              </button>
              <button type="button" className="form-button form-button--secondary" onClick={() => setPendingExit(null)} disabled={saving}>
                Continuar editando
              </button>
            </div>
          </section>
        </div>
      )}
    </main>
  )
}

function fileToBase64(file: File) {
  return new Promise<string>((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => {
      const result = String(reader.result)
      resolve(result.slice(result.indexOf(',') + 1))
    }
    reader.onerror = () => reject(reader.error)
    reader.readAsDataURL(file)
  })
}

export default FormEditor
