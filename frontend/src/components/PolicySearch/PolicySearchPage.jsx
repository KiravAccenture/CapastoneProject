import React, { useState } from 'react';
import { policyService } from '../../services/api';
import SearchFiltersPanel from './SearchFiltersPanel';
import ResultsTable from './ResultsTable';
import PaginationControls from './PaginationControls';
import './PolicySearchPage.css';

const PolicySearchPage = () => {
  const [searchCriteria, setSearchCriteria] = useState({
    policyIdentifier: '',
    customerName: '',
    dateOfBirth: '',
    page: 0,
    pageSize: 20,
  });

  const [results, setResults] = useState([]);
  const [totalCount, setTotalCount] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [hasSearched, setHasSearched] = useState(false);
  const [sortConfig, setSortConfig] = useState({
    key: 'policyNumber',
    direction: 'asc',
  });

  const handleSearch = async (criteria) => {
    setLoading(true);
    setError('');
    setMessage('');
    setResults([]);
    setHasSearched(true);

    try {
      const response = await policyService.searchPoliciesByCriteria(
        criteria.policyIdentifier || null,
        criteria.customerName || null,
        criteria.dateOfBirth || null,
        criteria.page,
        criteria.pageSize
      );

      setResults(response.data.results);
      setTotalCount(response.data.totalCount);
      setTotalPages(response.data.totalPages);
      setSearchCriteria(criteria);

      if (response.data.results.length === 0) {
        setMessage('No policies found matching your search criteria');
      }
    } catch (err) {
      const errorMsg = err.response?.data?.error || 'Failed to search policies';
      setError(errorMsg);
      setResults([]);
      setTotalCount(0);
      setTotalPages(0);
    } finally {
      setLoading(false);
    }
  };

  const handlePageChange = (newPage) => {
    const newCriteria = { ...searchCriteria, page: newPage };
    handleSearch(newCriteria);
  };

  const handlePageSizeChange = (newPageSize) => {
    const newCriteria = { ...searchCriteria, pageSize: newPageSize, page: 0 };
    handleSearch(newCriteria);
  };

  const handleSort = (key) => {
    let direction = 'asc';
    if (sortConfig.key === key && sortConfig.direction === 'asc') {
      direction = 'desc';
    }

    setSortConfig({ key, direction });

    const sortedResults = [...results].sort((a, b) => {
      let aValue = a[key];
      let bValue = b[key];

      // Handle date strings
      if (key === 'policyStartDate' || key === 'policyMaturityDate' || key === 'dateOfBirth') {
        aValue = new Date(aValue);
        bValue = new Date(bValue);
      }

      // Handle numeric strings (amounts)
      if (typeof aValue === 'string' && !isNaN(aValue)) {
        aValue = parseFloat(aValue);
        bValue = parseFloat(bValue);
      }

      if (aValue < bValue) {
        return direction === 'asc' ? -1 : 1;
      }
      if (aValue > bValue) {
        return direction === 'asc' ? 1 : -1;
      }
      return 0;
    });

    setResults(sortedResults);
  };

  return (
    <div className="policy-search-container">
      <div className="search-header">
        <h1>Advanced Policy Search</h1>
        <p className="search-subtitle">Search for insurance policies using multiple criteria</p>
      </div>

      {/* Search Filters */}
      <SearchFiltersPanel onSearch={handleSearch} loading={loading} />

      {/* Error Message */}
      {error && <div className="error-message">{error}</div>}

      {/* Success Message */}
      {message && <div className="info-message">{message}</div>}

      {/* Results Section */}
      {hasSearched && (
        <div className="results-section">
          <div className="results-header">
            <h2>
              Search Results
              {totalCount > 0 && <span className="result-count">({totalCount})</span>}
            </h2>
            {totalCount > 0 && (
              <div className="results-info">
                Showing {searchCriteria.page * searchCriteria.pageSize + 1} to{' '}
                {Math.min(
                  (searchCriteria.page + 1) * searchCriteria.pageSize,
                  totalCount
                )}{' '}
                of {totalCount} policies
              </div>
            )}
          </div>

          {/* Loading State */}
          {loading && (
            <div className="loading-container">
              <div className="spinner"></div>
              <p>Searching policies...</p>
            </div>
          )}

          {/* Results Table */}
          {!loading && results.length > 0 && (
            <>
              <ResultsTable
                results={results}
                sortConfig={sortConfig}
                onSort={handleSort}
              />

              {/* Pagination */}
              {totalPages > 1 && (
                <PaginationControls
                  currentPage={searchCriteria.page}
                  totalPages={totalPages}
                  pageSize={searchCriteria.pageSize}
                  totalCount={totalCount}
                  onPageChange={handlePageChange}
                  onPageSizeChange={handlePageSizeChange}
                />
              )}
            </>
          )}

          {/* No Results */}
          {!loading && results.length === 0 && hasSearched && (
            <div className="no-results">
              <div className="no-results-icon">📋</div>
              <p>No policies found</p>
              <p className="no-results-hint">Try adjusting your search criteria</p>
            </div>
          )}
        </div>
      )}

      {/* Initial State */}
      {!hasSearched && (
        <div className="initial-state">
          <div className="initial-icon">🔍</div>
          <p>Enter your search criteria above to find policies</p>
        </div>
      )}
    </div>
  );
};

export default PolicySearchPage;
