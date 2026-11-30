import React, { useState } from 'react';
import { policyService } from '../../services/api';
import './RegistrationModal.css';

export default function RegistrationModal({ product, onClose, onSuccess }) {
  const [formData, setFormData] = useState({
    policyName: product.productName,
    policyType: product.productType,
    premiumFrequency: product.premiumFrequency,
    premiumAmount: product.premiumAmount,
    sumInsured: product.sumInsured,
    policyTerm: product.policyTerm,
    startDate: new Date().toISOString().split('T')[0],
  });

  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value,
    });
  };

  const generatePolicyNumber = () => {
    if (!product?.productType) {
      return 'AUTO-GENERATED';
    }
    const typePrefix = product.productType.split(' ')[0].substring(0, 2).toUpperCase();
    const year = new Date().getFullYear();
    const random = Math.floor(Math.random() * 1000)
      .toString()
      .padStart(3, '0');
    return `${typePrefix}-${year}-${random}`;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);

    try {
      // Get customer ID from localStorage
      const customerData = localStorage.getItem('customer');
      if (!customerData) {
        setError('Customer information not found. Please login again.');
        setLoading(false);
        return;
      }

      const customer = JSON.parse(customerData);

      // Log the request payload for debugging
      const payload = {
        customer_id: customer.customerId,
        product_id: product.productId,
        policy_start_date: formData.startDate,
      };
      console.log('Policy Registration Request:', payload);
      console.log('Customer Data:', customer);
      console.log('Product Data:', product);

      // Call the registerPolicy API endpoint
      const response = await policyService.registerPolicy(
        customer.customerId,
        product.productId,
        formData.startDate
      );

      // Check if response contains policy details
      if (response.data && response.data.policyNumber) {
        setMessage(
          `Policy registered successfully! Policy Number: ${response.data.policyNumber}`
        );

        setTimeout(() => {
          onSuccess();
        }, 2000);
      } else {
        setMessage('Registration successful! This policy will appear in "My Policies" section.');
        setTimeout(() => {
          onSuccess();
        }, 2000);
      }
    } catch (err) {
      // Log complete error for debugging
      console.error('Registration Error - Full Error Object:', err);
      console.error('Error Response Status:', err.response?.status);
      console.error('Error Response Headers:', err.response?.headers);
      console.error('Error Response Data:', err.response?.data);

      // Handle specific error responses from backend
      if (err.response?.data) {
        const errorData = err.response.data;
        let errorMessage = '';

        // Extract error details in order of preference
        if (errorData.error) {
          errorMessage = errorData.error;
        } else if (errorData.message) {
          errorMessage = errorData.message;
        } else {
          errorMessage = 'Failed to register policy. Please try again.';
        }

        // Add additional context if available
        if (errorData.code) {
          errorMessage += ` [Code: ${errorData.code}]`;
          console.error('Error Code:', errorData.code);
        }
        if (errorData.reason) {
          console.error('Error Reason:', errorData.reason);
        }
        if (errorData.field) {
          errorMessage += ` [Field: ${errorData.field}]`;
          console.error('Error Field:', errorData.field);
        }

        setError(errorMessage);
      } else if (err.request) {
        // Request made but no response received
        console.error('No response received from server');
        setError('No response from server. Please check your network connection.');
      } else {
        // Other errors
        setError(err.message || 'An unexpected error occurred. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const calculateMaturityDate = () => {
    const startDate = new Date(formData.startDate);
    const maturityDate = new Date(
      startDate.getFullYear() + parseInt(formData.policyTerm),
      startDate.getMonth(),
      startDate.getDate()
    );
    return maturityDate.toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
    }).format(amount);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Policy Registration</h2>
          <button className="close-button" onClick={onClose}>
            ×
          </button>
        </div>

        <div className="modal-body">
          {error && <div className="error-message">{error}</div>}
          {message && <div className="success-message">{message}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group half">
                <label>Policy Number</label>
                <input
                  type="text"
                  value={generatePolicyNumber()}
                  disabled
                  className="read-only"
                />
                <small>Auto-generated</small>
              </div>

              <div className="form-group half">
                <label>Policy Type</label>
                <input
                  type="text"
                  name="policyType"
                  value={formData.policyType}
                  disabled
                  className="read-only"
                />
              </div>
            </div>

            <div className="form-group">
              <label>Policy Name</label>
              <input
                type="text"
                name="policyName"
                value={formData.policyName}
                onChange={handleChange}
              />
            </div>

            <div className="form-row">
              <div className="form-group half">
                <label>Start Date</label>
                <input
                  type="date"
                  name="startDate"
                  value={formData.startDate}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group half">
                <label>Maturity Date</label>
                <input
                  type="text"
                  value={calculateMaturityDate()}
                  disabled
                  className="read-only"
                />
                <small>Auto-calculated based on term</small>
              </div>
            </div>

            <div className="form-row">
              <div className="form-group half">
                <label>Policy Term (Years)</label>
                <input
                  type="number"
                  name="policyTerm"
                  value={formData.policyTerm}
                  onChange={handleChange}
                  disabled
                  className="read-only"
                />
              </div>

              <div className="form-group half">
                <label>Premium Frequency</label>
                <input
                  type="text"
                  name="premiumFrequency"
                  value={formData.premiumFrequency}
                  disabled
                  className="read-only"
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group half">
                <label>Premium Amount (per installment)</label>
                <input
                  type="text"
                  value={formatCurrency(formData.premiumAmount)}
                  disabled
                  className="read-only"
                />
              </div>

              <div className="form-group half">
                <label>Sum Insured</label>
                <input
                  type="text"
                  value={formatCurrency(formData.sumInsured)}
                  disabled
                  className="read-only"
                />
              </div>
            </div>

            <div className="form-actions">
              <button
                type="button"
                className="cancel-button"
                onClick={onClose}
                disabled={loading}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="confirm-button"
                disabled={loading}
              >
                {loading ? 'Registering...' : 'Confirm & Register'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}
