import React from 'react';
import { FiMapPin, FiTruck, FiEdit2, FiTrash2 } from 'react-icons/fi';

interface ShipmentCardProps {
  shipment: {
    trackingNumber: string;
    orderId: string;
    status:
      | 'PENDING'
      | 'IN_TRANSIT'
      | 'OUT_FOR_DELIVERY'
      | 'DELIVERED'
      | 'FAILED'
      | 'RETURNED';
    carrier: string;
    shippingMethod: string;
    originCity: string;
    originState: string;
    destinationCity: string;
    destinationState: string;
    shippedDate: string;
    estimatedDeliveryDays: number;
    driverId?: string;
    vehicleNumber?: string;
  };
  onEdit: () => void;
  onDelete: () => void;
  onTrackingDetails: () => void;
}

const ShipmentCard: React.FC<ShipmentCardProps> = ({
  shipment,
  onEdit,
  onDelete,
  onTrackingDetails,
}) => {
  const statusColors: Record<string, string> = {
    PENDING: 'bg-orange-500',
    IN_TRANSIT: 'bg-blue-500',
    OUT_FOR_DELIVERY: 'bg-green-500',
    DELIVERED: 'bg-green-600',
    FAILED: 'bg-red-500',
    RETURNED: 'bg-yellow-600',
  };

  const daysLeft = shipment.estimatedDeliveryDays;
  const shippedDate = new Date(shipment.shippedDate);

  return (
    <div className="border border-gray-200 rounded-lg p-5 m-2 bg-white shadow hover:shadow-lg hover:-translate-y-1 transition-all">
      <div className="flex justify-between items-start border-b-2 border-gray-100 pb-3 mb-3">
        <div>
          <h3 className="text-lg font-bold text-gray-800 font-mono m-0 flex items-center gap-2">
            <FiTruck className="text-orange-600" /> {shipment.trackingNumber}
          </h3>
          <p className="text-gray-600 text-sm m-0">Order: {shipment.orderId}</p>
        </div>
        <span
          className={`${statusColors[shipment.status]} text-white px-3 py-1 rounded-full text-xs font-bold`}
        >
          {shipment.status.replace(/_/g, ' ')}
        </span>
      </div>
      <div className="text-sm text-gray-600 space-y-2">
        <div className="flex justify-between">
          <span>
            <strong>Carrier:</strong> {shipment.carrier}
          </span>
          <span>
            <strong>Method:</strong> {shipment.shippingMethod}
          </span>
        </div>
        <div className="flex justify-between items-center gap-2">
          <span>
            <strong>From:</strong> {shipment.originCity}, {shipment.originState}
          </span>
          <FiMapPin className="text-red-500 flex-shrink-0" />
          <span>
            <strong>To:</strong> {shipment.destinationCity},{' '}
            {shipment.destinationState}
          </span>
        </div>
        <div className="flex justify-between">
          <span>
            <strong>Shipped:</strong> {shippedDate.toLocaleDateString()}
          </span>
          <span>
            <strong>Est. Delivery:</strong> {daysLeft} days
          </span>
        </div>
        <div className="flex justify-between">
          <span>
            <strong>Driver:</strong> {shipment.driverId || 'N/A'}
          </span>
          <span>
            <strong>Vehicle:</strong> {shipment.vehicleNumber || 'N/A'}
          </span>
        </div>
      </div>
      <div className="flex gap-2 mt-4 pt-3 border-t border-gray-100">
        <button
          onClick={onTrackingDetails}
          className="flex-1 bg-orange-500 hover:bg-orange-600 text-white px-3 py-2 rounded font-bold flex items-center justify-center gap-2 transition text-sm"
        >
          <FiMapPin /> Track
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

export default ShipmentCard;
