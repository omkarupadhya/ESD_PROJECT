import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { useAuth } from './context/AuthContext.jsx';
import LoginPage from './pages/LoginPage.jsx';
import AdmissionPage from './pages/AdmissionPage.jsx';
import StudentListPage from './pages/StudentListPage.jsx';
import MyProfilePage from './pages/MyProfilePage.jsx';
import NotFoundPage from './pages/NotFoundPage.jsx';

/** Sends each role to its start page after login. */
function HomeRedirect() {
  const { user } = useAuth();
  if (user?.roles.includes('ADMIN')) return <Navigate to="/admin/admission" replace />;
  if (user?.roles.includes('USER')) return <Navigate to="/me" replace />;
  return <Navigate to="/login" replace />;
}

export default function App() {
  const { user } = useAuth();
  return (
    <>
      {user && <Navbar />}
      <main className="container">
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/" element={<ProtectedRoute><HomeRedirect /></ProtectedRoute>} />
          <Route path="/admin/admission" element={<ProtectedRoute roles={['ADMIN']}><AdmissionPage /></ProtectedRoute>} />
          <Route path="/admin/students" element={<ProtectedRoute roles={['ADMIN']}><StudentListPage /></ProtectedRoute>} />
          <Route path="/me" element={<ProtectedRoute roles={['USER']}><MyProfilePage /></ProtectedRoute>} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  );
}
