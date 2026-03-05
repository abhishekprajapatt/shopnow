import React, { useEffect, useState } from 'react';
import { Truck, CheckCircle, Clock, MapPin } from 'lucide-react';
import { deliveryAPI } from '../../services/apiService';
import { Button } from '../../components/ui/button';

const DeliveryDashboard: React.FC = () => {
  const [deliveries, setDeliveries] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadDeliveries();
  }, []);

  const loadDeliveries = async () => {
    try {
      const response = await deliveryAPI.getAssignedDeliveries();
      setDeliveries(response.data?.deliveries || []);
    } catch (error) {
      console.error('Failed to load deliveries:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const completedCount = deliveries.filter(
    (d) => d.status === 'DELIVERED',
  ).length;
  const pendingCount = deliveries.filter(
    (d) => d.status !== 'DELIVERED',
  ).length;
  const stats = [
    {
      icon: Truck,
      label: 'Active Deliveries',
      value: pendingCount,
      color: 'bg-blue-500',
    },
    {
      icon: CheckCircle,
      label: 'Completed',
      value: completedCount,
      color: 'bg-green-500',
    },
    {
      icon: Clock,
      label: 'Total Deliveries',
      value: deliveries.length,
      color: 'bg-purple-500',
    },
  ];

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">Delivery Dashboard</h1>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : (
        <>
          {/* Stats */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            {stats.map((stat) => {
              const Icon = stat.icon;
              return (
                <div
                  key={stat.label}
                  className="bg-white rounded-lg shadow p-6"
                >
                  <div className="flex justify-between items-start">
                    <div>
                      <p className="text-gray-600 text-sm font-medium mb-2">
                        {stat.label}
                      </p>
                      <p className="text-3xl font-bold">{stat.value}</p>
                    </div>
                    <div className={`${stat.color} p-3 rounded-lg text-white`}>
                      <Icon className="w-6 h-6" />
                    </div>
                  </div>
                </div>
              );
            })}
          </div>

          {/* Assigned Deliveries */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-2xl font-bold mb-6">Assigned Deliveries</h3>

            {deliveries.length === 0 ? (
              <div className="text-center py-12">
                <p className="text-gray-600">No deliveries assigned</p>
              </div>
            ) : (
              <div className="space-y-4">
                {deliveries.map((delivery) => (
                  <div
                    key={delivery.id}
                    className="border border-gray-200 rounded-lg p-5 hover:shadow-md transition"
                  >
                    <div className="flex justify-between items-start mb-4">
                      <div>
                        <h4 className="font-bold text-lg">
                          Shipment #{delivery.trackingNumber}
                        </h4>
                        <p className="text-sm text-gray-600">
                          Order: {delivery.orderNumber}
                        </p>
                      </div>
                      <span
                        className={`text-xs px-3 py-1 rounded-full font-semibold ${
                          delivery.status === 'DELIVERED'
                            ? 'bg-green-100 text-green-800'
                            : delivery.status === 'IN_TRANSIT'
                              ? 'bg-blue-100 text-blue-800'
                              : 'bg-yellow-100 text-yellow-800'
                        }`}
                      >
                        {delivery.status}
                      </span>
                    </div>

                    <div className="grid grid-cols-2 gap-4 mb-4 text-sm">
                      <div className="flex items-start space-x-2">
                        <MapPin className="w-5 h-5 text-gray-600 mt-0.5" />
                        <div>
                          <p className="text-gray-600">Delivery Address</p>
                          <p className="font-semibold">
                            {delivery.address || 'Address not specified'}
                          </p>
                        </div>
                      </div>
                      <div>
                        <p className="text-gray-600">Estimated Delivery</p>
                        <p className="font-semibold">
                          {new Date(
                            delivery.estimatedDelivery,
                          ).toLocaleDateString()}
                        </p>
                      </div>
                    </div>

                    {delivery.status !== 'DELIVERED' && (
                      <div className="flex space-x-3">
                        <Button className="flex-1 bg-blue-600 hover:bg-blue-700">
                          Start Delivery
                        </Button>
                        <Button variant="outline" className="flex-1">
                          View Details
                        </Button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
};

export default DeliveryDashboard;
