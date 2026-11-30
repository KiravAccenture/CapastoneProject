import React from 'react';
import './PolicyList.css';

export default function PolicyList({ policies }) {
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

  const getStatusClass = (status) => {
    return `status-${status?.toLowerCase() || 'unknown'}`;
  };

  return (
    <div className="policy-list-container">
      <div className="policy-table-wrapper">
        <table className="policy-table">
          <thead>
            <tr>
              <th>Policy Number</th>
              <th>Policy Name</th>
              <th>Type</th>
              <th>Term (Years)</th>
              <th>Start Date</th>
              <th>Maturity Date</th>
              <th>Premium Frequency</th>
              <th>Premium Amount</th>
              <th>Sum Insured</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {policies.map((policy) => (
              <tr key={policy.policyId} className="policy-row">
                <td className="policy-number">
                  <strong>{policy.policyNumber}</strong>
                </td>
                <td>{policy.policyName}</td>
                <td>{policy.policyType}</td>
                <td className="text-center">{policy.policyTerm}</td>
                <td>{formatDate(policy.startDate)}</td>
                <td>{formatDate(policy.maturityDate)}</td>
                <td>{policy.premiumFrequency}</td>
                <td className="amount">{formatCurrency(policy.premiumAmount)}</td>
                <td className="amount">{formatCurrency(policy.sumInsured)}</td>
                <td>
                  <span className={`status-badge ${getStatusClass(policy.policyStatus)}`}>
                    {policy.policyStatus}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="policy-summary">
        <div className="summary-card">
          <h3>Total Policies</h3>
          <p className="summary-value">{policies.length}</p>
        </div>

        <div className="summary-card">
          <h3>Active Policies</h3>
          <p className="summary-value">
            {policies.filter((p) => p.policyStatus === 'ACTIVE').length}
          </p>
        </div>

        <div className="summary-card">
          <h3>Total Premium Amount</h3>
          <p className="summary-value">
            {formatCurrency(
              policies.reduce((sum, p) => sum + parseFloat(p.premiumAmount), 0)
            )}
          </p>
        </div>

        <div className="summary-card">
          <h3>Total Sum Insured</h3>
          <p className="summary-value">
            {formatCurrency(
              policies.reduce((sum, p) => sum + parseFloat(p.sumInsured), 0)
            )}
          </p>
        </div>
      </div>
    </div>
  );
}
