import React, { useEffect, useState } from 'react';
import { BarChart3, TrendingUp, Users, ShoppingCart } from 'lucide-react';
import { sellerAPI } from '../../services/apiService';

const SellerAnalytics: React.FC = () => {
  const [analytics, setAnalytics] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [timeRange, setTimeRange] = useState('7days');

  useEffect(() => {
    loadAnalytics();
  }, [timeRange]);

  const loadAnalytics = async () => {
    try {
      const response = await sellerAPI.getSellerStats();
      setAnalytics(response.data);
    } catch (error) {
      console.error('Failed to load analytics:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const metrics = [
    {
      icon: ShoppingCart,
      label: 'Total Orders',
      value: analytics?.ordersCount || 0,
      change: '+12%',
      color: 'bg-blue-500',
    },
    {
      icon: TrendingUp,
      label: 'Revenue',
      value: `$${analytics?.totalSales || 0}`,
      change: '+8%',
      color: 'bg-green-500',
    },
    {
      icon: Users,
      label: 'Customers',
      value: analytics?.customersCount || 0,
      change: '+5%',
      color: 'bg-purple-500',
    },
    {
      icon: BarChart3,
      label: 'Avg Order Value',
      value: `$${analytics?.avgOrderValue || 0}`,
      change: '+3%',
      color: 'bg-yellow-500',
    },
  ];

  return (
    <div>
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold">Analytics</h1>
        <select
          value={timeRange}
          onChange={(e) => setTimeRange(e.target.value)}
          className="px-4 py-2 border rounded-lg"
          title="Select time range"
        >
          <option value="7days">Last 7 Days</option>
          <option value="30days">Last 30 Days</option>
          <option value="90days">Last 90 Days</option>
          <option value="yearly">This Year</option>
        </select>
      </div>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : (
        <>
          {/* Metrics */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {metrics.map((metric) => {
              const Icon = metric.icon;
              return (
                <div
                  key={metric.label}
                  className="bg-white rounded-lg shadow p-6"
                >
                  <div className="flex justify-between items-start mb-4">
                    <div
                      className={`${metric.color} p-3 rounded-lg text-white`}
                    >
                      <Icon className="w-6 h-6" />
                    </div>
                    <span className="text-green-600 text-sm font-semibold">
                      {metric.change}
                    </span>
                  </div>
                  <p className="text-gray-600 text-sm font-medium mb-2">
                    {metric.label}
                  </p>
                  <p className="text-3xl font-bold">{metric.value}</p>
                </div>
              );
            })}
          </div>

          {/* Charts Section */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-6">Sales Trend</h3>
              <div className="h-64 bg-gradient-to-br from-blue-50 to-blue-100 rounded-lg flex items-center justify-center">
                <p className="text-gray-600">
                  Line chart will be displayed here
                </p>
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-6">Product Performance</h3>
              <div className="h-64 bg-gradient-to-br from-green-50 to-green-100 rounded-lg flex items-center justify-center">
                <p className="text-gray-600">
                  Bar chart will be displayed here
                </p>
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-6">Category Distribution</h3>
              <div className="h-64 bg-gradient-to-br from-purple-50 to-purple-100 rounded-lg flex items-center justify-center">
                <p className="text-gray-600">
                  Pie chart will be displayed here
                </p>
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-6">Customer Insights</h3>
              <div className="space-y-4">
                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                  <span className="text-gray-600">New Customers</span>
                  <span className="font-bold text-indigo-600">
                    {analytics?.newCustomers || 0}
                  </span>
                </div>
                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                  <span className="text-gray-600">Repeat Customers</span>
                  <span className="font-bold text-indigo-600">
                    {analytics?.repeatCustomers || 0}%
                  </span>
                </div>
                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                  <span className="text-gray-600">Conversion Rate</span>
                  <span className="font-bold text-indigo-600">
                    {analytics?.conversionRate || 0}%
                  </span>
                </div>
                <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                  <span className="text-gray-600">Avg Rating</span>
                  <span className="font-bold text-indigo-600">5.0/5.0</span>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default SellerAnalytics;
