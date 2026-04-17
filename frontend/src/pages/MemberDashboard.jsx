import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../api';

const MemberDashboard = () => {
  const [workspaces, setWorkspaces] = useState([]);
  const [desks, setDesks] = useState([]);
  const [bookings, setBookings] = useState([]);
  
  const [selectedWs, setSelectedWs] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ text: '', type: '' });
  
  const user = JSON.parse(localStorage.getItem('user'));

  // Booking Form
  const [bookingData, setBookingData] = useState({
    deskId: '',
    bookingDate: new Date().toISOString().split('T')[0],
    startTime: '09:00',
    endTime: '17:00'
  });

  useEffect(() => {
    fetchWorkspaces();
    fetchMyBookings();
  }, []);

  useEffect(() => {
    if (selectedWs) fetchDesks(selectedWs);
  }, [selectedWs]);

  const fetchWorkspaces = async () => {
    try {
      const res = await api.get('/api/workspaces');
      setWorkspaces(res.data);
      if (res.data.length > 0) setSelectedWs(res.data[0].id.toString());
    } catch (err) {
      console.error(err);
    }
  };

  const fetchDesks = async (wsId) => {
    try {
      const res = await api.get(`/api/desks?workspaceId=${wsId}`);
      setDesks(res.data);
      if (res.data.length > 0) setBookingData(prev => ({ ...prev, deskId: res.data[0].id.toString() }));
    } catch (err) {
      console.error(err);
    }
  };

  const fetchMyBookings = async () => {
    try {
      const res = await api.get(`/api/bookings/user/${user.id}`);
      setBookings(res.data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleBooking = async (e) => {
    e.preventDefault();
    setMessage({ text: '', type: '' });

    // UI Level Validation
    if (bookingData.startTime >= bookingData.endTime) {
      setMessage({ text: 'Start time must be strictly before end time.', type: 'danger' });
      return;
    }

    try {
      setLoading(true);
      const payload = {
        userId: user.id,
        deskId: bookingData.deskId,
        bookingDate: bookingData.bookingDate,
        startTime: bookingData.startTime + ':00',
        endTime: bookingData.endTime + ':00'
      };
      
      await api.post('/api/bookings', payload);
      setMessage({ text: 'Booking successfully created!', type: 'success' });
      fetchMyBookings(); // Refresh bookings dynamically
      fetchDesks(selectedWs); // Refresh available desks
    } catch (err) {
      setMessage({ text: err.response?.data?.message || 'Failed to book desk', type: 'danger' });
    } finally {
      setLoading(false);
    }
  };

  const handleCancelBooking = async (id) => {
      try {
          await api.put(`/api/bookings/${id}/cancel`);
          setMessage({ text: 'Booking cancelled.', type: 'success' });
          fetchMyBookings();
          if (selectedWs) fetchDesks(selectedWs);
      } catch (err) {
          setMessage({ text: err.response?.data?.message || 'Failed to cancel booking', type: 'danger' });
      }
  };

  return (
    <div className="bg-color" style={{ minHeight: '100vh' }}>
      <Navbar />
      <div className="app-container">
        <h1>Member Workspace</h1>
        {message.text && (
          <div className={`alert alert-${message.type}`}>{message.text}</div>
        )}
        
        <div className="dashboard-grid">
          {/* Booking Area */}
          <div className="card">
            <h3>Book a Desk</h3>
            <form onSubmit={handleBooking}>
              <div className="form-group">
                <label>Select Workspace</label>
                <select value={selectedWs} onChange={e => setSelectedWs(e.target.value)}>
                  {workspaces.map(w => (
                    <option key={w.id} value={w.id}>{w.workspaceName} ({w.location})</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label>Available Desks</label>
                <select value={bookingData.deskId} onChange={e => setBookingData({...bookingData, deskId: e.target.value})} required>
                  <option value="" disabled>Select a desk</option>
                  {desks.map(d => (
                    <option key={d.id} value={d.id} disabled={d.status !== 'AVAILABLE'}>
                      {d.deskNumber} - {d.deskType.replace('_', ' ')} ({d.status})
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label>Date</label>
                <input type="date" value={bookingData.bookingDate} onChange={e => setBookingData({...bookingData, bookingDate: e.target.value})} required />
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                <div className="form-group">
                  <label>Start Time</label>
                  <input type="time" value={bookingData.startTime} onChange={e => setBookingData({...bookingData, startTime: e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>End Time</label>
                  <input type="time" value={bookingData.endTime} onChange={e => setBookingData({...bookingData, endTime: e.target.value})} required />
                </div>
              </div>

              <button type="submit" className="btn" style={{ width: '100%' }} disabled={loading}>
                {loading ? 'Booking...' : 'Confirm Booking'}
              </button>
            </form>
          </div>

          {/* Bookings History */}
          <div className="card" style={{ overflowY: 'auto', maxHeight: '600px' }}>
            <h3>My Bookings</h3>
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Desk</th>
                    <th>Workspace</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {bookings.map(b => (
                    <tr key={b.id}>
                      <td style={{ fontWeight: 500 }}>{b.bookingDate}</td>
                      <td>{b.startTime.substring(0,5)} - {b.endTime.substring(0,5)}</td>
                      <td>{b.deskNumber}</td>
                      <td>{b.workspaceName}</td>
                      <td>
                        <span className={`badge ${
                          b.bookingStatus === 'CONFIRMED' ? 'badge-success' : 
                          b.bookingStatus === 'CANCELLED' ? 'badge-danger' : 'badge-warning'
                        }`}>
                          {b.bookingStatus}
                        </span>
                      </td>
                      <td>
                         {(b.bookingStatus === 'REQUESTED' || b.bookingStatus === 'CONFIRMED') && (
                             <button onClick={() => handleCancelBooking(b.id)} className="btn btn-danger" style={{ padding: '4px 8px', fontSize: '0.75rem' }}>
                                 Cancel
                             </button>
                         )}
                      </td>
                    </tr>
                  ))}
                  {bookings.length === 0 && (
                    <tr><td colSpan="6" style={{ textAlign: 'center', padding: '24px' }}>No bookings found</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MemberDashboard;
