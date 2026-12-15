import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "./AuthContext";

export default function ProtectedRoute({ children }) {
    const { isLoggedIn } = useAuth();
    const location = useLocation();

    if (!isLoggedIn) {
        // Remember where the user was going, so Login can send them back there.
        return <Navigate to="/login" replace state={{ from: location }} />;
    }

    return children;
}
