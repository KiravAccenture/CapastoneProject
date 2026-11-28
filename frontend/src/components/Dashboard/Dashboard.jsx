import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { policyService, authService, productService } from '../../services/api';
import PolicyList from './PolicyList';
import ProductCatalog from './ProductCatalog';
import './Dashboard.css';

export default function Dashboard() {
  const [customer, setCustomer] = useState(null);
  const [policies, setPolicies] = useState([]);
  const [availableProducts, setAvailableProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('policies');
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
        const policyResponse = await policyService.getCustomerPolicies(customerInfo.customerId);

        if (Array.isArray(policyResponse.data)) {
          setPolicies(policyResponse.data);
        } else if (policyResponse.data.message) {
          setPolicies([]);
        }

        // Fetch available products
        const productResponse = await productService.getAvailableProducts(customerInfo.customerId);

        if (Array.isArray(productResponse.data)) {
          setAvailableProducts(productResponse.data);
        } else if (productResponse.data.message) {
          setAvailableProducts([]);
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

  const refreshPoliciesAndProducts = async () => {
    try {
      const customerData = localStorage.getItem('customer');
      if (!customerData) return;

      const customerInfo = JSON.parse(customerData);

      // Refresh customer policies
      const policyResponse = await policyService.getCustomerPolicies(customerInfo.customerId);
      if (Array.isArray(policyResponse.data)) {
        setPolicies(policyResponse.data);
      } else if (policyResponse.data.message) {
        setPolicies([]);
      }

      // Refresh available products
      const productResponse = await productService.getAvailableProducts(customerInfo.customerId);
      if (Array.isArray(productResponse.data)) {
        setAvailableProducts(productResponse.data);
      } else if (productResponse.data.message) {
        setAvailableProducts([]);
      }
    } catch (err) {
      console.error('Error refreshing dashboard:', err);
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

        {/* Tabbed Section */}
        <div className="policies-section">
          <div className="tab-navigation">
            <button
              className={`tab-button ${activeTab === 'policies' ? 'active' : ''}`}
              onClick={() => setActiveTab('policies')}
            >
              <span className="tab-icon">📋</span>
              My Policies
              {policies.length > 0 && <span className="tab-badge">{policies.length}</span>}
            </button>
            <button
              className={`tab-button ${activeTab === 'products' ? 'active' : ''}`}
              onClick={() => setActiveTab('products')}
            >
              <span className="tab-icon">🛍️</span>
              Available Products
              {availableProducts.length > 0 && (
                <span className="tab-badge">{availableProducts.length}</span>
              )}
            </button>
          </div>

          <div className="tab-content">
            {activeTab === 'policies' && (
              <>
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
              </>
            )}

            {activeTab === 'products' && (
              <>
                <h2>Available Insurance Products</h2>
                <ProductCatalog
                  products={availableProducts}
                  onProductRegister={() => {
                    // Refresh data and switch to policies tab
                    setActiveTab('policies');
                    refreshPoliciesAndProducts();
                  }}
                />
              </>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}
