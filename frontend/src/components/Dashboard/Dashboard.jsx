import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { policyService, authService } from '../../services/api';
import PolicyList from './PolicyList';
import './Dashboard.css';

export default function Dashboard() {
  const [customer, setCustomer] = useState(null);
  const [policies, setPolicies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        // Get customer info from localStorage
        const customerData = localStorage.getItem('customer');
        if (!customerData) {
          navigate('/login');
          return;
        }

        const customerInfo = JSON.parse(customerData);
        setCustomer(customerInfo);

        // Fetch customer policies
        const response = await policyService.getCustomerPolicies(customerInfo.customerId);

        if (Array.isArray(response.data)) {
          setPolicies(response.data);
        } else if (response.data.message) {
          setPolicies([]);
        }
      } catch (err) {
        setError('Failed to load dashboard. Please try again.');
        console.error('Dashboard error:', err);
      } finally {
        setLoading(false);
      }
    };

    loadDashboard();
  }, [navigate]);

  const handleLogout = async () => {
    try {
      await authService.logout();
      localStorage.removeItem('authToken');
      localStorage.removeItem('customer');
      navigate('/login');
    } catch (err) {
      console.error('Logout error:', err);
      localStorage.removeItem('authToken');
      localStorage.removeItem('customer');
      navigate('/login');
    }
  };

  if (loading) {
    return (
      <div className="dashboard-container">
        <div className="loading-spinner">
          <div className="spinner"></div>
          <p>Loading dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboard-container">
      {/* Header */}
      <header className="dashboard-header">
        <div className="header-content">
          <div className="header-branding">
            <h1>HealthDekho</h1>
            <p>Insurance Management System</p>
          </div>
          <div className="header-user">
            {customer && (
              <>
                <span className="user-name">{customer.firstName} {customer.lastName}</span>
                <button className="logout-button" onClick={handleLogout}>
                  Logout
                </button>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="dashboard-content">
        {/* Customer Info Card */}
        {customer && (
          <div className="customer-info-card">
            <h2>Welcome, {customer.firstName}!</h2>
            <div className="customer-details">
              <div className="detail-item">
                <span className="label">Email:</span>
                <span className="value">{customer.email}</span>
              </div>
              <div className="detail-item">
                <span className="label">Customer ID:</span>
                <span className="value">{customer.customerId}</span>
              </div>
            </div>
          </div>
        )}

        {/* Error Message */}
        {error && (
          <div className="error-banner">
            <p>{error}</p>
          </div>
        )}

        {/* Policies Section */}
        <div className="policies-section">
          <h2>Your Insurance Policies</h2>

          {policies.length === 0 ? (
            <div className="no-policies-message">
              <div className="empty-state">
                <svg width="80" height="80" viewBox="0 0 80 80" fill="none">
                  <path
                    d="M40 10C22.33 10 8 24.33 8 42c0 17.67 14.33 32 32 32s32-14.33 32-32-14.33-32-32-32zm0 58c-14.36 0-26-11.64-26-26s11.64-26 26-26 26 11.64 26 26-11.64 26-26 26z"
                    fill="#999"
                  />
                </svg>
                <h3>No Policies Found</h3>
                <p>You haven't registered any insurance policies yet.</p>
                <p>Explore available policies and register for suitable coverage.</p>
              </div>
            </div>
          ) : (
            <PolicyList policies={policies} />
          )}
        </div>
      </main>
    </div>
  );
}
