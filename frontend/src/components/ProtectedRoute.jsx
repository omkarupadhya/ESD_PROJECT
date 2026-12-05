import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

/** Shows the page only if logged in and (optionally) holding one of the given roles. */
export default function ProtectedRoute({ roles, children }) {
  const { user, loading } = useAuth();

  if (loading) return <div className="loading">Loading…</div>;
  if (!user) return <Navigate to="/login" replace />;

  if (roles && !roles.some((r) => user.roles.includes(r))) {
    return (
      <div className="card narrow">
        <h2>Access denied</h2>
        <p className="muted">Your role ({user.roles.join(', ')}) is not allowed to open this page.</p>
      </div>
    );
  }
  return children;
}
