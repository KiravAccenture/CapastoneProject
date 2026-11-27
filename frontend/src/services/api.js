import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle response errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('authToken');
      localStorage.removeItem('customer');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authService = {
  login: (email, password) => {
    return api.post('/auth/login', { email, password });
  },
  logout: () => {
    return api.post('/auth/logout');
  },
};

export const policyService = {
  getCustomerPolicies: (customerId) => {
    return api.get(`/policies/customer/${customerId}`);
  },
};

export const productService = {
  getAvailableProducts: (customerId) => {
    return api.get(`/products/available/${customerId}`);
  },
  getAllProducts: () => {
    return api.get('/products/all');
  },
  getProductById: (productId) => {
    return api.get(`/products/${productId}`);
  },
};

export default api;
