import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext';

export default function ProtectedRoute({ children }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  if (loading) return <div className="min-h-[50vh] grid place-items-center">Loading session...</div>;
  if (!user) return <Navigate to="/auth" replace state={{ from: location.pathname }} />;
  return children;
}
