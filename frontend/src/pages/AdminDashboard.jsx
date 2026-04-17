import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../api';

const AdminDashboard = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState({ text: '', type: '' });
  
  // Form state
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    role: 'MEMBER',
    phoneNumber: ''
  });

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const res = await api.get('/api/users');
      setUsers(res.data);
    } catch (err) {
      setMessage({ text: 'Failed to load users', type: 'danger' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleInputChange = (e) => {
    setFormData({ ...formData, [e.target.id]: e.target.value });
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    setMessage({ text: '', type: '' });
    
    try {
      if (formData.id) {
         await api.put(`/api/users/${formData.id}`, formData);
         setMessage({ text: 'User updated successfully', type: 'success' });
      } else {
         await api.post('/api/users', formData);
         setMessage({ text: 'User created successfully', type: 'success' });
      }
      setFormData({ name: '', email: '', password: '', role: 'MEMBER', phoneNumber: '' });
      fetchUsers(); // Refresh the list
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to act on user';
      setMessage({ text: errorMsg, type: 'danger' });
    }
  };

  const handleEdit = (u) => {
      setFormData({
          id: u.id,
          name: u.name,
          email: u.email,
          password: '',
          role: u.role,
          phoneNumber: u.phoneNumber || ''
      });
  };

  const handleDelete = async (id) => {
      if (!window.confirm("Are you sure you want to delete this user?")) return;
      try {
          await api.delete(`/api/users/${id}`);
          setMessage({ text: 'User deleted successfully', type: 'success' });
          fetchUsers();
      } catch (err) {
          setMessage({ text: err.response?.data?.message || 'Failed to delete user', type: 'danger' });
      }
  };

  const cancelEdit = () => {
      setFormData({ name: '', email: '', password: '', role: 'MEMBER', phoneNumber: '' });
  };

  return (
    <div className="bg-color" style={{ minHeight: '100vh' }}>
      <Navbar />
      
      <div className="app-container">
        <h1>Admin Dashboard</h1>
        
        {message.text && (
          <div className={`alert alert-${message.type}`}>
            {message.text}
          </div>
        )}
        
        <div className="dashboard-grid">
          {/* Create User Form */}
          <div className="card">
            <h3>Create New User</h3>
            <form onSubmit={handleCreateUser}>
              <div className="form-group">
                <label htmlFor="name">Name</label>
                <input id="name" value={formData.name} onChange={handleInputChange} required />
              </div>
              <div className="form-group">
                <label htmlFor="email">Email</label>
                <input id="email" type="email" value={formData.email} onChange={handleInputChange} required />
              </div>
              <div className="form-group">
                <label htmlFor="password">Password {formData.id ? "(Leave blank to keep current)" : ""}</label>
                <input id="password" type="password" value={formData.password} onChange={handleInputChange} required={!formData.id} />
              </div>
              <div className="form-group">
                <label htmlFor="phoneNumber">Phone Number</label>
                <input id="phoneNumber" value={formData.phoneNumber} onChange={handleInputChange} />
              </div>
              <div className="form-group">
                <label htmlFor="role">Role</label>
                <select id="role" value={formData.role} onChange={handleInputChange}>
                  <option value="MEMBER">Member</option>
                  <option value="SPACE_MANAGER">Space Manager</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </div>
              <button type="submit" className="btn" style={{ width: '100%', marginBottom: '8px' }}>
                  {formData.id ? 'Update User' : 'Create User'}
              </button>
              {formData.id && (
                  <button type="button" className="btn btn-danger" onClick={cancelEdit} style={{ width: '100%' }}>
                      Cancel Edit
                  </button>
              )}
            </form>
          </div>
          
          {/* Users Table */}
          <div className="card" style={{ overflowY: 'auto', maxHeight: '600px' }}>
            <h3>All Users</h3>
            {loading ? (
              <p>Loading users...</p>
            ) : (
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Role</th>
                      <th>Created</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {users.map(u => (
                      <tr key={u.id}>
                        <td>{u.id}</td>
                        <td style={{ fontWeight: 500 }}>{u.name}</td>
                        <td>{u.email}</td>
                        <td>
                          <span className={`badge ${u.role === 'ADMIN' ? 'badge-danger' : 
                                                 u.role === 'SPACE_MANAGER' ? 'badge-warning' : 'badge-info'}`}>
                            {u.role}
                          </span>
                        </td>
                        <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                        <td>
                          <button onClick={() => handleEdit(u)} className="btn" style={{ padding: '4px 8px', fontSize: '0.75rem', marginRight: '8px' }}>Edit</button>
                          <button onClick={() => handleDelete(u.id)} className="btn btn-danger" style={{ padding: '4px 8px', fontSize: '0.75rem' }}>Delete</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
