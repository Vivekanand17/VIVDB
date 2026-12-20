import { apiFetch } from '../api/client'

export default function ExportButtons() {
  const download = async (path, filename) => {
    const response = await apiFetch(path)
    if (!response.ok) return
    const blob = await response.blob()
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    link.click()
    URL.revokeObjectURL(url)
  }

  return <div className="flex flex-wrap gap-2">
    <button onClick={() => download('/api/exports/query-history/csv', 'query-history.csv')} className="rounded-xl border px-3 py-2 text-sm">CSV</button>
    <button onClick={() => download('/api/exports/query-history/xlsx', 'query-history.xlsx')} className="rounded-xl border px-3 py-2 text-sm">Excel</button>
    <button onClick={() => download('/api/exports/query-history/pdf', 'query-history.pdf')} className="rounded-xl border px-3 py-2 text-sm">PDF</button>
    <button onClick={() => download('/api/exports/query-history/sql', 'query-history.sql')} className="rounded-xl border px-3 py-2 text-sm">SQL</button>
  </div>
}
