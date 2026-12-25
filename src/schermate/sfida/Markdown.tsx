import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'

/** Testo Markdown già impaginato. L'HTML dentro il testo non viene eseguito. */
export function Markdown({ testo }: { testo: string }) {
  return (
    <div className="markdown">
      <ReactMarkdown
        remarkPlugins={[remarkGfm]}
        components={{
          a: ({ children, href }) => (
            <a href={href} target="_blank" rel="noreferrer">
              {children}
            </a>
          ),
          table: ({ children }) => (
            <div className="tabella">
              <table>{children}</table>
            </div>
          ),
        }}
      >
        {testo}
      </ReactMarkdown>
    </div>
  )
}
