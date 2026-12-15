import { createContext, useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { setUnauthorizedHandler, TOKEN_KEY } from "../api/client";

const AuthContext = createContext(null);

// Reads the "exp" claim (seconds since 1970) from the JWT's middle part.
// This is NOT a security check (the backend does that); it just avoids
// showing "logged in" with a token we already know is dead.
function isExpired(token) {
    try {
        const payload = JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));
        return payload.exp * 1000 <= Date.now();
    } catch {
        return true; // can't read it -> treat it as unusable
    }
}

function readStoredToken() {
    const stored = localStorage.getItem(TOKEN_KEY);
    if (stored && isExpired(stored)) {
        localStorage.removeItem(TOKEN_KEY);
        return null;
    }
    return stored;
}

export function AuthProvider({ children }) {
    const [token, setToken] = useState(readStoredToken);
    const navigate = useNavigate();

    const login = (newToken) => {
        localStorage.setItem(TOKEN_KEY, newToken);
        setToken(newToken);
    };

    const logout = () => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
    };

    // F14: any API call that gets a 401 with a token -> log out and go to /login
    useEffect(() => {
        setUnauthorizedHandler(() => {
            localStorage.removeItem(TOKEN_KEY);
            setToken(null);
            navigate("/login", { replace: true });
        });
        return () => setUnauthorizedHandler(null);
    }, [navigate]);

    return (
        <AuthContext.Provider value={{ token, isLoggedIn: !!token, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
    const ctx = useContext(AuthContext);
    if (ctx === null) {
        throw new Error("useAuth must be used inside <AuthProvider>");
    }
    return ctx;
}
