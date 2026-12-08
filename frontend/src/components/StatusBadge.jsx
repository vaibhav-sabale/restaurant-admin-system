import { ORDER_STATUS_META, ORDER_TYPE_META } from '../constants/orderStatus';

export function StatusBadge({ status }) {
  const meta = ORDER_STATUS_META[status] || {
    label: status || 'Unknown',
    badgeClass: 'status-badge--pending',
  };

  return (
    <span className={`status-badge ${meta.badgeClass}`}>
      <span className="status-badge__dot" aria-hidden="true" />
      {meta.label}
    </span>
  );
}

export function OrderTypeChip({ orderType }) {
  const meta = ORDER_TYPE_META[orderType] || {
    label: orderType || 'Order',
    className: 'type-chip--delivery',
  };

  return <span className={`type-chip ${meta.className}`}>{meta.label}</span>;
}
