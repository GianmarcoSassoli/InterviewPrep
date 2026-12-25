import { defaultKeymap, history, historyKeymap, indentWithTab } from '@codemirror/commands'
import { css } from '@codemirror/lang-css'
import { html } from '@codemirror/lang-html'
import { javaLanguage } from '@codemirror/lang-java'
import { javascript } from '@codemirror/lang-javascript'
import { json } from '@codemirror/lang-json'
import { xml } from '@codemirror/lang-xml'
import {
  bracketMatching,
  HighlightStyle,
  indentOnInput,
  indentUnit,
  LanguageSupport,
  syntaxHighlighting,
} from '@codemirror/language'
import { highlightSelectionMatches, search, searchKeymap } from '@codemirror/search'
import { EditorState, type Extension } from '@codemirror/state'
import {
  drawSelection,
  EditorView,
  highlightActiveLine,
  highlightActiveLineGutter,
  keymap,
  lineNumbers,
} from '@codemirror/view'
import { styleTags, tags } from '@lezer/highlight'

/** Java, distinguendo anche i nomi di classi e metodi dove vengono definiti. */
const java = () =>
  new LanguageSupport(
    javaLanguage.configure({
      props: [
        styleTags({
          'MethodDeclaration/Definition': tags.function(tags.definition(tags.variableName)),
          'ClassDeclaration/Definition InterfaceDeclaration/Definition': tags.className,
          'RecordDeclaration/Definition EnumDeclaration/Definition': tags.className,
          'ConstructorDeclaration/Definition': tags.className,
          'MarkerAnnotation Annotation': tags.annotation,
          record: tags.definitionKeyword,
        }),
      ],
    }),
  )

const LINGUAGGI: Record<string, () => Extension> = {
  java,
  js: () => javascript({ jsx: true }),
  jsx: () => javascript({ jsx: true }),
  ts: () => javascript({ typescript: true }),
  tsx: () => javascript({ jsx: true, typescript: true }),
  css,
  html,
  json,
  xml,
}

/** Un colore per ogni ruolo. I valori, per tema chiaro e scuro, stanno in stile.css. */
const COLORI = HighlightStyle.define([
  { tag: [tags.keyword, tags.modifier, tags.operatorKeyword, tags.self], class: 'cm-parola' },
  { tag: [tags.typeName, tags.className, tags.tagName, tags.namespace], class: 'cm-tipo' },
  {
    tag: [
      tags.function(tags.variableName),
      tags.function(tags.definition(tags.variableName)),
      tags.function(tags.propertyName),
    ],
    class: 'cm-metodo',
  },
  { tag: [tags.string, tags.character, tags.attributeValue, tags.regexp], class: 'cm-testo' },
  { tag: [tags.number, tags.bool, tags.null, tags.atom, tags.unit, tags.color], class: 'cm-numero' },
  { tag: [tags.annotation, tags.meta, tags.attributeName], class: 'cm-nota' },
  { tag: tags.comment, class: 'cm-commento' },
])

const FRASI = {
  Find: 'Cerca',
  Replace: 'Sostituisci',
  next: 'avanti',
  previous: 'indietro',
  all: 'tutti',
  'match case': 'maiuscole',
  regexp: 'regexp',
  'by word': 'parola intera',
  replace: 'sostituisci',
  'replace all': 'sostituisci tutti',
  close: 'chiudi',
  'current match': 'risultato attuale',
  'on line': 'alla riga',
}

export function estensioni(percorso: string, salva: () => void): Extension {
  const tipo = percorso.split('.').at(-1) ?? ''
  return [
    lineNumbers(),
    highlightActiveLine(),
    highlightActiveLineGutter(),
    drawSelection(),
    history(),
    indentOnInput(),
    bracketMatching(),
    highlightSelectionMatches({ minSelectionLength: 3 }),
    search({ top: true }),
    indentUnit.of(tipo === 'java' ? '    ' : '  '),
    syntaxHighlighting(COLORI),
    LINGUAGGI[tipo]?.() ?? [],
    EditorState.phrases.of(FRASI),
    EditorView.contentAttributes.of({ 'aria-label': `Codice di ${percorso}` }),
    keymap.of([
      { key: 'Mod-s', run: () => (salva(), true) },
      indentWithTab,
      ...searchKeymap,
      ...historyKeymap,
      ...defaultKeymap,
    ]),
  ]
}
