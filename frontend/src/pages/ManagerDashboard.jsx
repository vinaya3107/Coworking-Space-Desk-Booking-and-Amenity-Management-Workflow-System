import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../api';

const ManagerDashboard = () => {
  const [workspaces, setWorkspaces] = useState([]);
  const [pendingBookings, setPendingBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState({ text: '', type: '' });
  
  // Workspace Form
  const [wsData, setWsData] = useState({
    workspaceName: '',
    location: '',
    totalDesks: 1
  });

  // Desk Form
  const [deskData, setDeskData] = useState({
    workspaceId: '',
    deskNumber: '',
    deskType: 'HOT_DESK'
  });

  const fetchWorkspaces = async () => {
    try {
      setLoading(true);
      const res = await api.get('/api/workspaces');
      setWorkspaces(res.data);
      if (res.data.length > 0 && !deskData.workspaceId) {
        setDeskData(prev => ({ ...prev, workspaceId: res.data[0].id.toString() }));
      }
    } catch (err) {
      setMessage({ text: 'Failed to load workspaces', type: 'danger' });
    } finally {
      setLoading(false);
    }
  };

  const fetchPendingBookings = async () => {
    try {
        const res = await api.get('/api/bookings');
        const pending = res.data.filter(b => b.bookingStatus === 'REQUESTED');
        setPendingBookings(pending);
    } catch (err) {
        console.error("Failed to load bookings", err);
    }
  };

  useEffect(() => {
    fetchWorkspaces();
    fetchPendingBookings();
  }, []);

  const handleApproveBooking = async (id) => {
      try {
          await api.put(`/api/bookings/${id}/confirm`);
          setMessage({ text: 'Booking Approved', type: 'success' });
          fetchPendingBookings();
          fetchWorkspaces(); // Desks occupancy changed
      } catch (err) {
          setMessage({ text: err.response?.data?.message || 'Failed to approve booking', type: 'danger' });
      }
  };

  const handleCreateWorkspace = async (e) => {
    e.preventDefault();
    setMessage({ text: '', type: '' });
    try {
      await api.post('/api/workspaces', wsData);
      setMessage({ text: 'Workspace created successfully', type: 'success' });
      setWsData({ workspaceName: '', location: '', totalDesks: 1 });
      fetchWorkspaces();
    } catch (err) {
      setMessage({ text: err.response?.data?.message || 'Failed to create workspace', type: 'danger' });
    }
  };

  const handleAddDesk = async (e) => {
    e.preventDefault();
    setMessage({ text: '', type: '' });
    try {
      await api.post('/api/desks', deskData);
      setMessage({ text: 'Desk added successfully', type: 'success' });
      setDeskData(prev => ({ ...prev, deskNumber: '' }));
      fetchWorkspaces(); // Refresh dynamically
    } catch (err) {
      setMessage({ text: err.response?.data?.message || 'Failed to add desk', type: 'danger' });
    }
  };

  return (
    <div className="bg-color" style={{ minHeight: '100vh' }}>
      <Navbar />
      <div className="app-container">
        <h1>Space Manager Dashboard</h1>
        {message.text && (
          <div className={`alert alert-${message.type}`}>{message.text}</div>
        )}
        
        <div className="dashboard-grid">
          <div>
            <div className="card">
              <h3>Create Workspace</h3>
              <form onSubmit={handleCreateWorkspace}>
                <div className="form-group">
                  <label>Workspace Name</label>
                  <input value={wsData.workspaceName} onChange={e => setWsData({...wsData, workspaceName: e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Location</label>
                  <input value={wsData.location} onChange={e => setWsData({...wsData, location: e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Total Desks Capacity</label>
                  <input type="number" min="1" value={wsData.totalDesks} onChange={e => setWsData({...wsData, totalDesks: e.target.value})} required />
                </div>
                <button type="submit" className="btn" style={{ width: '100%' }}>Create Workspace</button>
              </form>
            </div>

            <div className="card" style={{ marginTop: '24px' }}>
              <h3>Add Physical Desk to Workspace</h3>
              <form onSubmit={handleAddDesk}>
                <div className="form-group">
                  <label>Target Workspace</label>
                  <select value={deskData.workspaceId} onChange={e => setDeskData({...deskData, workspaceId: e.target.value})} required>
                    <option value="" disabled>Select workspace</option>
                    {workspaces.map(w => (
                      <option key={w.id} value={w.id}>{w.workspaceName} ({w.availableDesks} free)</option>
                    ))}
                  </select>
                </div>
                <div className="form-group">
                  <label>Desk Number / Label</label>
                  <input value={deskData.deskNumber} onChange={e => setDeskData({...deskData, deskNumber: e.target.value})} placeholder="E.g., C-12" required />
                </div>
                <div className="form-group">
                  <label>Desk Type</label>
                  <select value={deskData.deskType} onChange={e => setDeskData({...deskData, deskType: e.target.value})}>
                    <option value="HOT_DESK">Hot Desk</option>
                    <option value="DEDICATED_DESK">Dedicated Desk</option>
                  </select>
                </div>
                <button type="submit" className="btn" style={{ width: '100%' }}>Install Desk</button>
              </form>
            </div>
          </div>

          <div className="card" style={{ overflowY: 'auto', maxHeight: '800px' }}>
            <h3>Managed Workspaces</h3>
            {loading ? <p>Loading spaces...</p> : (
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Location</th>
                      <th>Capacity</th>
                      <th>Available</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {workspaces.map(w => (
                      <tr key={w.id}>
                        <td style={{ fontWeight: 500 }}>{w.workspaceName}</td>
                        <td>{w.location}</td>
                        <td>{w.totalDesks}</td>
                        <td style={{ color: w.availableDesks > 0 ? 'var(--success)' : 'var(--danger)', fontWeight: 'bold' }}>
                          {w.availableDesks}
                        </td>
                        <td>
                          <span className={`badge ${w.status === 'ACTIVE' ? 'badge-success' : 'badge-danger'}`}>
                            {w.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div className="card" style={{ overflowY: 'auto', maxHeight: '500px', marginTop: '24px' }}>
            <h3>Pending Booking Requests</h3>
            {pendingBookings.length === 0 ? (
                <p>No bookings waiting for approval.</p>
            ) : (
                <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>User</th>
                      <th>Date</th>
                      <th>Time</th>
                      <th>Desk</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pendingBookings.map(b => (
                      <tr key={b.id}>
                        <td>{b.userName}</td>
                        <td>{b.bookingDate}</td>
                        <td>{b.startTime.substring(0,5)} - {b.endTime.substring(0,5)}</td>
                        <td>{b.deskNumber} ({b.workspaceName})</td>
                        <td>
                          <button onClick={() => handleApproveBooking(b.id)} className="btn badge-success" style={{ padding: '4px 8px', fontSize: '0.75rem' }}>
                              Approve
                          </button>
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

export default ManagerDashboard;
