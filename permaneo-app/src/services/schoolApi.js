// O modo institucional exige uma API autenticada. Nunca gravamos JWT ou dados escolares no navegador.
const configuredBase = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '');
export const schoolApiAvailable = /^https:\/\//.test(configuredBase) || /^http:\/\/(localhost|127\.0\.0\.1)(?::\d+)?$/.test(configuredBase);

export async function schoolRequest(path, { token, method = 'GET', body, signal } = {}) {
  if (!schoolApiAvailable) throw new Error('API institucional HTTPS não configurada.');
  const headers = { Accept: 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body && !(body instanceof FormData)) headers['Content-Type'] = 'application/json';
  const response = await fetch(`${configuredBase}/api${path}`, {
    method, headers, signal, cache: 'no-store',
    body: body instanceof FormData ? body : body ? JSON.stringify(body) : undefined,
  });
  const result = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error(result?.mensagem || `Falha na requisição (${response.status}).`);
  return result;
}

export async function allSchoolRows(path, token) {
  const rows = [];
  for (let page = 0; page < 100; page++) {
    const list = await schoolRequest(`${path}${path.includes('?') ? '&' : '?'}page=${page}&size=200`, { token });
    rows.push(...list);
    if (list.length < 200) return rows;
  }
  throw new Error('Há mais registros do que a página pode apresentar. Use filtros institucionais.');
}
