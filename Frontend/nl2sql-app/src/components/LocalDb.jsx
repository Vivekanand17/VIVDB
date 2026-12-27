import { useEffect, useState } from 'react'
import { motion } from 'framer-motion'
import { ClipboardCopy, Check, PlayCircle, Link, Database, XCircle, CheckCircle } from 'lucide-react'
import { apiFetch } from '../api/client'
import { usePageState } from '../state/pageState'
import ERDiagram from './ERDiagram'
import ResultVisualization from './AdvancedResultVisualization'

const schemaToDiagram = (schema) => ({
  entities: (schema?.tables || []).map((table) => ({
    name: table.name,
    attributes: (table.columns || []).map((column) => ({
      name: column.name,
      type: column.dataType,
      primaryKey: column.primaryKey,
      foreignKey: false,
    })),
  })),
  relationships: (schema?.tables || []).flatMap((table) => (table.relationships || []).map((relationship) => ({
    from: table.name,
    to: relationship.referencedTable,
    type: `${relationship.column} → ${relationship.referencedColumn}`,
  }))),
})

const dialectFor = (dbType) => dbType === 'POSTGRESQL' ? 'POSTGRES' : dbType === 'SQLITE' ? 'SQLITE' : 'MYSQL'

const emptyDbForm = { dbType: 'MYSQL', host: 'localhost', port: '3306', database: '', username: '', password: '' }
const withoutPassword = (form) => ({ ...form, password: '' })

