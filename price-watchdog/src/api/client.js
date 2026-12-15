const API_URL = import.meta.env.VITE_API_URL;

if (!API_URL) {
    console.error(
        "VITE_API_URL is not set. Add it to price-watchdog/.env.local and restart the dev server."
    );
}

export const TOKEN_KEY = "token";

export class ApiError extends Error {

    constructor(status, message, fieldErrors = {}) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

// F14: AuthProvider registers a function here that logs out and goes to /login.
// client.js can't use hooks itself, so the React side hands it a callback instead.
let onUnauthorized = null;

export function setUnauthorizedHandler(handler) {
    onUnauthorized = handler;
}

export async function apiFetch(path, { method = "GET", body } = {}) {
    // 1. Headers
    const headers = {};
    if (body !== undefined) {
        headers["Content-Type"] = "application/json";
    }

    // 2. Token (if logged in)
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    // 3. Send
    const res = await fetch(API_URL + path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
    });

    // 4. Sent a token but got 401: it expired or is invalid -> log out everywhere.
    //    (A 401 from a wrong password has no token, so it doesn't trigger this.)
    if (res.status === 401 && token && onUnauthorized) {
        onUnauthorized();
    }

    // 5. 204 No Content: nothing to read
    if (res.status === 204) {
        return null;
    }

    // 6. Read the body safely.
    const text = await res.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null; // non-JSON body: ignore it
        }
    }

    // 7. Checks for request failure
    if (!res.ok) {
        const fallback = res.status === 401
            ? "Your session has expired. Please log in again."
            : `Request failed (${res.status})`;
        throw new ApiError(res.status, data?.detail ?? fallback, data?.errors ?? {});
    }

    // 8. OK: return the data
    return data;
}
