import { Search, X } from 'lucide-react';
import { ORDER_STATUS_LIST, ORDER_STATUS_META } from '../constants/orderStatus';

export function OrderFilters({
  searchQuery,
  onSearchChange,
  statusFilter,
  onStatusChange,
  stats,
  resultCount,
}) {
  const totalCount = stats?.totalOrders ?? 0;
  const statusCounts = stats?.statusCounts ?? {};

  return (
    <section className="toolbar" aria-label="Search and filter orders">
      <div className="toolbar__top">
        <div className="search-field">
          <Search size={17} className="search-field__icon" aria-hidden="true" />
          <input
            type="search"
            className="search-field__input"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Search by customer name or order ID (e.g. Aarav or ORD-1001)..."
            aria-label="Search orders by customer name or order ID"
          />
          {searchQuery && (
            <button
              type="button"
              className="search-field__clear"
              onClick={() => onSearchChange('')}
              aria-label="Clear search"
            >
              <X size={15} />
            </button>
          )}
        </div>

        <div className="toolbar__summary">
          Showing <strong>{resultCount}</strong>{' '}
          {resultCount === 1 ? 'order' : 'orders'}
        </div>
      </div>

      <div className="filter-pills" role="tablist" aria-label="Filter by order status">
        <button
          type="button"
          role="tab"
          aria-selected={statusFilter === 'ALL'}
          className={`filter-pill ${statusFilter === 'ALL' ? 'is-active' : ''}`}
          onClick={() => onStatusChange('ALL')}
        >
          <span>All Orders</span>
          <span className="filter-pill__count">{totalCount}</span>
        </button>

        {ORDER_STATUS_LIST.map((statusKey) => {
          const meta = ORDER_STATUS_META[statusKey];
          const isActive = statusFilter === statusKey;
          const count = statusCounts[statusKey] ?? 0;

          return (
            <button
              key={statusKey}
              type="button"
              role="tab"
              aria-selected={isActive}
              className={`filter-pill ${isActive ? 'is-active' : ''}`}
              onClick={() => onStatusChange(statusKey)}
            >
              <span>{meta.label}</span>
              <span className="filter-pill__count">{count}</span>
            </button>
          );
        })}
      </div>
    </section>
  );
}
