// .vue 파일이 컴파일되는지 확인한다(스크립트와 템플릿 문법). 화면을 띄우지 않고도 문법 오류를 잡는다.
//   node scripts/check-sfc.mjs src/pages/A.vue src/components/B.vue   → 넘긴 파일만
//   node scripts/check-sfc.mjs                                        → src 아래 모든 .vue
import fs from 'node:fs'
import path from 'node:path'
import process from 'node:process'
import { parse, compileScript, compileTemplate } from '@vue/compiler-sfc'

function walk(dir) {
  if (!fs.existsSync(dir)) return []
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap(entry => {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) return walk(full)
    return entry.name.endsWith('.vue') ? [full] : []
  })
}

const message = error => {
  if (typeof error === 'string') return error
  const at = error?.loc?.start ? ` (${error.loc.start.line}:${error.loc.start.column})` : ''
  return `${error?.message || error}${at}`
}

function check(file) {
  const problems = []
  let source
  try { source = fs.readFileSync(file, 'utf8') }
  catch (error) { return [message(error)] }
  const id = file.replace(/[^a-zA-Z0-9]/g, '_')
  const { descriptor, errors } = parse(source, { filename: file })
  problems.push(...errors.map(message))
  if (errors.length) return problems

  let bindings
  if (descriptor.script || descriptor.scriptSetup) {
    try {
      bindings = compileScript(descriptor, { id, inlineTemplate: false }).bindings
    } catch (error) {
      problems.push(message(error))
      return problems
    }
  }
  if (descriptor.template) {
    try {
      const result = compileTemplate({
        source: descriptor.template.content,
        filename: file,
        id,
        compilerOptions: { bindingMetadata: bindings },
      })
      problems.push(...result.errors.map(message))
    } catch (error) {
      problems.push(message(error))
    }
  } else if (!descriptor.script && !descriptor.scriptSetup) {
    problems.push('template과 script가 모두 없습니다')
  }
  return problems
}

const files = process.argv.length > 2 ? process.argv.slice(2) : walk('src')
let failed = 0
for (const file of files) {
  const problems = check(file)
  if (problems.length) failed += 1
  for (const problem of problems) console.error(`${file}: ${problem}`)
}
console.log(`${files.length}개 확인, ${failed}개 오류`)
process.exit(failed ? 1 : 0)
