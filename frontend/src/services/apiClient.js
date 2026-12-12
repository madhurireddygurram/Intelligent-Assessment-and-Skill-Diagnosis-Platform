
import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env?.VITE_API_BASE_URL || '',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 15000,
  withCredentials: true,
});

// Read a cookie by name.
function getCookie(name) {
  const cookies = document.cookie
    .split(';')
    .map(cookie => cookie.trim());

  const target = cookies.find(cookie =>
    cookie.startsWith(`${name}=`)
  );

  return target
    ? decodeURIComponent(target.substring(name.length + 1))
    : null;
}

// Attach CSRF token to requests that modify server data.
apiClient.interceptors.request.use(config => {
  const method = (config.method || 'get').toLowerCase();

  const protectedMethods = [
    'post',
    'put',
    'patch',
    'delete',
  ];

  if (protectedMethods.includes(method)) {
    const csrfToken = getCookie('XSRF-TOKEN');

    if (csrfToken) {
      config.headers = config.headers || {};
      config.headers['X-XSRF-TOKEN'] = csrfToken;
    }
  }

  return config;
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

  const withoutPrefix = trimmed.replace(
    /^[a-zA-Z0-9_]+:\s*/,
    ''
  );

  if (
    withoutPrefix.toLowerCase() ===
    'enter a valid email address'
  ) {
    return 'Please enter a valid email address.';
  }

  return withoutPrefix;
}

export function extractApiError(
  error,
  fallback = 'Something went wrong. Please try again.'
) {
  if (!error) return fallback;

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
      const candidate = sanitizeMessage(
        data.message || data.error
      );

      if (candidate) return candidate;
    }

    if (status === 401) {
      return 'Authentication failed. Please check your credentials.';
    }

    if (status === 403) {
      return 'You do not have permission to perform this action.';
    }

    if (status === 404) {
      return 'The requested item could not be found.';
    }

    if (status >= 500) {
      return 'A server error occurred. Please try again later.';
    }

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
