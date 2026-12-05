import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const isAdmin = user.roles.includes('ADMIN');
  const isStudent = user.roles.includes('USER');

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <span className="brand">🎓 Academic ERP</span>
        <nav>
          {isAdmin && <NavLink to="/admin/admission">Student Admission</NavLink>}
          {isAdmin && <NavLink to="/admin/students">Admitted Students</NavLink>}
          {isStudent && <NavLink to="/me">My Profile</NavLink>}
        </nav>
        <div className="user-box">
          {user.pictureUrl && <img src={user.pictureUrl} alt="" className="avatar" referrerPolicy="no-referrer" />}
          <div className="user-text">
            <span className="user-name">{user.name || user.email}</span>
            <span className="user-email">{user.email}</span>
          </div>
          {user.roles.map((r) => (
            <span key={r} className={`badge ${r === 'ADMIN' ? 'badge-admin' : 'badge-user'}`}>
              {r === 'ADMIN' ? 'Admin' : 'Normal User'}
            </span>
          ))}
          <button className="btn btn-light" onClick={handleLogout}>Logout</button>
        </div>
      </div>
    </header>
  );
}