export default function LocalDb() {
  const [stage, setStage] = usePageState('local.stage', 'connect')
  const [dbForm, setDbForm] = usePageState('local.dbForm', emptyDbForm, { toStorage: withoutPassword })
  const [loading, setLoading] = usePageState('local.loading', false, { store: false })
  const [nlQuery, setNlQuery] = usePageState('local.nlQuery', '')
  const [sql, setSql] = usePageState('local.sql', '')
  const [rows, setRows] = usePageState('local.rows', [])
  const [copied, setCopied] = useState(false)
  const [toast, setToast] = useState(null)
  const [selectedType, setSelectedType] = usePageState('local.selectedType', 'select') // ✅ query type
  const [connectionId, setConnectionId] = usePageState('local.connectionId', null)
  const [schema, setSchema] = usePageState('local.schema', null)
  const [connections, setConnections] = useState([])
  const [editingId, setEditingId] = usePageState('local.editingId', null)

  const showToast = (type, message) => {
    setToast({ type, message })
    setTimeout(() => setToast(null), 2500)
  }

  const onChange = (e) => setDbForm({ ...dbForm, [e.target.name]: e.target.value })

  const loadConnections = async () => {
    const res = await apiFetch('/api/connections')
    if (res.ok) setConnections(await res.json())
  }

  useEffect(() => { loadConnections().catch(() => {}) }, [])

  const switchConnection = async (connection) => {
    setDbForm({ dbType: connection.dbType, host: connection.host, port: connection.port, database: connection.database, username: connection.username, password: '' })
    setConnectionId(connection.id)
    setEditingId(null)
    const res = await apiFetch(`/api/connections/${connection.id}/schema`)
    if (res.ok) setSchema(await res.json())
    setStage('query')
  }

  const newConnection = () => {
    setDbForm(emptyDbForm)
    setConnectionId(null)
    setEditingId(null)
    setSchema(null)
    setStage('connect')
  }

  const clearQuery = () => {
    setNlQuery('')
    setSql('')
    setRows([])
  }

  const editConnection = (connection) => {
    setDbForm({ dbType: connection.dbType, host: connection.host, port: connection.port, database: connection.database, username: connection.username, password: '' })
    setConnectionId(connection.id)
    setEditingId(connection.id)
    setStage('connect')
  }

  const deleteConnection = async (id) => {
    const res = await apiFetch(`/api/connections/${id}`, { method: 'DELETE' })
    if (res.ok) {
      setConnections((items) => items.filter((item) => item.id !== id))
      if (connectionId === id) { setConnectionId(null); setSchema(null); setStage('connect') }
      showToast('success', 'Connection deleted.')
    } else showToast('error', 'Unable to delete connection.')
  }

  const connectDb = async () => {
    if (!dbForm.database.trim() || (dbForm.dbType !== 'MONGODB' && !dbForm.username.trim())) {
      showToast('error', 'Please fill all required fields.')
      return
    }

    setLoading(true)
    try {
      const connectionRequest = { name: dbForm.database, ...dbForm }
      const res = await apiFetch('/api/connections/test', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(connectionRequest)
      })
      const data = await res.json()
      if (data.success) {
        const saveRes = await apiFetch(editingId ? `/api/connections/${editingId}` : '/api/connections', {
          method: editingId ? 'PUT' : 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(connectionRequest)
        })
        const saved = await saveRes.json()
        setConnectionId(saved.id)
        setEditingId(null)
        await loadConnections()
        const schemaRes = await apiFetch(`/api/connections/${saved.id}/schema`)
        if (schemaRes.ok) setSchema(await schemaRes.json())
        setStage('query')
        showToast('success', 'Database connected and schema loaded!')
      } else {
        showToast('error', `Connection failed: ${data.message}`)
      }
    } catch (err) {
      showToast('error', `Error: ${err.message}`)
    } finally {
      setLoading(false)
    }
  }

  // ✅ Updated: sends db info + queryType to backend
  const convertAndExecute = async () => {
    if (!nlQuery.trim()) return showToast('error', 'Enter a natural language query!')

    setLoading(true)
    try {
      // Translate request
      const translateRes = await apiFetch('/api/translate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          text: nlQuery,
          connectionId,
          naturalLanguagePrompt: nlQuery,
          dialect: dialectFor(dbForm.dbType),
          queryType: selectedType,
          ...dbForm
        })
      })

      const translateData = await translateRes.json()
      const sqlQuery = translateData.sql
      // On failure the API puts an error message in `sql` and sets `warning`; don't run that as a query.
      if (!sqlQuery || translateData.warning) {
        showToast('error', translateData.warning || translateData.message || 'Failed to generate SQL query!')
        setLoading(false)
        return
      }

      setSql(sqlQuery)
      setRows([])

      // ✅ FIXED: include queryType in execute call
      const execRes = await apiFetch('/api/execute', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...dbForm,
          connectionId,
          naturalLanguagePrompt: nlQuery,
          sql: sqlQuery,
          queryType: selectedType
        })
      })

      const execData = await execRes.json()
      if (execData.success) {
        setRows(execData.rows || [])
        showToast('success', 'Query executed successfully!')
      } else {
        showToast('error', execData.message || 'Execution failed.')
      }
    } catch (err) {
      showToast('error', `Error: ${err.message}`)
    } finally {
      setLoading(false)
    }
  }

  const copySQL = async () => {
    if (!sql) return
    await navigator.clipboard.writeText(sql)
    setCopied(true)
    showToast('success', 'SQL copied to clipboard!')
    setTimeout(() => setCopied(false), 1500)
  }

  return (
    <>
      {/* Animated heading */}
      <div className="mx-auto max-w-7xl px-4 pt-16 md:pt-20 pb-2">
        <motion.h1
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6 }}
          className="text-4xl md:text-6xl font-extrabold tracking-tight leading-tight mb-4 text-center"
        >
          Your <span className="grad-text">Business</span> Questions, <span className="grad-text">Answered By</span> Your Database
        </motion.h1>
      </div>

      <section className="relative min-h-screen flex items-center justify-center pt-4 px-4" style={{ marginTop: "-100px" }}>
        {/* Toast */}
        {toast && (
          <div className="fixed top-5 left-1/2 transform -translate-x-1/2 z-50">
            <motion.div
              initial={{ opacity: 0, y: -20 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -20 }}
              className={`flex items-center gap-3 px-6 py-4 rounded-3xl shadow-lg backdrop-blur-lg
              ${toast.type === 'success' ? 'bg-green-500/95 text-white' : toast.type === 'error' ? 'bg-red-500/95 text-white' : 'bg-indigo-500/95 text-white'}
            `}
            >
              {toast.type === 'success' && <CheckCircle className="h-6 w-6" />}
              {toast.type === 'error' && <XCircle className="h-6 w-6" />}
              <span className="font-medium">{toast.message}</span>
            </motion.div>
          </div>
        )}

        {connections.length > 0 && (
          <div className="fixed right-4 top-24 z-40 w-72 glass rounded-2xl border border-white/30 shadow-glass p-4">
            <h3 className="font-semibold text-slate-700 dark:text-slate-200 mb-2">Saved connections</h3>
            <button onClick={newConnection} disabled={loading} className="mb-2 text-sm text-indigo-600 disabled:opacity-50">+ New connection</button>
            <div className="space-y-2 max-h-64 overflow-auto">
              {connections.map((connection) => (
                <div key={connection.id} className="rounded-xl bg-white/40 dark:bg-slate-900/40 p-2">
                  <button onClick={() => switchConnection(connection)} className="w-full text-left text-sm font-medium text-indigo-600">
                    {connection.name} <span className="text-xs opacity-70">({connection.dbType})</span>
                  </button>
                  <div className="mt-1 flex gap-2 text-xs">
                    <button onClick={() => editConnection(connection)} className="text-slate-600 dark:text-slate-300">Edit</button>
                    <button onClick={() => deleteConnection(connection.id)} className="text-red-500">Delete</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* CONNECT STAGE */}
        {stage === 'connect' && (
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
            className="glass w-full max-w-md rounded-3xl border border-white/30 shadow-glass p-8"
          >
            <h2 className="text-2xl font-bold mb-6 text-slate-700 dark:text-slate-200 flex items-center gap-2 justify-center">
              <Database className="h-6 w-6 text-indigo-500" /> Connect to a database
            </h2>

            <div className="grid grid-cols-1 gap-3">
              <select
                name="dbType"
                value={dbForm.dbType}
                onChange={onChange}
                className="rounded-2xl border border-slate-200/60 dark:border-slate-700/60 bg-white/70 dark:bg-slate-900/50 p-3 outline-none focus:ring-2 focus:ring-indigo-400"
              >
                <option value="MYSQL">MySQL</option>
                <option value="POSTGRESQL">PostgreSQL</option>
                <option value="SQLITE">SQLite</option>
                <option value="MONGODB">MongoDB</option>
              </select>
              {['host', 'port', 'database', 'username', 'password'].map((field) => (
                <input
                  key={field}
                  type={field === 'password' ? 'password' : 'text'}
                  name={field}
                  placeholder={field === 'database' ? 'Database Name' : field.charAt(0).toUpperCase() + field.slice(1)}
                  value={dbForm[field]}
                  onChange={onChange}
                  className="rounded-2xl border border-slate-200/60 dark:border-slate-700/60
                    bg-white/70 dark:bg-slate-900/50 p-3 outline-none focus:ring-2 focus:ring-indigo-400"
                />
              ))}
            </div>

            <div className="flex justify-center mt-6">
              <button
                onClick={connectDb}
                disabled={loading}
                className="inline-flex items-center gap-2 rounded-3xl px-6 py-3 font-semibold text-white bg-gradient-to-r from-indigo-500 to-purple-500
                  hover:shadow-[0_0_30px_rgba(99,102,241,0.5)] transition hover:scale-[1.02] disabled:opacity-60"
              >
                {loading ? (
                  <>
                    <span className="animate-spin inline-block h-4 w-4 border-2 border-white/70 border-t-transparent rounded-full" />
                    Connecting…
                  </>
                ) : (
                  <>
                    <Link className="h-5 w-5" /> {editingId ? 'Update connection' : 'Connect and save'}
                  </>
                )}
              </button>
            </div>
          </motion.div>
        )}

        {/* QUERY STAGE */}
        {stage === 'query' && (
          <div className="w-full max-w-6xl grid grid-cols-1 md:grid-cols-2 gap-6 md:gap-8">
            {/* LEFT PANEL */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5 }}
              className="glass rounded-3xl border border-white/30 shadow-glass p-6 md:p-8"
            >
              <div className="flex justify-center gap-3 mb-4">
                {['select', 'insert', 'update', 'delete', 'create', 'alter', 'drop'].map((type) => (
                  <button
                    key={type}
                    onClick={() => setSelectedType(type)}
                    className={`px-3 py-2 rounded-full text-sm font-semibold transition ${
                      selectedType === type
                        ? 'bg-indigo-500 text-white'
                        : 'bg-slate-200 dark:bg-slate-700 text-slate-800 dark:text-slate-200'
                    }`}
                  >
                    {type.toUpperCase()}
                  </button>
                ))}
              </div>
              {schema && (
                <div className="mb-4 rounded-2xl bg-indigo-500/10 px-4 py-3 text-sm text-slate-700 dark:text-slate-200">
                  <span className="font-semibold">{schema.databaseType}</span> schema loaded: {schema.tables?.length || 0} tables/collections
                  {connectionId && <span className="ml-2 text-xs opacity-70">Connection #{connectionId}</span>}
                </div>
              )}
              {schema?.tables?.length > 0 && (
                <div className="mb-4 rounded-2xl overflow-hidden">
                  <ERDiagram schema={schemaToDiagram(schema)} />
                </div>
              )}

              <label className="block text-xl font-semibold mb-2 text-slate-700 dark:text-slate-200">
                Natural Language Query
              </label>
              <textarea
                rows={8}
                value={nlQuery}
                onChange={(e) => setNlQuery(e.target.value)}
                placeholder="e.g., Show all employees from Pune"
                className="w-full resize-none rounded-2xl border border-slate-200/60 dark:border-slate-700/60
                  bg-white/70 dark:bg-slate-900/50 p-4 outline-none focus:ring-2 focus:ring-indigo-400"
              />
              <div className="flex justify-center gap-3 mt-4">
                <button
                  onClick={convertAndExecute}
                  disabled={loading}
                  className="inline-flex items-center gap-2 rounded-3xl px-5 py-3 font-semibold text-white bg-gradient-to-r from-indigo-500 to-purple-500
                    hover:shadow-[0_0_30px_rgba(99,102,241,0.5)] transition hover:scale-[1.02] disabled:opacity-60"
                >
                  {loading ? (
                    <>
                      <span className="animate-spin inline-block h-4 w-4 border-2 border-white/70 border-t-transparent rounded-full" />
                      Processing…
                    </>
                  ) : (
                    <>
                      <PlayCircle className="h-5 w-5" /> Convert & Execute
                    </>
                  )}
                </button>
                <button
                  onClick={clearQuery}
                  disabled={loading || !(nlQuery || sql || rows.length)}
                  className="rounded-3xl px-5 py-3 font-semibold border border-slate-300 dark:border-slate-600
                    text-slate-700 dark:text-slate-200 disabled:opacity-50"
                >
                  Clear
                </button>
              </div>
            </motion.div>

            {/* RIGHT PANEL */}
            <div className="flex flex-col gap-6">
              {/* SQL Output */}
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.05, duration: 0.5 }}
                className="glass rounded-3xl border border-white/30 shadow-glass p-6 flex flex-col"
              >
                <div className="flex items-center justify-between">
                  <label className="block text-xl font-semibold text-slate-700 dark:text-slate-200">
                    SQL Output
                  </label>
                  <button
                    onClick={copySQL}
                    className="inline-flex items-center gap-2 rounded-2xl px-3 py-1.5 border border-white/20 dark:border-white/10 glass hover:scale-105 transition"
                  >
                    {copied ? <Check className="h-4 w-4" /> : <ClipboardCopy className="h-4 w-4" />}
                    <span className="text-xs">{copied ? 'Copied' : 'Copy'}</span>
                  </button>
                </div>
                <pre className="mt-3 flex-1 overflow-auto rounded-2xl p-4 font-mono text-sm
                  bg-white/70 dark:bg-slate-900/50 border border-slate-200/60 dark:border-slate-700/60">
                  {sql || '-- SQL will appear here'}
                </pre>
              </motion.div>

              {/* Query Results */}
              {rows.length > 0 && (
                <motion.div
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.1, duration: 0.5 }}
                  className="glass rounded-3xl border border-white/30 shadow-glass p-6 flex flex-col"
                >
                  <h3 className="text-xl font-semibold mb-3 text-slate-700 dark:text-slate-200">Query Results</h3>
                  <div className="overflow-auto max-h-96 rounded-xl border border-slate-200/60 dark:border-slate-700/60">
                    <table className="min-w-full text-sm border-collapse">
                      <thead className="bg-indigo-100 dark:bg-indigo-800 sticky top-0">
                        <tr>
                          {Object.keys(rows[0]).map((col) => (
                            <th key={col} className="border-b px-3 py-2 text-left text-slate-800 dark:text-slate-100 font-medium">{col}</th>
                          ))}
                        </tr>
                      </thead>
                      <tbody>
                        {rows.map((r, i) => (
                          <tr key={i} className={i % 2 === 0 ? 'bg-white/50 dark:bg-slate-800' : 'bg-white/30 dark:bg-slate-700'}>
                            {Object.keys(r).map((c) => (
                              <td key={c} className="border-b px-3 py-2 text-slate-700 dark:text-slate-200">{r[c]}</td>
                            ))}
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </motion.div>
              )}
              {rows.length > 0 && <ResultVisualization rows={rows} />}
            </div>
          </div>
        )}
      </section>
    </>
  )
}
