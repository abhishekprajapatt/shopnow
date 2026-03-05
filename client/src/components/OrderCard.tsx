import React from 'react';
import { FiEye, FiEdit2, FiTrash2, FiPackage } from 'react-icons/fi';

interface OrderCardProps {
  order: {
    orderNumber: string;
    status:
      | 'PENDING'
      | 'CONFIRMED'
      | 'PROCESSING'
      | 'SHIPPED'
      | 'DELIVERED'
      | 'CANCELLED'
      | 'RETURNED';
    recipientName: string;
    totalAmount: number;
    items?: any[];
    recipientEmail: string;
    recipientPhone: string;
    deliveryAddress: string;
    deliveryCity: string;
    deliveryState: string;
    deliveryZipCode: string;
    deliveryCountry: string;
    createdAt: string;
  };
  onEdit: () => void;
  onDelete: () => void;
  onViewDetails: () => void;
}

const OrderCard: React.FC<OrderCardProps> = ({
  order,
  onEdit,
  onDelete,
  onViewDetails,
}) => {
  const statusColors: Record<string, string> = {
    PENDING: 'bg-orange-500',
    CONFIRMED: 'bg-blue-500',
    PROCESSING: 'bg-purple-500',
    SHIPPED: 'bg-green-500',
    DELIVERED: 'bg-green-600',
    CANCELLED: 'bg-red-500',
    RETURNED: 'bg-yellow-600',
  };

  return (
    <div className="border border-gray-200 rounded-lg p-5 m-2 bg-white shadow hover:shadow-lg hover:-translate-y-1 transition-all">
      <div className="flex justify-between items-start border-b-2 border-gray-100 pb-3 mb-3">
        <div>
          <h3 className="text-lg font-bold text-gray-800 flex items-center gap-2 m-0">
            <FiPackage className="text-blue-600" /> {order.orderNumber}
          </h3>
          <p className="text-gray-600 text-sm m-0">{order.recipientName}</p>
        </div>
        <span
          className={`${statusColors[order.status]} text-white px-3 py-1 rounded-full text-xs font-bold`}
        >
          {order.status}
        </span>
      </div>
      <div className="text-sm text-gray-600 space-y-1">
        <div className="flex justify-between">
          <span>
            <strong>Amount:</strong> ${order.totalAmount}
          </span>
          <span>
            <strong>Items:</strong> {order.items?.length || 0}
          </span>
        </div>
        <div className="flex justify-between">
          <span>
            <strong>Email:</strong> {order.recipientEmail}
          </span>
          <span>
            <strong>Phone:</strong> {order.recipientPhone}
          </span>
        </div>
        <div>
          <strong>Delivery:</strong> {order.deliveryAddress}
        </div>
        <div className="flex justify-between">
          <span>
            <strong>City:</strong> {order.deliveryCity}, {order.deliveryState}
          </span>
          <span>
            <strong>ZIP:</strong> {order.deliveryZipCode}
          </span>
        </div>
        <div className="flex justify-between">
          <span>
            <strong>Country:</strong> {order.deliveryCountry}
          </span>
          <span>
            <strong>Created:</strong>{' '}
            {new Date(order.createdAt).toLocaleDateString()}
          </span>
        </div>
      </div>
      <div className="flex gap-2 mt-4 pt-3 border-t border-gray-100">
        <button
          onClick={onViewDetails}
          className="flex-1 bg-teal-500 hover:bg-teal-600 text-white px-3 py-2 rounded font-bold flex items-center justify-center gap-2 transition text-sm"
        >
          <FiEye /> View
        </button>
        <button
          onClick={onEdit}
          className="flex-1 bg-blue-500 hover:bg-blue-600 text-white px-3 py-2 rounded font-bold flex items-center justify-center gap-2 transition text-sm"
        >
          <FiEdit2 /> Edit
        </button>
        <button
          onClick={onDelete}
          className="flex-1 bg-red-500 hover:bg-red-600 text-white px-3 py-2 rounded font-bold flex items-center justify-center gap-2 transition text-sm"
        >
          <FiTrash2 /> Delete
        </button>
      </div>
    </div>
  );
};

export default OrderCard;
