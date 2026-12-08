import { useEffect, useState } from 'react';
import {
  AlertCircle,
  CalendarClock,
  Check,
  Loader2,
  Mail,
  MapPin,
  Phone,
  StickyNote,
  User,
  X,
} from 'lucide-react';
import {
  ACTIVE_WORKFLOW_STEPS,
  ORDER_STATUS_LIST,
  ORDER_STATUS_META,
} from '../constants/orderStatus';
import { formatCurrency, formatOrderDate } from '../utils/formatters';
import { OrderTypeChip, StatusBadge } from './StatusBadge';

export function OrderDetailDrawer({
  order,
  loading,
  error,
  updating,
  onClose,
  onUpdateStatus,
}) {
  const [selectedStatus, setSelectedStatus] = useState(order?.status || 'PENDING');

  useEffect(() => {
    if (order?.status) {
      setSelectedStatus(order.status);
    }
  }, [order?.id, order?.status]);

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        onClose();
      }
    }
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [onClose]);

  if (!order && !loading && !error) {
    return null;
  }

  const currentStepIndex = order
    ? ACTIVE_WORKFLOW_STEPS.indexOf(order.status)
    : -1;

  return (
    <div className="drawer-backdrop" onClick={onClose} role="presentation">
      <aside
        className="drawer"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-modal="true"
        aria-label="Order details"
      >
        <div className="drawer__header">
          <div>
            <p className="drawer__eyebrow">Order Inspection</p>
            <div className="drawer__title-row">
              <h2 className="drawer__title">
                {order ? order.orderCode : 'Loading Order...'}
              </h2>
              {order && <StatusBadge status={order.status} />}
            </div>
          </div>
          <button
            type="button"
            className="icon-btn"
            onClick={onClose}
            aria-label="Close order details"
          >
            <X size={18} />
          </button>
        </div>

        <div className="drawer__content">
          {loading && (
            <div className="drawer-state">
              <Loader2 size={24} className="spin" />
              <p>Loading full order details...</p>
            </div>
          )}

          {!loading && error && (
            <div className="inline-alert inline-alert--error">
              <AlertCircle size={18} />
              <span>{error}</span>
            </div>
          )}

          {!loading && order && (
            <>
              <section className="drawer-card">
                <div className="drawer-card__header">
                  <h3>Order Status Management</h3>
                  <span className="drawer-meta-id">DB ID #{order.id}</span>
                </div>

                {order.status !== 'CANCELLED' && (
                  <div className="workflow-steps" aria-label="Order progress">
                    {ACTIVE_WORKFLOW_STEPS.map((step, index) => {
                      const reached =
                        currentStepIndex >= 0 && index <= currentStepIndex;
                      const isCurrent = order.status === step;
                      return (
                        <button
                          key={step}
                          type="button"
                          disabled={updating || isCurrent}
                          onClick={() => onUpdateStatus(order.id, step)}
                          className={`workflow-step ${
                            reached ? 'is-reached' : ''
                          } ${isCurrent ? 'is-current' : ''}`}
                          title={`Set status to ${ORDER_STATUS_META[step].label}`}
                        >
                          <span className="workflow-step__dot">
                            {reached ? <Check size={12} /> : index + 1}
                          </span>
                          <span className="workflow-step__label">
                            {ORDER_STATUS_META[step].label}
                          </span>
                        </button>
                      );
                    })}
                  </div>
                )}

                <div className="status-updater">
                  <label htmlFor="drawer-status-select" className="sr-only">
                    Select order status
                  </label>
                  <select
                    id="drawer-status-select"
                    className="status-updater__select"
                    value={selectedStatus}
                    disabled={updating}
                    onChange={(e) => setSelectedStatus(e.target.value)}
                  >
                    {ORDER_STATUS_LIST.map((statusOption) => (
                      <option key={statusOption} value={statusOption}>
                        {ORDER_STATUS_META[statusOption].label} —{' '}
                        {ORDER_STATUS_META[statusOption].description}
                      </option>
                    ))}
                  </select>
                  <button
                    type="button"
                    className="btn btn--primary"
                    disabled={updating || selectedStatus === order.status}
                    onClick={() => onUpdateStatus(order.id, selectedStatus)}
                  >
                    {updating ? (
                      <>
                        <Loader2 size={15} className="spin" />
                        Saving...
                      </>
                    ) : (
                      'Update Status'
                    )}
                  </button>
                </div>
              </section>

              <section className="drawer-card">
                <div className="drawer-card__header">
                  <h3>Customer &amp; Fulfillment</h3>
                  <OrderTypeChip orderType={order.orderType} />
                </div>

                <dl className="detail-list">
                  <div className="detail-list__item">
                    <dt>
                      <User size={14} /> Customer
                    </dt>
                    <dd>{order.customerName}</dd>
                  </div>
                  <div className="detail-list__item">
                    <dt>
                      <Phone size={14} /> Mobile
                    </dt>
                    <dd className="mono-text">{order.mobileNumber}</dd>
                  </div>
                  {order.customerEmail && (
                    <div className="detail-list__item">
                      <dt>
                        <Mail size={14} /> Email
                      </dt>
                      <dd>{order.customerEmail}</dd>
                    </div>
                  )}
                  <div className="detail-list__item">
                    <dt>
                      <MapPin size={14} /> Location
                    </dt>
                    <dd>{order.deliveryAddress || 'Not specified'}</dd>
                  </div>
                  <div className="detail-list__item">
                    <dt>
                      <CalendarClock size={14} /> Placed At
                    </dt>
                    <dd>{formatOrderDate(order.orderDate)}</dd>
                  </div>
                  <div className="detail-list__item">
                    <dt>
                      <CalendarClock size={14} /> Last Updated
                    </dt>
                    <dd>{formatOrderDate(order.updatedAt)}</dd>
                  </div>
                </dl>

                {order.notes && (
                  <div className="kitchen-note">
                    <StickyNote size={15} />
                    <div>
                      <strong>Kitchen / Delivery Note</strong>
                      <p>{order.notes}</p>
                    </div>
                  </div>
                )}
              </section>

              <section className="drawer-card">
                <div className="drawer-card__header">
                  <h3>Ordered Food Items</h3>
                  <span className="drawer-meta-id">
                    {order.items?.length || 0} line items
                  </span>
                </div>

                <div className="items-table-wrap">
                  <table className="items-table">
                    <thead>
                      <tr>
                        <th>Food Item</th>
                        <th className="text-center">Qty</th>
                        <th className="text-right">Price</th>
                        <th className="text-right">Subtotal</th>
                      </tr>
                    </thead>
                    <tbody>
                      {(order.items || []).map((item) => (
                        <tr key={item.id}>
                          <td>
                            <div className="item-name">{item.itemName}</div>
                            <div className="item-category">{item.category}</div>
                          </td>
                          <td className="text-center mono-text">
                            x{item.quantity}
                          </td>
                          <td className="text-right mono-text">
                            {formatCurrency(item.unitPrice)}
                          </td>
                          <td className="text-right amount-text">
                            {formatCurrency(item.subtotal)}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                    <tfoot>
                      <tr>
                        <td colSpan={3} className="total-label">
                          Total Amount
                        </td>
                        <td className="text-right total-value">
                          {formatCurrency(order.totalAmount)}
                        </td>
                      </tr>
                    </tfoot>
                  </table>
                </div>
              </section>
            </>
          )}
        </div>
      </aside>
    </div>
  );
}
