import React, { useEffect, useState } from 'react';
import { CheckCircle } from 'lucide-react';
import { deliveryAPI } from '../../services/apiService';
import { Button } from '../../components/ui/button';

const DeliveryHistory: React.FC = () => {
  const [deliveries, setDeliveries] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadDeliveries();
  }, []);

  const loadDeliveries = async () => {
    try {
      const response = await deliveryAPI.getAssignedDeliveries('DELIVERED');
      setDeliveries(response.data.deliveries || []);
    } catch (error) {
      console.error('Failed to load deliveries:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">Delivery History</h1>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : deliveries.length === 0 ? (
        <div className="text-center py-12 bg-gray-50 rounded-lg">
          <p className="text-gray-600">No completed deliveries</p>
        </div>
      ) : (
        <div className="space-y-4">
          {deliveries.map((delivery) => (
            <div
              key={delivery.id}
              className="bg-white rounded-lg shadow p-6 hover:shadow-lg transition"
            >
              <div className="flex justify-between items-start mb-4">
                <div className="flex items-start gap-4">
                  <CheckCircle className="w-6 h-6 text-green-600 mt-1" />
                  <div>
                    <h3 className="text-lg font-bold">
                      Shipment #{delivery.trackingNumber}
                    </h3>
                    <p className="text-sm text-gray-600">
                      Order: {delivery.orderNumber}
                    </p>
                  </div>
                </div>
                <span className="bg-green-100 text-green-800 px-3 py-1 rounded-full text-sm font-semibold">
                  Delivered
                </span>
              </div>

              <div className="grid grid-cols-2 gap-4 mb-4 pb-4 border-b">
                <div>
                  <p className="text-gray-600 text-sm">Delivered On</p>
                  <p className="font-semibold">
                    {new Date(delivery.actualDelivery).toLocaleDateString()}
                  </p>
                </div>
                <div>
                  <p className="text-gray-600 text-sm">Customer</p>
                  <p className="font-semibold">{delivery.customerName}</p>
                </div>
              </div>

              <div className="flex gap-3">
                <Button variant="outline" className="text-sm">
                  View Details
                </Button>
                <Button variant="outline" className="text-sm">
                  Receipt
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default DeliveryHistory;
