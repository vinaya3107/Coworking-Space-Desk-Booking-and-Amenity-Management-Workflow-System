import React from 'react';
import { useNavigate } from 'react-router-dom';

const Navbar = () => {
  const navigate = useNavigate();
  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/login');
  };

  if (!user) return null;

  return (
    <nav style={{ backgroundColor: '#ffffff', padding: '16px 24px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid var(--border)', marginBottom: '24px' }}>
      <div>
        <h2 style={{ margin: 0, color: 'var(--primary)', fontWeight: 700 }}>DeskBook</h2>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
        <div style={{ textAlign: 'right' }}>
          <p style={{ margin: 0, fontWeight: 600, fontSize: '0.9rem' }}>{user.name}</p>
          <span className="badge badge-info">{user.role}</span>
        </div>
        <button onClick={handleLogout} className="btn btn-danger" style={{ padding: '6px 12px', fontSize: '0.875rem' }}>
          Logout
        </button>
      </div>
    </nav>
  );
};

export default Navbar;
