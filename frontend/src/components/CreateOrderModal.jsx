import { useEffect, useState } from 'react';
import { Loader2, Minus, Plus, X } from 'lucide-react';
import { createOrder, fetchMenuItems } from '../api/ordersApi';
import { formatCurrency } from '../utils/formatters';

export function CreateOrderModal({ open, onClose, onCreated, onError }) {
  const [menuItems, setMenuItems] = useState([]);
  const [loadingMenu, setLoadingMenu] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const [customerName, setCustomerName] = useState('');
  const [mobileNumber, setMobileNumber] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [orderType, setOrderType] = useState('DELIVERY');
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [notes, setNotes] = useState('');
  const [quantities, setQuantities] = useState({});

  useEffect(() => {
    if (!open) return;

    let active = true;
    setLoadingMenu(true);
    fetchMenuItems()
      .then((items) => {
        if (active) setMenuItems(items || []);
      })
      .catch((err) => {
        if (active) onError(err.message);
      })
      .finally(() => {
        if (active) setLoadingMenu(false);
      });

    return () => {
      active = false;
    };
  }, [open, onError]);

  if (!open) return null;

  const updateQty = (itemId, delta) => {
    setQuantities((prev) => {
      const next = Math.max(0, (prev[itemId] || 0) + delta);
      return { ...prev, [itemId]: next };
    });
  };

  const selectedItems = menuItems
    .filter((item) => (quantities[item.id] || 0) > 0)
    .map((item) => ({
      foodItemId: item.id,
      quantity: quantities[item.id],
      price: Number(item.price),
    }));

  const estimatedTotal = selectedItems.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0
  );

  const resetForm = () => {
    setCustomerName('');
    setMobileNumber('');
    setCustomerEmail('');
    setOrderType('DELIVERY');
    setDeliveryAddress('');
    setNotes('');
    setQuantities({});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (selectedItems.length === 0) {
      onError('Select at least one menu item before placing the order.');
      return;
    }

    setSubmitting(true);
    try {
      const created = await createOrder({
        customerName,
        mobileNumber,
        customerEmail: customerEmail || null,
        orderType,
        deliveryAddress: deliveryAddress || null,
        notes: notes || null,
        items: selectedItems.map(({ foodItemId, quantity }) => ({
          foodItemId,
          quantity,
        })),
      });
      resetForm();
      onCreated(created);
    } catch (err) {
      onError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose} role="presentation">
      <div
        className="modal"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-modal="true"
        aria-label="Create new customer order"
      >
        <div className="modal__header">
          <div>
            <h2>Place New Customer Order</h2>
            <p>Creates a real persisted order in the MySQL database.</p>
          </div>
          <button
            type="button"
            className="icon-btn"
            onClick={onClose}
            aria-label="Close modal"
          >
            <X size={18} />
          </button>
        </div>

        <form className="modal__form" onSubmit={handleSubmit}>
          <div className="form-grid">
            <label className="form-field">
              <span>Customer Name *</span>
              <input
                type="text"
                required
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                placeholder="e.g. Jordan Lee"
              />
            </label>

            <label className="form-field">
              <span>Mobile Number *</span>
              <input
                type="tel"
                required
                value={mobileNumber}
                onChange={(e) => setMobileNumber(e.target.value)}
                placeholder="+91-98765-43210"
              />
            </label>

            <label className="form-field">
              <span>Order Type</span>
              <select
                value={orderType}
                onChange={(e) => setOrderType(e.target.value)}
              >
                <option value="DELIVERY">Delivery</option>
                <option value="DINE_IN">Dine-In</option>
                <option value="TAKEAWAY">Takeaway</option>
              </select>
            </label>

            <label className="form-field">
              <span>Table / Address</span>
              <input
                type="text"
                value={deliveryAddress}
                onChange={(e) => setDeliveryAddress(e.target.value)}
                placeholder="Table 5 or Street Address"
              />
            </label>

            <label className="form-field">
              <span>Customer Email</span>
              <input
                type="email"
                value={customerEmail}
                onChange={(e) => setCustomerEmail(e.target.value)}
                placeholder="customer@example.com"
              />
            </label>

            <label className="form-field">
              <span>Kitchen Notes</span>
              <input
                type="text"
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Allergies, extra sauce, etc."
              />
            </label>
          </div>

          <div className="menu-picker">
            <div className="menu-picker__header">
              <span>Select Menu Items *</span>
              <strong>Total: {formatCurrency(estimatedTotal)}</strong>
            </div>

            {loadingMenu ? (
              <div className="menu-picker__loading">
                <Loader2 size={18} className="spin" /> Loading menu...
              </div>
            ) : (
              <div className="menu-picker__list">
                {menuItems.map((item) => {
                  const qty = quantities[item.id] || 0;
                  return (
                    <div
                      key={item.id}
                      className={`menu-picker__row ${qty > 0 ? 'is-added' : ''}`}
                    >
                      <div>
                        <div className="menu-picker__name">{item.name}</div>
                        <div className="menu-picker__meta">
                          {item.category} · {formatCurrency(item.price)}
                        </div>
                      </div>
                      <div className="qty-stepper">
                        <button
                          type="button"
                          className="qty-btn"
                          onClick={() => updateQty(item.id, -1)}
                          disabled={qty === 0}
                          aria-label={`Decrease ${item.name}`}
                        >
                          <Minus size={13} />
                        </button>
                        <span className="qty-value">{qty}</span>
                        <button
                          type="button"
                          className="qty-btn"
                          onClick={() => updateQty(item.id, 1)}
                          aria-label={`Increase ${item.name}`}
                        >
                          <Plus size={13} />
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>

          <div className="modal__footer">
            <button
              type="button"
              className="btn btn--secondary"
              onClick={onClose}
              disabled={submitting}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="btn btn--primary"
              disabled={submitting || selectedItems.length === 0}
            >
              {submitting ? (
                <>
                  <Loader2 size={15} className="spin" />
                  Creating Order...
                </>
              ) : (
                `Create Order (${formatCurrency(estimatedTotal)})`
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
