

const API_URL = import.meta.env.VITE_API_URL;

if (!API_URL) {
    console.error("VITE_API_URL is not set. Add it to price-watchdog/.env.local and restart the dev server.");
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

    // 4. 204 No Content: nothing to read
    if (res.status === 204) {
        return null;
    }

    // 5. Read the body safely.
    const text = await res.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null; // non-JSON body: ignore it
        }
    }

    // 6. Checks for request failure
    if (!res.ok) {
        throw new ApiError(
            res.status,
            data?.detail ?? `Request failed (${res.status})`,
            data?.errors ?? {}
        );
    }

    // 7. OK: return the data
    return data;
}
