import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await api.post('/api/auth/login', { email, password });
      const user = response.data;
      
      // Store user object
      localStorage.setItem('user', JSON.stringify({
        id: user.id,
        name: user.name,
        role: user.role
      }));

      // Role-based routing
      if (user.role === 'ADMIN') {
        navigate('/admin');
      } else if (user.role === 'SPACE_MANAGER') {
        navigate('/manager');
      } else if (user.role === 'MEMBER') {
        navigate('/member');
      }
    } catch (err) {
      if (err.response && err.response.data && err.response.data.message) {
        setError(err.response.data.message);
      } else {
        setError('Invalid credentials or server unreachable.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '24px' }}>
      <div className="card" style={{ maxWidth: '400px', width: '100%' }}>
        <h2 style={{ textAlign: 'center', marginBottom: '24px' }}>Sign in to Workspace</h2>
        
        {error && <div className="alert alert-danger">{error}</div>}
        
        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label htmlFor="email">Email</label>
            <input 
              id="email" 
              type="email" 
              value={email} 
              onChange={(e) => setEmail(e.target.value)} 
              placeholder="alice@cowork.com" 
              required 
            />
          </div>
          
          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input 
              id="password" 
              type="password" 
              value={password} 
              onChange={(e) => setPassword(e.target.value)} 
              placeholder="1234" 
              required 
            />
          </div>
          
          <button type="submit" className="btn" style={{ width: '100%', marginTop: '12px' }} disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
        
        <div style={{ marginTop: '24px', fontSize: '0.875rem', color: 'var(--text-muted)' }}>
          <p><strong>Test Accounts:</strong></p>
          <ul style={{ paddingLeft: '20px' }}>
            <li>alice@cowork.com (Admin)</li>
            <li>bob@cowork.com (Manager)</li>
            <li>charlie@cowork.com (Member)</li>
          </ul>
          <p style={{ marginTop: '8px' }}>Password for all: <strong>1234</strong></p>
        </div>
      </div>
    </div>
  );
};

export default Login;
