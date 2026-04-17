import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import AdminDashboard from './pages/AdminDashboard';
import ManagerDashboard from './pages/ManagerDashboard';
import MemberDashboard from './pages/MemberDashboard';

// Route Guard Component
const ProtectedRoute = ({ children, allowedRole }) => {
  const userStr = localStorage.getItem('user');
  if (!userStr) {
    return <Navigate to="/login" replace />;
  }

  try {
    const user = JSON.parse(userStr);
    if (user.role !== allowedRole) {
      // Redirect to their respective dashboard if they try to access another role's route
      if (user.role === 'ADMIN') return <Navigate to="/admin" replace />;
      if (user.role === 'SPACE_MANAGER') return <Navigate to="/manager" replace />;
      if (user.role === 'MEMBER') return <Navigate to="/member" replace />;
      return <Navigate to="/login" replace />; // fallback
    }
    return children;
  } catch (error) {
    localStorage.removeItem('user');
    return <Navigate to="/login" replace />;
  }
};

const App = () => {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<Login />} />
        
        <Route 
          path="/admin" 
          element={
            <ProtectedRoute allowedRole="ADMIN">
              <AdminDashboard />
            </ProtectedRoute>
          } 
        />
        
        <Route 
          path="/manager" 
          element={
            <ProtectedRoute allowedRole="SPACE_MANAGER">
              <ManagerDashboard />
            </ProtectedRoute>
          } 
        />
        
        <Route 
          path="/member" 
          element={
            <ProtectedRoute allowedRole="MEMBER">
              <MemberDashboard />
            </ProtectedRoute>
          } 
        />
        
        {/* Catch-all route */}
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;
