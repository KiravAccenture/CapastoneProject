import React, { useState } from 'react';
import './SearchFiltersPanel.css';

const SearchFiltersPanel = ({ onSearch, loading }) => {
  const [policyIdentifier, setPolicyIdentifier] = useState('');
  const [customerName, setCustomerName] = useState('');
  const [dateOfBirth, setDateOfBirth] = useState('');
  const [pageSize, setPageSize] = useState('20');
  const [error, setError] = useState('');

  const validateSearch = () => {
    if (!policyIdentifier.trim() && !customerName.trim() && !dateOfBirth) {
      setError('Please enter at least one search criterion');
      return false;
    }
    setError('');
    return true;
  };

  const handleSearch = () => {
    if (!validateSearch()) {
      return;
    }

    onSearch({
      policyIdentifier: policyIdentifier.trim(),
      customerName: customerName.trim(),
      dateOfBirth: dateOfBirth || null,
      page: 0,
      pageSize: parseInt(pageSize),
    });
  };

  const handleClear = () => {
    setPolicyIdentifier('');
    setCustomerName('');
    setDateOfBirth('');
    setPageSize('20');
    setError('');
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  };

  return (
    <div className="search-filters-panel">
      <div className="filters-container">
        <div className="filter-group">
          <label htmlFor="policyId">Policy Identifier</label>
          <input
            id="policyId"
            type="text"
            placeholder="Enter policy number"
            value={policyIdentifier}
            onChange={(e) => setPolicyIdentifier(e.target.value)}
            onKeyPress={handleKeyPress}
            disabled={loading}
            className="filter-input"
          />
        </div>

        <div className="filter-group">
          <label htmlFor="customerName">Customer Name</label>
          <input
            id="customerName"
            type="text"
            placeholder="Enter customer name"
            value={customerName}
            onChange={(e) => setCustomerName(e.target.value)}
            onKeyPress={handleKeyPress}
            disabled={loading}
            className="filter-input"
          />
        </div>

        <div className="filter-group">
          <label htmlFor="dateOfBirth">Date of Birth</label>
          <input
            id="dateOfBirth"
            type="date"
            value={dateOfBirth}
            onChange={(e) => setDateOfBirth(e.target.value)}
            disabled={loading}
            className="filter-input"
          />
        </div>

        <div className="filter-group">
          <label htmlFor="pageSize">Results per Page</label>
          <select
            id="pageSize"
            value={pageSize}
            onChange={(e) => setPageSize(e.target.value)}
            disabled={loading}
            className="filter-input"
          >
            <option value="10">10</option>
            <option value="20">20</option>
            <option value="50">50</option>
            <option value="100">100</option>
          </select>
        </div>

        <div className="button-group">
          <button
            className="search-btn"
            onClick={handleSearch}
            disabled={loading}
          >
            {loading ? 'Searching...' : 'Search'}
          </button>
          <button
            className="clear-btn"
            onClick={handleClear}
            disabled={loading}
          >
            Clear
          </button>
        </div>
      </div>

      {error && <div className="filter-error">{error}</div>}

      <div className="filter-info">
        <p>💡 Tip: You can search by policy number, customer name, date of birth, or any combination of these criteria.</p>
      </div>
    </div>
  );
};

export default SearchFiltersPanel;
