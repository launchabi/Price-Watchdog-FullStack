import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import "../styling/Navbar.css";

export default function Navbar() {
    const { isLoggedIn, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <header>
            <h1 className="title">Price Watchdog</h1>
            <div className="links">
                <Link to="/">Home</Link>
                <Link to="/about">About</Link>

                {isLoggedIn ? (
                    <>
                        <Link to="/dashboard">Dashboard</Link>
                        <button type="button" className="link-button" onClick={handleLogout}>
                            Log Out
                        </button>
                    </>
                ) : (
                    <>
                        <Link to="/login">Log In</Link>
                        <Link to="/register">Register</Link>
                    </>
                )}
            </div>
        </header>
    );
}
