export type Paste = {
  key: string;
  expiresAt: string | null;
  url: string;
  rawUrl: string;
};

export type NewPaste = {
  body: string;
  ttlSeconds: number;
  alias?: string;
};

const base = (import.meta.env?.VITE_API_BASE_URL);
const endpoint = `${base}/v1/pastes`;

export const pastePath = (key: string) => `/pastes/${encodeURIComponent(key)}`;
export const rawPath = (key: string) =>
  `${endpoint}/raw/${encodeURIComponent(key)}`;

export class PasteError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

const errors: Record<number, string> = {
  400: 'Check your paste content, alias, and expiration.',
  403: 'You don\'t have permission to perform this action.',
  404: 'This paste has expired, was deleted, or doesn\'t exist.',
  409: 'This alias is taken. Try a different one.',
  413: 'This paste is too large. Try shortening it.',
  429: 'Too many requests. Please try again later.',
};

async function request(url: string, options: RequestInit) {
  const response = await fetch(url, options);
  if (!response.ok) {
    throw new PasteError(
      response.status,
      errors[response.status] ?? 'Snipbin is unavailable. Try again later.',
    );
  }
  return response;
}

export function errorMessage(error: unknown) {
  return error instanceof PasteError
    ? error.message
    : 'Can\'t reach the Snipbin API. Check your connection and try again.';
}

export async function createPaste(data: NewPaste): Promise<Paste> {
  const response = await request(endpoint, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return response.json();
}

export async function readPaste(key: string, signal: AbortSignal) {
  const response = await request(`${endpoint}/${encodeURIComponent(key)}`, {
    signal,
  });
  const paste: Paste = await response.json();
  const raw = await request(rawPath(key), { signal });
  return { ...paste, body: await raw.text() };
}

export function deletePaste(key: string) {
  return request(`${endpoint}/${encodeURIComponent(key)}`, {
    method: 'DELETE',
  });
}
