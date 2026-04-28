const BASE_URL = import.meta.env.MODE === "development" ? "http://localhost:8080/api" : "/api";

class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.response = { status };
  }
}

const fetchWithTimeout = async (url, options = {}) => {
  const response = await fetch(`${BASE_URL}${url}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  });

  if (!response.ok) {
    throw new ApiError(response.status, `HTTP ${response.status}`);
  }
  
  const text = await response.text();
  const data = text ? JSON.parse(text) : {};
  return { data };
};

const api = {
  get: (url) => fetchWithTimeout(url, { method: 'GET' }),
  post: (url, body) => fetchWithTimeout(url, { method: 'POST', body: JSON.stringify(body) }),
  put: (url, body) => fetchWithTimeout(url, { method: 'PUT', body: JSON.stringify(body) }),
  delete: (url) => fetchWithTimeout(url, { method: 'DELETE' }),
};

export default api;
