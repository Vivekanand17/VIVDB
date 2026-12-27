import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import ExportButtons from './ExportButtons'

export default function AdvancedQueryHistoryPage() {
  const [items, setItems] = useState([])
  const [search, setSearch] = useState('')
  const [bookmarked, setBookmarked] = useState(false)
  const [error, setError] = useState('')
  const load = async () => { setError(''); const params = new URLSearchParams(); if (search) params.set('search', search); if (bookmarked) params.set('bookmarked', 'true'); const res = await apiFetch(`/api/query-history?${params}`); if (res.ok) setItems(await res.json()); else setError('Could not load query history.') }
  useEffect(() => { load().catch(() => setError('Could not load query history.')) }, [bookmarked])
  const remove = async (id) => { if ((await apiFetch(`/api/query-history/${id}`, { method: 'DELETE' })).ok) setItems(items.filter(item => item.id !== id)) }
  const toggle = async (item) => { const next = !item.bookmarked; const res = await apiFetch(`/api/query-history/${item.id}/bookmark?value=${next}`, { method: 'PATCH' }); if (res.ok) setItems(items.map(current => current.id === item.id ? { ...current, bookmarked: next } : current)) }
  return <div className="max-w-6xl mx-auto px-6 py-16"><div className="flex flex-wrap items-center justify-between gap-4 mb-8"><h1 className="text-4xl font-bold grad-text">Query History</h1><ExportButtons /></div><div className="flex gap-3 mb-6"><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search SQL" className="flex-1 rounded-xl border p-3 bg-white/70 dark:bg-slate-900/50" /><button onClick={load} className="rounded-xl px-5 bg-indigo-600 text-white">Search</button><button onClick={() => setBookmarked(!bookmarked)} className="rounded-xl px-4 border">{bookmarked ? 'All queries' : 'Bookmarks'}</button></div><div className="space-y-4">{items.map(item => <div key={item.id} className="rounded-2xl border bg-white/70 dark:bg-slate-900/50 p-5"><div className="flex justify-between gap-4"><div><p className="font-semibold">{item.prompt || 'SQL query'}</p><pre className="mt-2 whitespace-pre-wrap text-sm text-slate-600 dark:text-slate-300">{item.sql}</pre></div><div className="flex gap-2 text-sm"><button onClick={() => toggle(item)}>{item.bookmarked ? '★' : '☆'}</button><button onClick={() => remove(item.id)} className="text-red-500">Delete</button></div></div><p className="mt-3 text-xs opacity-70">{item.status} · {item.rowCount} rows · {item.durationMs} ms</p></div>)}{error && <p className="text-center text-red-500">{error}</p>}{!error && items.length === 0 && <p className="text-center opacity-70">No query history yet.</p>}</div></div>
}
