import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { login as apiLogin } from "../api/auth";
import { useAuth } from "../auth/AuthContext";
import "../styling/Auth.css";

export default function Login() {
    const auth = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    // Where to go after logging in: the page ProtectedRoute sent us from, or the dashboard.
    const from = location.state?.from?.pathname ?? "/dashboard";

    // Already logged in? Skip the form.
    if (auth.isLoggedIn) {
        return <Navigate to={from} replace />;
    }

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setSubmitting(true);
        try {
            const token = await apiLogin(email, password);
            auth.login(token);
            navigate(from, { replace: true });
        } catch (err) {
            setError(err.message);
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="auth-page">
            <form className="auth-form" onSubmit={handleSubmit}>
                <h2>Log In</h2>

                {error && <p className="form-error">{error}</p>}

                <input
                    type="email"
                    placeholder="Email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="email"
                    required
                />
                <input
                    type="password"
                    placeholder="Password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                    required
                />

                <button type="submit" disabled={submitting}>
                    {submitting ? "Logging in..." : "Log In"}
                </button>

                <p className="auth-switch">
                    No account? <Link to="/register">Register</Link>
                </p>
            </form>
        </div>
    );
}
