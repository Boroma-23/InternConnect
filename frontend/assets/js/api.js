/* InternConnect REST API Client with JWT Refresh & Honest Error Handling */
window.IC_API = (function () {
  const BASE = window.INTERNCONNECT_CONFIG.API_BASE;
  const TOKEN_KEY = 'ic_access_token';
  const REFRESH_KEY = 'ic_refresh_token';
  const USER_KEY = 'ic_user';
  let backendReachable = null;
  const DEVICE_KEY = 'ic_device_fingerprint';
  function getDeviceFingerprint() {
    try {
      let value = localStorage.getItem(DEVICE_KEY);
      if (!value && window.crypto?.getRandomValues) {
        const bytes = new Uint8Array(24);
        window.crypto.getRandomValues(bytes);
        value = Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('');
        localStorage.setItem(DEVICE_KEY, value);
      }
      return value || '';
    } catch (_) {
      return '';
    }
  }

  // Keep authentication across tabs and browser restarts. Migrate existing
  // session-scoped credentials once so current users are not unnecessarily logged out.
  function readAuthValue(key) {
    try {
      const persistent = localStorage.getItem(key);
      if (persistent) return persistent;
      const legacy = sessionStorage.getItem(key);
      if (legacy) localStorage.setItem(key, legacy);
      return legacy || '';
    } catch (_) {
      try { return sessionStorage.getItem(key) || ''; } catch (_) { return ''; }
    }
  }

  function writeAuthValue(key, value) {
    try { localStorage.setItem(key, value); } catch (_) { sessionStorage.setItem(key, value); }
  }

  function removeAuthValue(key) {
    try { localStorage.removeItem(key); } catch (_) {}
    try { sessionStorage.removeItem(key); } catch (_) {}
  }

  function getAccessToken() {
    return readAuthValue(TOKEN_KEY);
  }

  function getRefreshToken() {
    return readAuthValue(REFRESH_KEY);
  }

  function getUser() {
    try {
      const raw = readAuthValue(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (_) {
      return null;
    }
  }

  function setAuth(payload) {
    if (payload.accessToken) writeAuthValue(TOKEN_KEY, payload.accessToken);
    if (payload.refreshToken) writeAuthValue(REFRESH_KEY, payload.refreshToken);
    if (payload.user) {
      writeAuthValue(USER_KEY, JSON.stringify(payload.user));
      if (payload.user.preferredLanguage && payload.user.preferredLanguage !== 'fr') {
        localStorage.setItem('ic_lang', payload.user.preferredLanguage);
      } else if (payload.user.preferredLanguage === 'fr' && payload.user.frenchVerified) {
        localStorage.setItem('ic_lang', 'fr');
      }
    }
  }

  function updateUser(patch) {
    const current = getUser();
    if (!current || !patch || typeof patch !== 'object') return current;
    const updated = Object.assign({}, current, patch);
    writeAuthValue(USER_KEY, JSON.stringify(updated));
    return updated;
  }

  function clearAuth() {
    removeAuthValue(TOKEN_KEY);
    removeAuthValue(REFRESH_KEY);
    removeAuthValue(USER_KEY);
  }

  async function tryRefresh() {
    const refreshToken = getRefreshToken();
    if (!refreshToken) return false;
    try {
      const res = await fetch(`${BASE}/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken })
      });
      if (!res.ok) return false;
      const body = await res.json();
      if (body && body.data && body.data.accessToken) {
        setAuth(body.data);
        return true;
      }
      return false;
    } catch (_) {
      return false;
    }
  }

  async function request(path, options = {}, retryOn401 = true) {
    const headers = Object.assign({}, options.headers || {});
    const deviceFingerprint = getDeviceFingerprint();
    if (deviceFingerprint) headers['X-Device-Fingerprint'] = deviceFingerprint;
    const isFormData = options.body instanceof FormData;
    if (!isFormData && options.body && !headers['Content-Type']) {
      headers['Content-Type'] = 'application/json';
    }
    const token = getAccessToken();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const fetchOpts = {
      method: options.method || 'GET',
      headers,
      body: isFormData || !options.body ? options.body : JSON.stringify(options.body),
      credentials: 'include'
    };

    let res;
    try {
      res = await fetch(`${BASE}${path}`, fetchOpts);
      backendReachable = true;
    } catch (networkErr) {
      backendReachable = false;
      const err = new Error(window.IC_I18N.t('msg.apiOffline'));
      err.code = 'NETWORK_ERROR';
      err.status = 0;
      throw err;
    }

    if (res.status === 401 && retryOn401 && path !== '/auth/login' && path !== '/auth/refresh') {
      const refreshed = await tryRefresh();
      if (refreshed) {
        return request(path, options, false);
      }
      clearAuth();
    }

    if (options.responseType === 'blob') {
      if (!res.ok) {
        let msg = `Request failed (${res.status})`;
        try {
          const json = await res.json();
          msg = json.message || msg;
        } catch (_) {}
        const err = new Error(msg);
        err.status = res.status;
        throw err;
      }
      return res.blob();
    }

    let json = null;
    const contentType = res.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      json = await res.json();
    }

    if (!res.ok) {
      const err = new Error((json && json.message) || `Request failed (${res.status})`);
      err.status = res.status;
      err.code = json && json.errorCode;
      err.fieldErrors = json && json.fieldErrors;
      err.data = json && json.data;
      throw err;
    }

    return json ? (json.data !== undefined ? json.data : json) : null;
  }

  function qs(params) {
    const sp = new URLSearchParams();
    Object.entries(params || {}).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') sp.append(k, v);
    });
    const str = sp.toString();
    return str ? `?${str}` : '';
  }

  return {
    BASE,
    get: (p, params) => request(`${p}${qs(params)}`),
    post: (p, body) => request(p, { method: 'POST', body }),
    put: (p, body) => request(p, { method: 'PUT', body }),
    patch: (p, body) => request(p, { method: 'PATCH', body }),
    del: (p) => request(p, { method: 'DELETE' }),
    upload: (p, formData) => request(p, { method: 'POST', body: formData }),
    downloadBlob: (p, body) => request(p, { method: body ? 'POST' : 'GET', body, responseType: 'blob' }),
    setAuth,
    clearAuth,
    getUser,
    updateUser,
    getAccessToken,
    getDeviceFingerprint,
    isAuthenticated: () => !!getAccessToken() && !!getUser(),
    isBackendReachable: () => backendReachable
  };
})();
