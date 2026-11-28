import React, { useState, useEffect } from 'react';
import { premiumService } from '../../services/api';
import './PremiumPaymentModal.css';

const PremiumPaymentModal = ({
  installment,
  selectedInstallments,
  installmentsData,
  policyId,
  onClose,
  onSuccess,
}) => {
  const [payments, setPayments] = useState({});
  const [paymentMethod, setPaymentMethod] = useState('CARD');
  const [transactionReference, setTransactionReference] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  useEffect(() => {
    // Initialize payment amounts for selected installments
    const initialPayments = {};
    if (installment) {
      initialPayments[installment.installmentId] = installment.outstandingAmount;
    } else {
      selectedInstallments.forEach((id) => {
        const inst = installmentsData.find((i) => i.installmentId === id);
        if (inst) {
          initialPayments[id] = inst.outstandingAmount;
        }
      });
    }
    setPayments(initialPayments);
  }, [installment, selectedInstallments, installmentsData]);

  const handlePaymentAmountChange = (installmentId, amount) => {
    const numAmount = parseFloat(amount) || 0;
    setPayments({
      ...payments,
      [installmentId]: numAmount,
    });
  };

  const validatePayments = () => {
    if (Object.keys(payments).length === 0) {
      setError('No installments selected');
      return false;
    }

    for (const [instId, amount] of Object.entries(payments)) {
      if (amount <= 0) {
        setError('Payment amount must be greater than 0');
        return false;
      }

      const inst = installmentsData.find((i) => i.installmentId === parseInt(instId));
      if (inst && amount > parseFloat(inst.outstandingAmount)) {
        setError(
          `Payment for installment ${inst.installmentNumber} exceeds outstanding amount`
        );
        return false;
      }
    }

    if (!paymentMethod.trim()) {
      setError('Please select a payment method');
      return false;
    }

    return true;
  };

  const handleSubmitPayment = async () => {
    setError('');
    setSuccessMessage('');

    if (!validatePayments()) {
      return;
    }

    setLoading(true);

    try {
      const installmentPayments = Object.entries(payments).map(([instId, amount]) => ({
        installmentId: parseInt(instId),
        paidAmount: parseFloat(amount),
      }));

      const response = await premiumService.recordPayment(
        policyId,
        installmentPayments,
        paymentMethod,
        transactionReference || null
      );

      setSuccessMessage('Payment recorded successfully!');
      setTimeout(() => {
        onSuccess();
      }, 1500);
    } catch (err) {
      const errorMsg = err.response?.data?.error || 'Failed to record payment';
      setError(errorMsg);

      if (err.response?.data?.code === 'OVERPAYMENT_DETECTED') {
        setError(
          `Overpayment detected on installment. Outstanding: ₹${err.response.data.outstanding_amount}`
        );
      } else if (err.response?.data?.code === 'DUPLICATE_PAYMENT') {
        setError('Duplicate payment detected. Receipt number already exists.');
      }
    } finally {
      setLoading(false);
    }
  };

  const calculateTotalPayment = () => {
    return Object.values(payments).reduce((sum, amount) => sum + parseFloat(amount || 0), 0);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Record Premium Payment</h2>
          <button className="close-btn" onClick={onClose}>
            ×
          </button>
        </div>

        {successMessage && <div className="success-message">{successMessage}</div>}
        {error && <div className="error-message">{error}</div>}

        <div className="modal-body">
          {/* Installment Payment Details */}
          <div className="payment-details">
            <h3>Payment Details</h3>
            <div className="installments-list">
              {Object.entries(payments).map(([instId, amount]) => {
                const inst = installmentsData.find(
                  (i) => i.installmentId === parseInt(instId)
                );
                return (
                  inst && (
                    <div key={instId} className="installment-payment-row">
                      <div className="installment-info">
                        <span className="inst-number">Installment #{inst.installmentNumber}</span>
                        <span className="inst-details">
                          Due: {new Date(inst.dueDate).toLocaleDateString()} | Outstanding:
                          ₹{parseFloat(inst.outstandingAmount).toFixed(2)}
                        </span>
                      </div>
                      <div className="payment-input-group">
                        <span className="currency">₹</span>
                        <input
                          type="number"
                          value={amount}
                          onChange={(e) => handlePaymentAmountChange(instId, e.target.value)}
                          disabled={loading}
                          min="0"
                          step="0.01"
                          className="payment-input"
                          placeholder="Enter amount"
                        />
                      </div>
                    </div>
                  )
                );
              })}
            </div>
          </div>

          {/* Payment Method */}
          <div className="form-group">
            <label>Payment Method *</label>
            <select
              value={paymentMethod}
              onChange={(e) => setPaymentMethod(e.target.value)}
              disabled={loading}
              className="form-control"
            >
              <option value="CARD">Credit/Debit Card</option>
              <option value="BANK_TRANSFER">Bank Transfer</option>
              <option value="CHEQUE">Cheque</option>
              <option value="CASH">Cash</option>
            </select>
          </div>

          {/* Transaction Reference */}
          <div className="form-group">
            <label>Transaction Reference (Optional)</label>
            <input
              type="text"
              value={transactionReference}
              onChange={(e) => setTransactionReference(e.target.value)}
              disabled={loading}
              className="form-control"
              placeholder="Enter transaction reference (optional)"
            />
          </div>

          {/* Total Payment Summary */}
          <div className="payment-total">
            <div className="total-row">
              <span>Total Amount to Pay:</span>
              <span className="total-amount">₹{calculateTotalPayment().toFixed(2)}</span>
            </div>
          </div>
        </div>

        {/* Modal Footer */}
        <div className="modal-footer">
          <button
            className="cancel-btn"
            onClick={onClose}
            disabled={loading}
          >
            Cancel
          </button>
          <button
            className="submit-btn"
            onClick={handleSubmitPayment}
            disabled={loading}
          >
            {loading ? 'Processing...' : 'Record Payment'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default PremiumPaymentModal;
