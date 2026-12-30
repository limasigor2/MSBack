import { readFile } from 'node:fs/promises'
import typescript from 'typescript'

export async function loadService(path) {
  const source = await readFile(new URL(path, import.meta.url), 'utf8')
  const { outputText } = typescript.transpileModule(source, {
    compilerOptions: { module: typescript.ModuleKind.ESNext },
  })
  return import(`data:text/javascript;base64,${Buffer.from(outputText).toString('base64')}`)
}
