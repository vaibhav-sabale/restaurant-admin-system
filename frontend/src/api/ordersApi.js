function resolveApiBase() {
  const configured = import.meta.env.VITE_API_BASE_URL?.trim();
  if (!configured) {
    return '/api';
  }
  const normalized = configured.replace(/\/+$/, '');
  return normalized.endsWith('/api') ? normalized : `${normalized}/api`;
}

export const API_BASE_URL = resolveApiBase();

async function request(path, options = {}) {
  const url = `${API_BASE_URL}${path}`;
  let response;

  try {
    response = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {}),
      },
      ...options,
    });
  } catch {
    throw new Error(
      `Unable to connect to the backend API (${API_BASE_URL}). Verify the Spring Boot server is running.`
    );
  }

  let payload = null;
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    payload = await response.json().catch(() => null);
  }

  if (!response.ok) {
    const fieldErrorText = payload?.fieldErrors
      ? Object.values(payload.fieldErrors).join('; ')
      : '';
    const message =
      payload?.message ||
      fieldErrorText ||
      `Request failed with status ${response.status}`;
    const err = new Error(message);
    err.status = response.status;
    err.payload = payload;
    throw err;
  }

  return payload;
}

export function fetchHealth() {
  return request('/health');
}

export function fetchDashboardStats() {
  return request('/orders/stats');
}

export function fetchOrders({ status = 'ALL', search = '' } = {}) {
  const trimmedSearch = search.trim();
  if (!trimmedSearch && status && status !== 'ALL') {
    return request(`/orders/status/${encodeURIComponent(status)}`);
  }

  const params = new URLSearchParams();
  if (status && status !== 'ALL') {
    params.set('status', status);
  }
  if (trimmedSearch) {
    params.set('search', trimmedSearch);
  }
  const qs = params.toString();
  return request(qs ? `/orders?${qs}` : '/orders');
}

export function fetchOrderById(orderId) {
  return request(`/orders/${encodeURIComponent(orderId)}`);
}

export function updateOrderStatus(orderId, status) {
  return request(`/orders/${encodeURIComponent(orderId)}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  });
}

export function createOrder(orderPayload) {
  return request('/orders', {
    method: 'POST',
    body: JSON.stringify(orderPayload),
  });
}

export function fetchMenuItems() {
  return request('/menu-items');
}
