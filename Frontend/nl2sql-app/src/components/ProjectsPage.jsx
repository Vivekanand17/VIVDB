import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'

export default function ProjectsPage() {
  const [projects, setProjects] = useState([]); const [name, setName] = useState(''); const [description, setDescription] = useState('')
  const load = async () => { const res = await apiFetch('/api/projects'); if (res.ok) setProjects(await res.json()) }; useEffect(() => { load() }, [])
  const create = async () => { if (!name.trim()) return; const res = await apiFetch('/api/projects', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ name, description }) }); if (res.ok) { setName(''); setDescription(''); load() } }
  const remove = async (id) => { if ((await apiFetch(`/api/projects/${id}`, { method: 'DELETE' })).ok) setProjects(projects.filter(project => project.id !== id)) }
  return <div className="max-w-5xl mx-auto px-6 py-16"><h1 className="text-4xl font-bold grad-text mb-8">Saved Projects</h1><div className="rounded-2xl border bg-white/70 dark:bg-slate-900/50 p-5 mb-8"><div className="flex gap-3"><input value={name} onChange={e => setName(e.target.value)} placeholder="Project name" className="flex-1 rounded-xl border p-3 bg-transparent" /><input value={description} onChange={e => setDescription(e.target.value)} placeholder="Description" className="flex-1 rounded-xl border p-3 bg-transparent" /><button onClick={create} className="rounded-xl bg-indigo-600 text-white px-5">Create</button></div></div><div className="grid md:grid-cols-2 gap-4">{projects.map(project => <div key={project.id} className="rounded-2xl border bg-white/70 dark:bg-slate-900/50 p-5"><div className="flex justify-between"><h2 className="font-semibold text-xl">{project.name}</h2><button onClick={() => remove(project.id)} className="text-red-500">Delete</button></div><p className="mt-2 opacity-75">{project.description || 'No description'}</p></div>)}</div></div>
}
