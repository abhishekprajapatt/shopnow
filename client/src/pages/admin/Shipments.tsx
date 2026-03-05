import React, { useEffect, useState } from 'react';
import { adminAPI } from '../../services/apiService';
import { Input } from '../../components/ui/input';
import { Button } from '../../components/ui/button';

const AdminShipments: React.FC = () => {
  const [shipments, setShipments] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');

  useEffect(() => {
    loadShipments();
  }, []);

  const loadShipments = async () => {
    try {
      const response = await adminAPI.getAllShipments();
      setShipments(response.data.shipments || []);
    } catch (error) {
      console.error('Failed to load shipments:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const filteredShipments = shipments.filter(
    (shipment) =>
      shipment.trackingNumber.includes(searchTerm) &&
      (!statusFilter || shipment.status === statusFilter),
  );

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">Shipment Management</h1>

      <div className="mb-6 flex gap-4 flex-wrap">
        <Input
          placeholder="Search by tracking number..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className="flex-1 min-w-64"
        />
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="px-4 py-2 border rounded-lg"
          title="Filter shipments by status"
        >
          <option value="">All Status</option>
          <option value="PROCESSING">Processing</option>
          <option value="IN_TRANSIT">In Transit</option>
          <option value="DELIVERED">Delivered</option>
          <option value="FAILED">Failed</option>
        </select>
      </div>

      <div className="bg-white rounded-lg shadow overflow-x-auto">
        <table className="w-full">
          <thead className="bg-gray-50 border-b">
            <tr>
              <th className="px-6 py-3 text-left font-semibold">
                Tracking Number
              </th>
              <th className="px-6 py-3 text-left font-semibold">Order ID</th>
              <th className="px-6 py-3 text-left font-semibold">Carrier</th>
              <th className="px-6 py-3 text-left font-semibold">Status</th>
              <th className="px-6 py-3 text-left font-semibold">
                Est. Delivery
              </th>
              <th className="px-6 py-3 text-left font-semibold">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {isLoading ? (
              <tr>
                <td colSpan={6} className="px-6 py-4 text-center">
                  Loading...
                </td>
              </tr>
            ) : filteredShipments.length === 0 ? (
              <tr>
                <td colSpan={6} className="px-6 py-4 text-center">
                  No shipments found
                </td>
              </tr>
            ) : (
              filteredShipments.map((shipment) => (
                <tr key={shipment.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 font-medium font-mono">
                    {shipment.trackingNumber}
                  </td>
                  <td className="px-6 py-4">#{shipment.orderId}</td>
                  <td className="px-6 py-4">{shipment.carrier}</td>
                  <td className="px-6 py-4">
                    <span
                      className={`px-3 py-1 rounded-full text-sm font-semibold ${
                        shipment.status === 'DELIVERED'
                          ? 'bg-green-100 text-green-800'
                          : shipment.status === 'IN_TRANSIT'
                            ? 'bg-blue-100 text-blue-800'
                            : shipment.status === 'FAILED'
                              ? 'bg-red-100 text-red-800'
                              : 'bg-yellow-100 text-yellow-800'
                      }`}
                    >
                      {shipment.status}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    {new Date(shipment.estimatedDelivery).toLocaleDateString()}
                  </td>
                  <td className="px-6 py-4">
                    <Button variant="outline" className="text-sm">
                      Track
                    </Button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default AdminShipments;
