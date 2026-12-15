import { apiFetch } from "./client";

export async function register(email, password){
    await apiFetch("/api/auth/register", {method: "POST", body: {email, password}});
}

export async function login(email, password){
    const data = await apiFetch("/api/auth/login", {method: "POST", body: {email, password}});
    return data.token;
}
