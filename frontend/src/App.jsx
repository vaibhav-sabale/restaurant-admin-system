import { useCallback, useEffect, useRef, useState } from 'react';
import {
  AlertTriangle,
  Flame,
  Plus,
  Radio,
  RefreshCw,
} from 'lucide-react';
import {
  fetchDashboardStats,
  fetchOrderById,
  fetchOrders,
  updateOrderStatus,
} from './api/ordersApi';
import { CreateOrderModal } from './components/CreateOrderModal';
import { OrderDetailDrawer } from './components/OrderDetailDrawer';
import { OrderFilters } from './components/OrderFilters';
import { OrdersTable } from './components/OrdersTable';
import { StatsCards } from './components/StatsCards';
import { ToastList } from './components/ToastList';
import { ORDER_STATUS_META } from './constants/orderStatus';

export function App() {
  const [orders, setOrders] = useState([]);
  const [stats, setStats] = useState(null);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');

  const [loadingOrders, setLoadingOrders] = useState(true);
  const [loadingStats, setLoadingStats] = useState(true);
  const [apiError, setApiError] = useState('');
  const [lastSyncedAt, setLastSyncedAt] = useState(null);
  const [autoRefresh, setAutoRefresh] = useState(true);

  const [updatingOrderIds, setUpdatingOrderIds] = useState([]);

  const [selectedOrderId, setSelectedOrderId] = useState(null);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [drawerLoading, setDrawerLoading] = useState(false);
  const [drawerError, setDrawerError] = useState('');

  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [toasts, setToasts] = useState([]);

  const requestSeqRef = useRef(0);

  const addToast = useCallback((type, title, message = '') => {
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`;
    setToasts((prev) => [...prev, { id, type, title, message }]);
    window.setTimeout(() => {
      setToasts((prev) => prev.filter((item) => item.id !== id));
    }, 4500);
  }, []);

  const dismissToast = useCallback((id) => {
    setToasts((prev) => prev.filter((item) => item.id !== id));
  }, []);

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedSearch(searchQuery);
    }, 220);
    return () => window.clearTimeout(timer);
  }, [searchQuery]);

  const loadStats = useCallback(async ({ silent = false } = {}) => {
    if (!silent) setLoadingStats(true);
    try {
      const data = await fetchDashboardStats();
      setStats(data);
      setApiError('');
    } catch (err) {
      setApiError(err.message);
    } finally {
      if (!silent) setLoadingStats(false);
    }
  }, []);

  const loadOrders = useCallback(
    async ({ silent = false } = {}) => {
      const seq = ++requestSeqRef.current;
      if (!silent) setLoadingOrders(true);
      try {
        const data = await fetchOrders({
          status: statusFilter,
          search: debouncedSearch,
        });
        if (seq !== requestSeqRef.current) return;
        setOrders(Array.isArray(data) ? data : []);
        setLastSyncedAt(new Date());
        setApiError('');
      } catch (err) {
        if (seq !== requestSeqRef.current) return;
        setApiError(err.message);
      } finally {
        if (seq === requestSeqRef.current && !silent) {
          setLoadingOrders(false);
        }
      }
    },
    [statusFilter, debouncedSearch]
  );

  const refreshAll = useCallback(
    async ({ silent = false } = {}) => {
      await Promise.all([loadStats({ silent }), loadOrders({ silent })]);
    },
    [loadStats, loadOrders]
  );

  useEffect(() => {
    loadStats();
  }, [loadStats]);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  useEffect(() => {
    if (!autoRefresh) return undefined;
    const interval = window.setInterval(() => {
      refreshAll({ silent: true });
    }, 15000);
    return () => window.clearInterval(interval);
  }, [autoRefresh, refreshAll]);

  const handleOpenOrderDetails = useCallback(async (orderId) => {
    setSelectedOrderId(orderId);
    setDrawerLoading(true);
    setDrawerError('');
    try {
      const detail = await fetchOrderById(orderId);
      setSelectedOrder(detail);
    } catch (err) {
      setDrawerError(err.message);
      setSelectedOrder(null);
    } finally {
      setDrawerLoading(false);
    }
  }, []);

  const handleCloseDrawer = useCallback(() => {
    setSelectedOrderId(null);
    setSelectedOrder(null);
    setDrawerError('');
  }, []);

  const handleUpdateOrderStatus = useCallback(
    async (orderId, nextStatus) => {
      setUpdatingOrderIds((prev) =>
        prev.includes(orderId) ? prev : [...prev, orderId]
      );
      try {
        const updatedDetail = await updateOrderStatus(orderId, nextStatus);
        const statusLabel =
          ORDER_STATUS_META[updatedDetail.status]?.label ||
          updatedDetail.status;

        if (selectedOrderId === orderId) {
          setSelectedOrder(updatedDetail);
        }

        await refreshAll({ silent: true });

        addToast(
          'success',
          `Order ${updatedDetail.orderCode} Updated`,
          `Status saved as ${statusLabel} in database.`
        );
      } catch (err) {
        addToast('error', 'Failed to Update Status', err.message);
      } finally {
        setUpdatingOrderIds((prev) => prev.filter((id) => id !== orderId));
      }
    },
    [selectedOrderId, refreshAll, addToast]
  );

  const handleOrderCreated = useCallback(
    async (createdOrder) => {
      setCreateModalOpen(false);
      await refreshAll({ silent: true });
      addToast(
        'success',
        `Order ${createdOrder.orderCode} Created`,
        `Placed for ${createdOrder.customerName}.`
      );
      handleOpenOrderDetails(createdOrder.id);
    },
    [refreshAll, addToast, handleOpenOrderDetails]
  );

  const handleResetFilters = useCallback(() => {
    setStatusFilter('ALL');
    setSearchQuery('');
  }, []);

  const hasActiveFilters =
    statusFilter !== 'ALL' || searchQuery.trim().length > 0;

  return (
    <div className="app-shell">
      <ToastList toasts={toasts} onDismiss={dismissToast} />

      <header className="topbar">
        <div className="topbar__inner">
          <div className="brand">
            <div className="brand__mark" aria-hidden="true">
              <Flame size={20} />
            </div>
            <div>
              <h1 className="brand__title">BistroOps Admin</h1>
              <p className="brand__subtitle">
                Restaurant Order &amp; Kitchen Management Console
              </p>
            </div>
          </div>

          <div className="topbar__actions">
            <div
              className={`connection-pill ${
                apiError ? 'is-offline' : 'is-online'
              }`}
              title={
                apiError
                  ? 'Backend connection error'
                  : 'Connected to Spring Boot & MySQL API'
              }
            >
              <Radio size={14} />
              <span>{apiError ? 'API Disconnected' : 'Live Sync'}</span>
            </div>

            {lastSyncedAt && (
              <span className="sync-time">
                Synced{' '}
                {lastSyncedAt.toLocaleTimeString([], {
                  hour: '2-digit',
                  minute: '2-digit',
                  second: '2-digit',
                })}
              </span>
            )}

            <label className="auto-refresh-toggle">
              <input
                type="checkbox"
                checked={autoRefresh}
                onChange={(e) => setAutoRefresh(e.target.checked)}
              />
              <span>Auto 15s</span>
            </label>

            <button
              type="button"
              className="btn btn--secondary"
              onClick={() => refreshAll()}
              disabled={loadingOrders || loadingStats}
            >
              <RefreshCw
                size={15}
                className={loadingOrders || loadingStats ? 'spin' : ''}
              />
              Refresh
            </button>

            <button
              type="button"
              className="btn btn--primary"
              onClick={() => setCreateModalOpen(true)}
            >
              <Plus size={16} />
              New Order
            </button>
          </div>
        </div>
      </header>

      <main className="dashboard-main">
        {apiError && (
          <div className="inline-alert inline-alert--error" role="alert">
            <AlertTriangle size={18} />
            <div className="inline-alert__body">
              <strong>Backend API Error:</strong> {apiError}
            </div>
            <button
              type="button"
              className="btn btn--secondary btn--sm"
              onClick={() => refreshAll()}
            >
              Retry
            </button>
          </div>
        )}

        <StatsCards
          stats={stats}
          activeStatus={statusFilter}
          onSelectStatus={setStatusFilter}
          loading={loadingStats}
        />

        <OrderFilters
          searchQuery={searchQuery}
          onSearchChange={setSearchQuery}
          statusFilter={statusFilter}
          onStatusChange={setStatusFilter}
          stats={stats}
          resultCount={orders.length}
        />

        <OrdersTable
          orders={orders}
          loading={loadingOrders}
          updatingOrderIds={updatingOrderIds}
          selectedOrderId={selectedOrderId}
          onSelectOrder={handleOpenOrderDetails}
          onUpdateStatus={handleUpdateOrderStatus}
          hasActiveFilters={hasActiveFilters}
          onResetFilters={handleResetFilters}
        />
      </main>

      <OrderDetailDrawer
        order={selectedOrder}
        loading={drawerLoading}
        error={drawerError}
        updating={
          selectedOrderId !== null &&
          updatingOrderIds.includes(selectedOrderId)
        }
        onClose={handleCloseDrawer}
        onUpdateStatus={handleUpdateOrderStatus}
      />

      <CreateOrderModal
        open={createModalOpen}
        onClose={() => setCreateModalOpen(false)}
        onCreated={handleOrderCreated}
        onError={(msg) => addToast('error', 'Order Validation Error', msg)}
      />
    </div>
  );
}

export default App;
