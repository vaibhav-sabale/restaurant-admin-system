import { Eye, Loader2, RotateCcw, UtensilsCrossed } from 'lucide-react';
import { ORDER_STATUS_LIST, ORDER_STATUS_META } from '../constants/orderStatus';
import {
  formatCurrency,
  formatOrderDate,
  formatRelativeTime,
} from '../utils/formatters';
import { OrderTypeChip, StatusBadge } from './StatusBadge';

export function OrdersTable({
  orders,
  loading,
  updatingOrderIds,
  selectedOrderId,
  onSelectOrder,
  onUpdateStatus,
  hasActiveFilters,
  onResetFilters,
}) {
  if (loading && orders.length === 0) {
    return (
      <div className="table-card">
        <div className="table-state">
          <Loader2 size={28} className="spin" />
          <p className="table-state__title">Loading orders from database...</p>
          <p className="table-state__subtitle">
            Fetching live order records and kitchen statuses.
          </p>
        </div>
      </div>
    );
  }

  if (!loading && orders.length === 0) {
    return (
      <div className="table-card">
        <div className="table-state">
          <UtensilsCrossed size={28} className="table-state__empty-icon" />
          <p className="table-state__title">No matching orders found</p>
          <p className="table-state__subtitle">
            {hasActiveFilters
              ? 'Try clearing your search query or switching the status filter.'
              : 'New customer orders will appear here automatically.'}
          </p>
          {hasActiveFilters && (
            <button
              type="button"
              className="btn btn--secondary"
              onClick={onResetFilters}
            >
              <RotateCcw size={15} />
              Reset Filters
            </button>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="table-card">
      <div className="table-scroll">
        <table className="orders-table">
          <thead>
            <tr>
              <th>Order ID</th>
              <th>Customer Name</th>
              <th>Mobile Number</th>
              <th className="text-right">Total Amount</th>
              <th>Order Status</th>
              <th>Order Date</th>
              <th className="text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            {orders.map((order) => {
              const isUpdating = updatingOrderIds.includes(order.id);
              const isSelected = selectedOrderId === order.id;

              return (
                <tr
                  key={order.id}
                  className={isSelected ? 'is-selected' : ''}
                >
                  <td>
                    <button
                      type="button"
                      className="order-id-btn"
                      onClick={() => onSelectOrder(order.id)}
                      title={`View order details for ${order.orderCode}`}
                    >
                      <span className="order-code">{order.orderCode}</span>
                      <span className="order-db-id">#{order.id}</span>
                    </button>
                  </td>

                  <td>
                    <div className="customer-cell">
                      <span className="customer-cell__name">
                        {order.customerName}
                      </span>
                      <div className="customer-cell__meta">
                        <OrderTypeChip orderType={order.orderType} />
                        <span className="item-count-pill">
                          {order.itemCount}{' '}
                          {order.itemCount === 1 ? 'item' : 'items'}
                        </span>
                      </div>
                    </div>
                  </td>

                  <td>
                    <span className="mono-text">{order.mobileNumber}</span>
                  </td>

                  <td className="text-right">
                    <span className="amount-text">
                      {formatCurrency(order.totalAmount)}
                    </span>
                  </td>

                  <td>
                    <div className="status-cell">
                      <StatusBadge status={order.status} />
                      <div className="status-select-wrap">
                        <select
                          className="status-select"
                          aria-label={`Update status for ${order.orderCode}`}
                          value={order.status}
                          disabled={isUpdating}
                          onChange={(e) =>
                            onUpdateStatus(order.id, e.target.value)
                          }
                        >
                          {ORDER_STATUS_LIST.map((statusOption) => (
                            <option key={statusOption} value={statusOption}>
                              {ORDER_STATUS_META[statusOption].label}
                            </option>
                          ))}
                        </select>
                        {isUpdating && (
                          <Loader2 size={14} className="spin status-spinner" />
                        )}
                      </div>
                    </div>
                  </td>

                  <td>
                    <div className="date-cell">
                      <span>{formatOrderDate(order.orderDate)}</span>
                      <span className="date-cell__relative">
                        {formatRelativeTime(order.orderDate)}
                      </span>
                    </div>
                  </td>

                  <td className="text-right">
                    <button
                      type="button"
                      className="btn btn--ghost"
                      onClick={() => onSelectOrder(order.id)}
                    >
                      <Eye size={15} />
                      Details
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
