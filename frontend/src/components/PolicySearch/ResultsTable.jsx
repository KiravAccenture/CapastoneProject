import React from 'react';
import './ResultsTable.css';

const ResultsTable = ({ results, sortConfig, onSort }) => {
  const getSortIndicator = (columnKey) => {
    if (sortConfig.key === columnKey) {
      return sortConfig.direction === 'asc' ? ' ▲' : ' ▼';
    }
    return '';
  };

  const getStatusClass = (status) => {
    switch (status) {
      case 'PAID':
        return 'status-paid';
      case 'PENDING':
        return 'status-pending';
      case 'PARTIALLY_PAID':
        return 'status-partial';
      default:
        return '';
    }
  };

  const formatCurrency = (amount) => {
    return parseFloat(amount).toFixed(2);
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString();
  };

  return (
    <div className="results-table-wrapper">
      <table className="results-table">
        <thead>
          <tr>
            <th onClick={() => onSort('policyNumber')} className="sortable">
              Policy #
              {getSortIndicator('policyNumber')}
            </th>
            <th onClick={() => onSort('customerName')} className="sortable">
              Customer Name
              {getSortIndicator('customerName')}
            </th>
            <th onClick={() => onSort('dateOfBirth')} className="sortable">
              Date of Birth
              {getSortIndicator('dateOfBirth')}
            </th>
            <th>Policy Name</th>
            <th>Type</th>
            <th onClick={() => onSort('policyStartDate')} className="sortable">
              Start Date
              {getSortIndicator('policyStartDate')}
            </th>
            <th onClick={() => onSort('policyMaturityDate')} className="sortable">
              Maturity Date
              {getSortIndicator('policyMaturityDate')}
            </th>
            <th className="currency-col">Total Premium</th>
            <th>Payment Status</th>
            <th className="currency-col">Paid Amount</th>
            <th className="currency-col">Remaining</th>
          </tr>
        </thead>
        <tbody>
          {results.map((policy) => (
            <tr key={policy.policyId} className={getStatusClass(policy.premiumPaymentStatus)}>
              <td className="policy-id">
                <span className="policy-number">{policy.policyNumber}</span>
              </td>
              <td>{policy.customerName}</td>
              <td>{formatDate(policy.dateOfBirth)}</td>
              <td>{policy.policyName}</td>
              <td>{policy.policyType}</td>
              <td>{formatDate(policy.policyStartDate)}</td>
              <td>{formatDate(policy.policyMaturityDate)}</td>
              <td className="currency-col">
                ₹{formatCurrency(policy.totalPremiumPayable)}
              </td>
              <td>
                <span className={`badge ${getStatusClass(policy.premiumPaymentStatus)}`}>
                  {policy.premiumPaymentStatus}
                </span>
              </td>
              <td className="currency-col">
                ₹{formatCurrency(policy.totalPremiumPaid)}
              </td>
              <td className="currency-col">
                ₹{formatCurrency(policy.remainingPremium)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default ResultsTable;
