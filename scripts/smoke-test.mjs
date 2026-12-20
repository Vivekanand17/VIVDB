const baseUrl = (process.env.SMOKE_BASE_URL || '').replace(/\/$/, '')
if (!baseUrl) throw new Error('SMOKE_BASE_URL is required')

const checks = [
  ['/api/translate/health', 'backend health'],
  ['/', 'frontend root'],
]

for (const [path, name] of checks) {
  const response = await fetch(`${baseUrl}${path}`, { redirect: 'follow' })
  if (!response.ok) throw new Error(`${name} failed: HTTP ${response.status}`)
  console.log(`PASS ${name}: ${response.status}`)
}
