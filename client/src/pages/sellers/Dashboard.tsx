import React, { useEffect, useState } from 'react';
import { Package, ShoppingCart, TrendingUp, Star } from 'lucide-react';
import { sellerAPI } from '../../services/apiService';

const SellerDashboard: React.FC = () => {
  const [stats, setStats] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      const response = await sellerAPI.getSellerStats();
      setStats(response.data);
    } catch (error) {
      console.error('Failed to load seller stats:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const statCards = [
    {
      icon: Package,
      label: 'Products Listed',
      value: stats?.productsCount || 0,
      color: 'bg-blue-500',
    },
    {
      icon: ShoppingCart,
      label: 'Orders',
      value: stats?.ordersCount || 0,
      color: 'bg-green-500',
    },
    {
      icon: TrendingUp,
      label: 'Sales',
      value: `$${stats?.totalSales || 0}`,
      color: 'bg-purple-500',
    },
    {
      icon: Star,
      label: 'Rating',
      value: `${stats?.rating || 0}/5`,
      color: 'bg-yellow-500',
    },
  ];

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">Seller Dashboard</h1>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {statCards.map((card) => {
              const Icon = card.icon;
              return (
                <div
                  key={card.label}
                  className="bg-white rounded-lg shadow p-6"
                >
                  <div className="flex justify-between items-start">
                    <div>
                      <p className="text-gray-600 text-sm font-medium mb-2">
                        {card.label}
                      </p>
                      <p className="text-3xl font-bold">{card.value}</p>
                    </div>
                    <div className={`${card.color} p-3 rounded-lg text-white`}>
                      <Icon className="w-6 h-6" />
                    </div>
                  </div>
                </div>
              );
            })}
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-4">Recent Orders</h3>
              <div className="space-y-4">
                {[1, 2, 3, 4].map((i) => (
                  <div
                    key={i}
                    className="flex justify-between items-center p-3 bg-gray-50 rounded-lg"
                  >
                    <div>
                      <p className="font-semibold">Order #{2000 + i}</p>
                      <p className="text-sm text-gray-600">Processing</p>
                    </div>
                    <p className="font-bold text-indigo-600">$149.99</p>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-4">Top Products</h3>
              <div className="space-y-4">
                {[1, 2, 3, 4].map((i) => (
                  <div
                    key={i}
                    className="flex justify-between items-center p-3 bg-gray-50 rounded-lg"
                  >
                    <div>
                      <p className="font-semibold">Product {i}</p>
                      <p className="text-sm text-gray-600">50 sold</p>
                    </div>
                    <div className="flex text-yellow-400">{'★★★★☆'}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default SellerDashboard;
