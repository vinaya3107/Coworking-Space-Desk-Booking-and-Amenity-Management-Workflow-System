import axios from 'axios';

// Create an Axios instance with base configuration
const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor to automatically attach X-User-Id header if user is logged in
api.interceptors.request.use(
  (config) => {
    // We only attach this header if it's an API route (which all are)
    // and if there's a logged-in user in localStorage.
    const userStr = localStorage.getItem('user');
    if (userStr) {
      try {
        const user = JSON.parse(userStr);
        if (user && user.id) {
          config.headers['X-User-Id'] = user.id.toString();
        }
      } catch (err) {
        console.error("Could not parse user from localStorage", err);
      }
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default api;
