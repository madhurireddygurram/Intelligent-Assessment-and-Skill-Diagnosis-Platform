import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env?.VITE_API_BASE_URL || '',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 15000,
});

function sanitizeMessage(raw) {
  if (!raw || typeof raw !== 'string') return '';
  const trimmed = raw.trim();
  if (!trimmed) return '';

  const lower = trimmed.toLowerCase();
  if (
    lower.includes('sqlexception') ||
    lower.includes('stacktrace') ||
    lower.includes('exception in') ||
    lower.includes('at com.exam.')
  ) {
    return 'Something went wrong while processing your request. Please try again.';
  }

  // Strip validation field prefixes like "email: Enter a valid email address"
  const withoutPrefix = trimmed.replace(/^[a-zA-Z0-9_]+:\s*/, '');
  if (withoutPrefix.toLowerCase() === 'enter a valid email address') {
    return 'Please enter a valid email address.';
  }
  return withoutPrefix;
}

/**
 * Normalizes API errors into clear, user-friendly messages without exposing
 * stack traces, SQL details, endpoint paths, or sensitive request payloads.
 */
export function extractApiError(error, fallback = 'Something went wrong. Please try again.') {
  if (!error) return fallback;

  // Log safe technical diagnostics for developers (never log request body/passwords)
  console.error('[API Error]', {
    method: error?.config?.method?.toUpperCase(),
    url: error?.config?.url,
    status: error?.response?.status ?? 'NETWORK_ERROR',
  });

  if (error.response) {
    const { data, status } = error.response;

    if (typeof data === 'string') {
      const clean = sanitizeMessage(data);
      if (clean) return clean;
    }

    if (data && typeof data === 'object') {
      const candidate = sanitizeMessage(data.message || data.error);
      if (candidate) return candidate;
    }

    if (status === 401) return 'Authentication failed. Please check your credentials.';
    if (status === 404) return 'The requested item could not be found.';
    if (status >= 500) return 'A server error occurred. Please try again later.';
    return fallback;
  }

  if (error.code === 'ECONNABORTED') {
    return 'The request timed out. Please try again.';
  }

  if (error.request) {
    return 'Unable to connect to the server. Please try again later.';
  }

  return fallback;
}

export default apiClient;
