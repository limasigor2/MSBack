import { useEffect, useRef, useState, type ChangeEvent } from 'react'
import {
  getDraft,
  saveDraft,
  FormError,
  type FormDocument,
  type FormQuestion,
  type FormSection,
  type QuestionType,
} from './services/forms'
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
  const [exitDialog, setExitDialog] = useState(false)
  const savingRef = useRef(false)

  const dirty = savedDocument
    ? JSON.stringify(document) !== JSON.stringify(savedDocument)
    : JSON.stringify(document) !== JSON.stringify(initialDocument)

  useEffect(() => {
    if (!existingFormId) return
    const controller = new AbortController()
    getDraft(teamId, existingFormId, accessToken, controller.signal)
      .then(({ draft, etag: loadedEtag }) => {
        setDocument(normalizeDocument(draft.document))
        setSavedDocument(draft.document)
        setEtag(loadedEtag)
      })
      .catch((error) => {
        if (controller.signal.aborted) return
        setLoadingError(error instanceof FormError ? error.message : 'Não foi possível carregar o rascunho.')
      })
      .finally(() => setLoading(false))
    return () => controller.abort()
  }, [existingFormId, teamId, accessToken])

  function updateDocument(next: FormDocument) {
    setDocument(next)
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

  async function handleSave() {
    if (savingRef.current) return
    savingRef.current = true
    setSaving(true)
    setSaveError('')
    try {
      const result = existingFormId || etag
        ? await saveDraft(teamId, formId, document, accessToken, {
            type: 'update',
            etag: etag ?? '',
          })
        : await saveDraft(teamId, formId, document, accessToken, { type: 'create' })
      setEtag(result.etag)
      setSavedDocument(document)
      setSaved(true)
    } catch (error) {
      if (error instanceof FormError && error.status === 401) onSessionInvalid()
      else if (error instanceof FormError && error.status === 412) {
        setSaveError('O rascunho mudou em outra sessão. As alterações desta tela foram mantidas.')
      } else if (error instanceof FormError && error.code === 'team_inactive') {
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
    if (dirty) setExitDialog(true)
    else onBack()
  }

  async function handleImage(
    event: ChangeEvent<HTMLInputElement>,
    sectionIndex: number,
    questionIndex: number,
    field: 'promptImage' | 'answerImage',
  ) {
    const file = event.target.files?.[0]
    if (!file) return
    if (!['image/jpeg', 'image/png'].includes(file.type)) {
      setSaveError('Use uma imagem JPEG ou PNG.')
      return
    }
    if (file.size > 1_048_576) {
      setSaveError('A imagem excede o limite de 1 MiB.')
      return
    }
    const data = await fileToBase64(file)
    setDocument((current) => ({
      ...current,
      sections: current.sections.map((section, index) =>
        index === sectionIndex
          ? {
              ...section,
              questions: section.questions.map((question, index) =>
                index === questionIndex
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
    }))
    setSaved(false)
    setSaveError('')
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
          <p className="form-kicker">RAScunho {saved ? '· salvo' : '· alterações pendentes'}</p>
        </div>
        <div className="form-editor-actions">
          <button type="button" className="form-button form-button--secondary" onClick={() => setPreview(true)}>
            Pré-visualizar
          </button>
          <button type="button" className="form-button" onClick={handleSave} disabled={saving}>
            {saving ? 'Salvando...' : 'Salvar rascunho'}
          </button>
        </div>
      </header>

      {(saveError || saved) && (
        <p className={saveError ? 'form-notice form-notice--error' : 'form-notice'} role="status">
          {saveError || 'Rascunho salvo.'}
        </p>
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
                    <label>Imagem no enunciado<input type="file" accept="image/jpeg,image/png" onChange={(event) => handleImage(event, activeSection, questionIndex, 'promptImage')} /></label>
                    <label>Imagem da resposta<input type="file" accept="image/jpeg,image/png" onChange={(event) => handleImage(event, activeSection, questionIndex, 'answerImage')} /></label>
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

      {exitDialog && (
        <div className="form-dialog-backdrop" role="presentation">
          <section className="form-dialog" role="dialog" aria-modal="true" aria-labelledby="exit-title">
            <h2 id="exit-title">Há alterações não salvas</h2>
            <p>Salve, descarte ou continue editando.</p>
            <div>
              <button type="button" className="form-button" onClick={async () => {
                if (savingRef.current) return
                savingRef.current = true
                setSaving(true)
                setSaveError('')
                try {
                  const result = existingFormId || etag
                    ? await saveDraft(teamId, formId, document, accessToken, { type: 'update', etag: etag ?? '' })
                    : await saveDraft(teamId, formId, document, accessToken, { type: 'create' })
                  setEtag(result.etag)
                  setSavedDocument(document)
                  setSaved(true)
                  setExitDialog(false)
                  onBack()
                } catch (error) {
                  if (error instanceof FormError && error.status === 401) onSessionInvalid()
                  else setSaveError(error instanceof FormError ? error.message : 'Não foi possível salvar.')
                } finally {
                  savingRef.current = false
                  setSaving(false)
                }
              }}>Salvar rascunho</button>
              <button type="button" className="form-button form-button--danger" onClick={onBack}>Descartar</button>
              <button type="button" className="form-button form-button--secondary" onClick={() => setExitDialog(false)}>Continuar editando</button>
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
