function decodeBase64Url(value) {
  const normalized = value.replace(/-/g, '+').replace(/_/g, '/')
  const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, '=')
  return decodeURIComponent(
    atob(padded)
      .split('')
      .map((char) => `%${char.charCodeAt(0).toString(16).padStart(2, '0')}`)
      .join(''),
  )
}

export function decodeJwt(token) {
  if (!token) return null
  try {
    const [, payload] = token.split('.')
    if (!payload) return null
    return JSON.parse(decodeBase64Url(payload))
  } catch {
    return null
  }
}

export function userFromToken(token) {
  const claims = decodeJwt(token)
  if (!claims) return null

  const rawRole = claims.role || claims.authority || claims.roles
  const role = Array.isArray(rawRole) ? rawRole[0] : rawRole
  const normalizedRole = String(role || '').replace(/^ROLE_/, '')

  return {
    userId: claims.userId ?? claims.id ?? null,
    email: claims.sub ?? claims.email ?? '',
    role: normalizedRole || null,
    expiresAt: claims.exp ? claims.exp * 1000 : null,
  }
}
