export const ORDER_STATUS_LIST = [
  'PENDING',
  'CONFIRMED',
  'PREPARING',
  'READY',
  'DELIVERED',
  'CANCELLED',
];

export const ACTIVE_WORKFLOW_STEPS = [
  'PENDING',
  'CONFIRMED',
  'PREPARING',
  'READY',
  'DELIVERED',
];

export const ORDER_STATUS_META = {
  PENDING: {
    label: 'Pending',
    description: 'Awaiting kitchen confirmation',
    badgeClass: 'status-badge--pending',
    accentColor: '#D97706',
  },
  CONFIRMED: {
    label: 'Confirmed',
    description: 'Accepted and queued',
    badgeClass: 'status-badge--confirmed',
    accentColor: '#2563EB',
  },
  PREPARING: {
    label: 'Preparing',
    description: 'Cooking in kitchen',
    badgeClass: 'status-badge--preparing',
    accentColor: '#EA580C',
  },
  READY: {
    label: 'Ready',
    description: 'Ready for pickup or courier',
    badgeClass: 'status-badge--ready',
    accentColor: '#059669',
  },
  DELIVERED: {
    label: 'Delivered',
    description: 'Completed and handed over',
    badgeClass: 'status-badge--delivered',
    accentColor: '#0F766E',
  },
  CANCELLED: {
    label: 'Cancelled',
    description: 'Order cancelled',
    badgeClass: 'status-badge--cancelled',
    accentColor: '#DC2626',
  },
};

export const ORDER_TYPE_META = {
  DELIVERY: { label: 'Delivery', className: 'type-chip--delivery' },
  DINE_IN: { label: 'Dine-In', className: 'type-chip--dinein' },
  TAKEAWAY: { label: 'Takeaway', className: 'type-chip--takeaway' },
};
