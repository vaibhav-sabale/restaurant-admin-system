import {
  CheckCheck,
  ChefHat,
  Clock,
  ClipboardList,
  IndianRupee,
  PackageCheck,
  ShoppingBag,
  XCircle,
} from 'lucide-react';
import { ORDER_STATUS_LIST, ORDER_STATUS_META } from '../constants/orderStatus';
import { formatCurrency } from '../utils/formatters';

const STATUS_ICONS = {
  PENDING: Clock,
  CONFIRMED: ClipboardList,
  PREPARING: ChefHat,
  READY: PackageCheck,
  DELIVERED: CheckCheck,
  CANCELLED: XCircle,
};

export function StatsCards({ stats, activeStatus, onSelectStatus, loading }) {
  const totalOrders = stats?.totalOrders ?? 0;
  const activeOrders = stats?.activeOrders ?? 0;
  const totalRevenue = stats?.totalRevenue ?? 0;
  const statusCounts = stats?.statusCounts ?? {};

  return (
    <section className="stats-section" aria-label="Order summary statistics">
      <div className="stats-overview">
        <button
          type="button"
          className={`overview-card overview-card--primary ${
            activeStatus === 'ALL' ? 'is-selected' : ''
          }`}
          onClick={() => onSelectStatus('ALL')}
        >
          <div className="overview-card__top">
            <span className="overview-card__label">Total Orders</span>
            <span className="overview-card__icon">
              <ShoppingBag size={18} />
            </span>
          </div>
          <div className="overview-card__value">
            {loading && !stats ? '—' : totalOrders}
          </div>
          <div className="overview-card__meta">
            <span>{activeOrders} active in queue</span>
          </div>
        </button>

        <div className="overview-card overview-card--revenue">
          <div className="overview-card__top">
            <span className="overview-card__label">Gross Order Volume</span>
            <span className="overview-card__icon overview-card__icon--revenue">
              <IndianRupee size={18} />
            </span>
          </div>
          <div className="overview-card__value">
            {loading && !stats ? '—' : formatCurrency(totalRevenue)}
          </div>
          <div className="overview-card__meta">
            <span>
              Delivered: {formatCurrency(stats?.deliveredRevenue ?? 0)}
            </span>
          </div>
        </div>
      </div>

      <div className="status-cards-grid">
        {ORDER_STATUS_LIST.map((statusKey) => {
          const meta = ORDER_STATUS_META[statusKey];
          const Icon = STATUS_ICONS[statusKey];
          const count = statusCounts[statusKey] ?? 0;
          const isSelected = activeStatus === statusKey;

          return (
            <button
              key={statusKey}
              type="button"
              className={`status-stat-card ${isSelected ? 'is-selected' : ''}`}
              onClick={() =>
                onSelectStatus(isSelected ? 'ALL' : statusKey)
              }
              aria-pressed={isSelected}
            >
              <div className="status-stat-card__header">
                <span className="status-stat-card__label">{meta.label}</span>
                <span
                  className="status-stat-card__icon"
                  style={{ color: meta.accentColor }}
                >
                  <Icon size={16} />
                </span>
              </div>
              <div className="status-stat-card__count">
                {loading && !stats ? '—' : count}
              </div>
            </button>
          );
        })}
      </div>
    </section>
  );
}
