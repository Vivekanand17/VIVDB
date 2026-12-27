import { useMemo, useSyncExternalStore } from 'react'

// Page state that outlives the page component, so a query and its results stay put
// while the user visits other pages. Values live in memory and are mirrored to
// sessionStorage (this tab only) to survive a reload.
const PREFIX = 'vivdb_page:'
const OWNER_KEY = 'vivdb_page_owner'

const values = new Map()
const listeners = new Set()
let session = 0

const subscribe = (listener) => {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

const read = (key, initial, store) => {
  if (!values.has(key)) {
    let value = initial
    if (store) {
      try {
        const saved = sessionStorage.getItem(PREFIX + key)
        if (saved !== null) value = JSON.parse(saved)
      } catch { /* unreadable: use the initial value */ }
    }
    values.set(key, value)
  }
  return values.get(key)
}

const write = (key, value, store, toStorage) => {
  values.set(key, value)
  if (store) {
    try {
      sessionStorage.setItem(PREFIX + key, JSON.stringify(toStorage ? toStorage(value) : value))
    } catch {
      // Too large for sessionStorage: keep it in memory and drop the outdated copy.
      try { sessionStorage.removeItem(PREFIX + key) } catch { /* storage unavailable */ }
    }
  }
  listeners.forEach((listener) => listener())
}

/**
 * useState whose value survives navigation. The setter also works after the page has
 * unmounted, so a request still running when the user leaves can deliver its result.
 * `store: false` keeps the value in memory only; `toStorage` filters what is mirrored.
 */
export function usePageState(key, initial, { store = true, toStorage } = {}) {
  const value = useSyncExternalStore(subscribe, () => read(key, initial, store))
  const setValue = useMemo(() => {
    const mountedIn = session
    return (next) => {
      if (mountedIn !== session) return // a late response from a previous user's session
      write(key, typeof next === 'function' ? next(read(key, initial, store)) : next, store, toStorage)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key])
  return [value, setValue]
}

export function clearAllPageState() {
  session += 1
  values.clear()
  try {
    Object.keys(sessionStorage)
      .filter((key) => key.startsWith(PREFIX) || key === OWNER_KEY)
      .forEach((key) => sessionStorage.removeItem(key))
  } catch { /* storage unavailable */ }
  listeners.forEach((listener) => listener())
}

/** Ties the saved state to a user, discarding whatever a different user left behind. */
export function bindPageState(userId) {
  try {
    if (sessionStorage.getItem(OWNER_KEY) === String(userId)) return
  } catch { /* storage unavailable: fall through and start clean */ }
  clearAllPageState()
  try { sessionStorage.setItem(OWNER_KEY, String(userId)) } catch { /* storage unavailable */ }
}
