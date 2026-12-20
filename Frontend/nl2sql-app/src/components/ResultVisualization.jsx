import { useMemo, useState } from 'react'

const numeric = (value) => typeof value === 'number' || (!Number.isNaN(Number(value)) && value !== '')

export default function ResultVisualization({ rows = [] }) {
  const [view, setView] = useState('auto')
  const recommendation = useMemo(() => {
    if (!rows.length || Object.keys(rows[0]).length < 2) return 'table'
    const keys = Object.keys(rows[0]); if (numeric(rows[0][keys[1]])) return 'bar'; return 'table'
  }, [rows])
  const chart = view === 'auto' ? recommendation : view
  if (!rows.length) return null
  const keys = Object.keys(rows[0]); const labels = rows.slice(0, 20).map(row => String(row[keys[0]] ?? ''))
  const values = rows.slice(0, 20).map(row => Number(row[keys[1]]) || 0); const max = Math.max(...values, 1)
  const download = () => { const blob = new Blob([JSON.stringify(rows, null, 2)], { type: 'application/json' }); const url = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = 'query-results.json'; a.click(); URL.revokeObjectURL(url) }
  return <div className="mt-5 rounded-2xl border bg-white/60 dark:bg-slate-900/40 p-4"><div className="flex flex-wrap items-center justify-between gap-3 mb-4"><h3 className="font-semibold">Visualization <span className="text-xs opacity-60">Recommended: {recommendation}</span></h3><div className="flex gap-2"><select value={view} onChange={e => setView(e.target.value)} className="rounded-lg border p-2 bg-transparent"><option value="auto">Auto</option><option value="table">Table</option><option value="bar">Bar</option></select><button onClick={download} className="rounded-lg border px-3 py-2 text-sm">Download JSON</button></div></div>{chart === 'bar' && numeric(rows[0][keys[1]]) ? <svg viewBox="0 0 800 300" className="w-full h-72" role="img" aria-label="Bar chart">{values.map((value, index) => { const x = 40 + index * (720 / values.length); const height = (value / max) * 220; return <g key={index}><rect x={x} y={250-height} width={Math.max(8, 680/values.length)} height={height} fill="#6366f1" rx="4" /><text x={x} y="270" fontSize="10" transform={`rotate(35 ${x} 270)`}>{labels[index].slice(0, 14)}</text></g> })}</svg> : <div className="overflow-auto"><table className="min-w-full text-sm"><thead><tr>{keys.map(key => <th key={key} className="text-left p-2 border-b">{key}</th>)}</tr></thead><tbody>{rows.slice(0, 50).map((row, index) => <tr key={index}>{keys.map(key => <td key={key} className="p-2 border-b">{String(row[key] ?? '')}</td>)}</tr>)}</tbody></table></div>}</div>
}
