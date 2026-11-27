import React, { useState } from 'react';
import RegistrationModal from './RegistrationModal';
import './ProductCatalog.css';

export default function ProductCatalog({ products, onProductRegister }) {
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [showModal, setShowModal] = useState(false);

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-IN', {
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

  const handleRegisterClick = (product) => {
    setSelectedProduct(product);
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setSelectedProduct(null);
  };

  const handleRegistrationSuccess = () => {
    handleCloseModal();
    if (onProductRegister) {
      onProductRegister();
    }
  };

  return (
    <>
      <div className="product-catalog-container">
        {products.length === 0 ? (
          <div className="no-products-message">
            <div className="empty-state">
              <svg width="80" height="80" viewBox="0 0 80 80" fill="none">
                <path
                  d="M40 10C22.33 10 8 24.33 8 42c0 17.67 14.33 32 32 32s32-14.33 32-32-14.33-32-32-32zm0 58c-14.36 0-26-11.64-26-26s11.64-26 26-26 26 11.64 26 26-11.64 26-26 26z"
                  fill="#999"
                />
              </svg>
              <h3>All Products Purchased</h3>
              <p>You have already registered for all available insurance policies.</p>
              <p>Congratulations on comprehensive coverage!</p>
            </div>
          </div>
        ) : (
          <>
            <div className="product-table-wrapper">
              <table className="product-table">
                <thead>
                  <tr>
                    <th>Product Code</th>
                    <th>Policy Name</th>
                    <th>Policy Type</th>
                    <th>Term (Years)</th>
                    <th>Sum Insured</th>
                    <th>Premium Frequency</th>
                    <th>Premium Amount</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {products.map((product) => (
                    <tr key={product.productId} className="product-row">
                      <td className="product-code">
                        <strong>PROD-{product.productId.toString().padStart(3, '0')}</strong>
                      </td>
                      <td>{product.productName}</td>
                      <td>{product.productType}</td>
                      <td className="text-center">{product.policyTerm}</td>
                      <td className="amount">{formatCurrency(product.sumInsured)}</td>
                      <td>{product.premiumFrequency}</td>
                      <td className="amount">{formatCurrency(product.premiumAmount)}</td>
                      <td>
                        <button
                          className="register-button"
                          onClick={() => handleRegisterClick(product)}
                        >
                          Register
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="product-summary">
              <div className="summary-card">
                <h3>Available Products</h3>
                <p className="summary-value">{products.length}</p>
              </div>

              <div className="summary-card">
                <h3>Avg. Sum Insured</h3>
                <p className="summary-value">
                  {formatCurrency(
                    products.reduce((sum, p) => sum + parseFloat(p.sumInsured), 0) /
                      products.length
                  )}
                </p>
              </div>

              <div className="summary-card">
                <h3>Avg. Premium Amount</h3>
                <p className="summary-value">
                  {formatCurrency(
                    products.reduce((sum, p) => sum + parseFloat(p.premiumAmount), 0) /
                      products.length
                  )}
                </p>
              </div>
            </div>
          </>
        )}
      </div>

      {showModal && selectedProduct && (
        <RegistrationModal
          product={selectedProduct}
          onClose={handleCloseModal}
          onSuccess={handleRegistrationSuccess}
        />
      )}
    </>
  );
}
