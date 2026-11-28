import React, { useState } from 'react';
import { premiumService } from '../../services/api';
import PremiumPaymentModal from './PremiumPaymentModal';
import './PremiumPaymentPage.css';

const PremiumPaymentPage = () => {
  const [policyIdentifier, setPolicyIdentifier] = useState('');
  const [policy, setPolicy] = useState(null);
  const [installments, setInstallments] = useState([]);
  const [selectedInstallments, setSelectedInstallments] = useState(new Set());
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [paymentHistory, setPaymentHistory] = useState({});
  const [expandedInstallments, setExpandedInstallments] = useState(new Set());
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [currentInstallment, setCurrentInstallment] = useState(null);

  const handleSearch = async () => {
    if (!policyIdentifier.trim()) {
      setError('Please enter a policy identifier');
      return;
    }

    setLoading(true);
    setError('');
    setPolicy(null);
    setInstallments([]);
    setSelectedInstallments(new Set());

    try {
      const response = await premiumService.searchPolicy(policyIdentifier);
      setPolicy(response.data);
      setInstallments(response.data.installments);
      setError('');
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to search policy');
      setPolicy(null);
      setInstallments([]);
    } finally {
      setLoading(false);
    }
  };

  const toggleInstallmentSelection = (installmentId) => {
    const newSelected = new Set(selectedInstallments);
    if (newSelected.has(installmentId)) {
      newSelected.delete(installmentId);
    } else {
      newSelected.add(installmentId);
    }
    setSelectedInstallments(newSelected);
  };

  const handleExpandHistory = async (installmentId) => {
    const newExpanded = new Set(expandedInstallments);
    if (newExpanded.has(installmentId)) {
      newExpanded.delete(installmentId);
    } else {
      newExpanded.add(installmentId);
      if (!paymentHistory[installmentId]) {
        try {
          const response = await premiumService.getPaymentHistory(installmentId);
          setPaymentHistory({
            ...paymentHistory,
            [installmentId]: response.data,
          });
        } catch (err) {
          console.error('Failed to fetch payment history:', err);
        }
      }
    }
    setExpandedInstallments(newExpanded);
  };

  const handleOpenPaymentModal = (installment) => {
    setCurrentInstallment(installment);
    setShowPaymentModal(true);
  };

  const handlePaymentSuccess = async () => {
    setShowPaymentModal(false);
    setSelectedInstallments(new Set());
    await handleSearch();
  };

  const calculateTotalToPay = () => {
    let total = 0;
    selectedInstallments.forEach((id) => {
      const inst = installments.find((i) => i.installmentId === id);
      if (inst) {
        total += parseFloat(inst.outstandingAmount) || 0;
      }
    });
    return total.toFixed(2);
  };

  const getStatusClass = (status) => {
    switch (status) {
      case 'PAID':
        return 'status-paid';
      case 'PENDING':
        return 'status-pending';
      case 'PARTIALLY_PAID':
        return 'status-partial';
      case 'OVERDUE':
        return 'status-overdue';
      default:
        return '';
    }
  };

  return (
    <div className="premium-payment-container">
      <h1>Premium Payment Management</h1>

      {/* Search Section */}
      <div className="search-section">
        <div className="search-form">
          <input
            type="text"
            placeholder="Enter Policy Identifier"
            value={policyIdentifier}
            onChange={(e) => setPolicyIdentifier(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            className="search-input"
          />
          <button onClick={handleSearch} disabled={loading} className="search-btn">
            {loading ? 'Searching...' : 'Search Policy'}
          </button>
        </div>
        {error && <div className="error-message">{error}</div>}
      </div>

      {/* Policy Summary Section */}
      {policy && (
        <div className="policy-summary">
          <div className="summary-card">
            <h2>{policy.policyNumber}</h2>
            <div className="summary-grid">
              <div className="summary-item">
                <label>Customer Name</label>
                <span>{policy.customerName}</span>
              </div>
              <div className="summary-item">
                <label>Policy Name</label>
                <span>{policy.policyName}</span>
              </div>
              <div className="summary-item">
                <label>Policy Term</label>
                <span>{policy.policyTermYears} Years</span>
              </div>
              <div className="summary-item">
                <label>Start Date</label>
                <span>{new Date(policy.policyStartDate).toLocaleDateString()}</span>
              </div>
              <div className="summary-item">
                <label>Maturity Date</label>
                <span>{new Date(policy.policyMaturityDate).toLocaleDateString()}</span>
              </div>
              <div className="summary-item">
                <label>Total Premium Payable</label>
                <span>₹{parseFloat(policy.totalPremiumPayable).toFixed(2)}</span>
              </div>
              <div className="summary-item">
                <label>Total Premium Paid</label>
                <span>₹{parseFloat(policy.totalPremiumPaid).toFixed(2)}</span>
              </div>
              <div className="summary-item">
                <label>Remaining Amount</label>
                <span>₹{parseFloat(policy.totalRemainingPremium).toFixed(2)}</span>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Installment Schedule Section */}
      {policy && installments.length > 0 && (
        <div className="installment-section">
          <h2>Premium Installment Schedule</h2>
          <div className="installment-table-wrapper">
            <table className="installment-table">
              <thead>
                <tr>
                  <th>Select</th>
                  <th>Inst. #</th>
                  <th>Premium Amount</th>
                  <th>Due Date</th>
                  <th>Grace Period End</th>
                  <th>Status</th>
                  <th>Paid Amount</th>
                  <th>Penalty</th>
                  <th>Outstanding</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {installments.map((inst) => (
                  <React.Fragment key={inst.installmentId}>
                    <tr className={getStatusClass(inst.paymentStatus)}>
                      <td>
                        <input
                          type="checkbox"
                          checked={selectedInstallments.has(inst.installmentId)}
                          onChange={() => toggleInstallmentSelection(inst.installmentId)}
                          disabled={inst.paymentStatus === 'PAID'}
                        />
                      </td>
                      <td>{inst.installmentNumber}</td>
                      <td>₹{parseFloat(inst.premiumAmount).toFixed(2)}</td>
                      <td>{new Date(inst.dueDate).toLocaleDateString()}</td>
                      <td>{new Date(inst.gracePeriodEndDate).toLocaleDateString()}</td>
                      <td>
                        <span className={`badge ${getStatusClass(inst.paymentStatus)}`}>
                          {inst.paymentStatus}
                        </span>
                      </td>
                      <td>₹{parseFloat(inst.amountPaid).toFixed(2)}</td>
                      <td>₹{parseFloat(inst.penaltyAmount).toFixed(2)}</td>
                      <td>₹{parseFloat(inst.outstandingAmount).toFixed(2)}</td>
                      <td>
                        {inst.paymentStatus !== 'PAID' && (
                          <button
                            className="pay-btn"
                            onClick={() => handleOpenPaymentModal(inst)}
                          >
                            Pay Now
                          </button>
                        )}
                      </td>
                    </tr>
                    {expandedInstallments.has(inst.installmentId) && paymentHistory[inst.installmentId] && (
                      <tr className="history-row">
                        <td colSpan="10">
                          <div className="payment-history">
                            <h4>Payment History</h4>
                            <table className="history-table">
                              <thead>
                                <tr>
                                  <th>Receipt #</th>
                                  <th>Date</th>
                                  <th>Premium Paid</th>
                                  <th>Penalty Paid</th>
                                  <th>Payment Method</th>
                                  <th>Transaction Ref</th>
                                </tr>
                              </thead>
                              <tbody>
                                {paymentHistory[inst.installmentId].map((payment, idx) => (
                                  <tr key={idx}>
                                    <td>{payment.receiptNumber}</td>
                                    <td>{new Date(payment.paymentDate).toLocaleDateString()}</td>
                                    <td>₹{parseFloat(payment.premiumPaid).toFixed(2)}</td>
                                    <td>₹{parseFloat(payment.penaltyPaid).toFixed(2)}</td>
                                    <td>{payment.paymentMethod}</td>
                                    <td>{payment.transactionReference || '-'}</td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        </td>
                      </tr>
                    )}
                    <tr className="expand-row" onClick={() => handleExpandHistory(inst.installmentId)}>
                      <td colSpan="10" className="expand-cell">
                        <span className="expand-icon">
                          {expandedInstallments.has(inst.installmentId) ? '▼' : '▶'}
                        </span>
                        {paymentHistory[inst.installmentId]
                          ? `${paymentHistory[inst.installmentId].length} payment(s)`
                          : 'View Payment History'}
                      </td>
                    </tr>
                  </React.Fragment>
                ))}
              </tbody>
            </table>
          </div>

          {/* Payment Selection Summary */}
          {selectedInstallments.size > 0 && (
            <div className="payment-summary">
              <h3>Payment Summary</h3>
              <div className="summary-details">
                <p>
                  <strong>Selected Installments:</strong> {selectedInstallments.size}
                </p>
                <p>
                  <strong>Total Amount to Pay:</strong> ₹{calculateTotalToPay()}
                </p>
              </div>
              <button className="process-payment-btn" onClick={() => setShowPaymentModal(true)}>
                Process Payment
              </button>
            </div>
          )}
        </div>
      )}

      {/* Payment Modal */}
      {showPaymentModal && (
        <PremiumPaymentModal
          installment={currentInstallment}
          selectedInstallments={selectedInstallments}
          installmentsData={installments}
          policyId={policy?.policyId}
          onClose={() => setShowPaymentModal(false)}
          onSuccess={handlePaymentSuccess}
        />
      )}
    </div>
  );
};

export default PremiumPaymentPage;
