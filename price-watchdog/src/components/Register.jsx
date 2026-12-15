import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { login as apiLogin, register as apiRegister } from "../api/auth";
import { useAuth } from "../auth/AuthContext";
import "../styling/Auth.css";

export default function Register() {
    const auth = useAuth();
    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirm, setConfirm] = useState("");
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});
    const [submitting, setSubmitting] = useState(false);

    if (auth.isLoggedIn) {
        return <Navigate to="/dashboard" replace />;
    }

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setFieldErrors({});

        if (password !== confirm) {
            setFieldErrors({ confirm: "Passwords dont match" });
            return;
        }

        setSubmitting(true);
        try {
            await apiRegister(email, password);
            const token = await apiLogin(email, password);
            auth.login(token);
            navigate("/dashboard", { replace: true });
        } catch (err) {
            setError(err.message);
            setFieldErrors(err.fieldErrors ?? {});
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="auth-page">
            <form className="auth-form" onSubmit={handleSubmit}>
                <h2>Create an Account</h2>

                {error && <p className="form-error">{error}</p>}

                <input
                    type="email"
                    placeholder="Email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="email"
                    required
                />
                {fieldErrors.email && <p className="field-error">{fieldErrors.email}</p>}

                <input
                    type="password"
                    placeholder="Password (8-72 characters)"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="new-password"
                    minLength={8}
                    maxLength={72}
                    required
                />
                {fieldErrors.password && <p className="field-error">{fieldErrors.password}</p>}

                <input
                    type="password"
                    placeholder="Confirm password"
                    value={confirm}
                    onChange={(e) => setConfirm(e.target.value)}
                    autoComplete="new-password"
                    required
                />
                {fieldErrors.confirm && <p className="field-error">{fieldErrors.confirm}</p>}

                <button type="submit" disabled={submitting}>
                    {submitting ? "Creating account..." : "Register"}
                </button>

                <p className="auth-switch">
                    Already have an account? <Link to="/login">Log in</Link>
                </p>
            </form>
        </div>
    );
}
