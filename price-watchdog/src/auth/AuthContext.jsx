import { createContext, useContext, useState } from "react";
import { TOKEN_KEY } from "../api/client";


const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY));

    const login = (newToken) => {
        localStorage.setItem(TOKEN_KEY, newToken);
        setToken(newToken);
    };

    const logout = () => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
    };

    return (
        <AuthContext.Provider value={{ token, isLoggedIn: !!token, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}


export function useAuth() {
    const con = useContext(AuthContext);
    if (con === null) {
        throw new Error("useAuth must be used inside <AuthProvider>");
    }
    return con;
}
