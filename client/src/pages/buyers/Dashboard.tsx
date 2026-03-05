import React, { useEffect, useState } from 'react';
import { ShoppingCart, Heart, Truck, User } from 'lucide-react';
import { Link } from 'react-router-dom';
import { orderAPI } from '../../services/apiService';
import { ROUTES } from '../../config';
import { Button } from '../../components/ui/button';

const BuyerDashboard: React.FC = () => {
  const [orders, setOrders] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    try {
      const response = await orderAPI.getUserOrders();
      setOrders(response.data?.orders || []);
    } catch (error) {
      console.error('Failed to load orders:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">My Dashboard</h1>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : (
        <>
          {/* Quick Stats */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            <div className="bg-white rounded-lg shadow p-6">
              <div className="flex justify-between items-start">
                <div>
                  <p className="text-gray-600 text-sm font-medium mb-2">
                    Active Orders
                  </p>
                  <p className="text-3xl font-bold">
                    {orders.filter((o) => o.status !== 'DELIVERED').length}
                  </p>
                </div>
                <ShoppingCart className="w-8 h-8 text-blue-500" />
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <div className="flex justify-between items-start">
                <div>
                  <p className="text-gray-600 text-sm font-medium mb-2">
                    Delivered
                  </p>
                  <p className="text-3xl font-bold">
                    {orders.filter((o) => o.status === 'DELIVERED').length}
                  </p>
                </div>
                <Truck className="w-8 h-8 text-green-500" />
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <div className="flex justify-between items-start">
                <div>
                  <p className="text-gray-600 text-sm font-medium mb-2">
                    Total Spent
                  </p>
                  <p className="text-3xl font-bold">
                    $
                    {orders
                      .reduce((sum, o) => sum + o.totalPrice, 0)
                      .toFixed(2)}
                  </p>
                </div>
                <ShoppingCart className="w-8 h-8 text-purple-500" />
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <Link to={ROUTES.BUYER_PROFILE} className="block">
                <div className="flex justify-between items-start">
                  <div>
                    <p className="text-gray-600 text-sm font-medium mb-2">
                      Profile
                    </p>
                    <p className="text-lg font-bold">View Profile</p>
                  </div>
                  <User className="w-8 h-8 text-indigo-500" />
                </div>
              </Link>
            </div>
          </div>

          {/* Recent Orders */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="lg:col-span-2 bg-white rounded-lg shadow p-6">
              <h3 className="text-2xl font-bold mb-6">Recent Orders</h3>

              {orders.length === 0 ? (
                <div className="text-center py-12">
                  <p className="text-gray-600 mb-4">No orders yet</p>
                  <Link to={ROUTES.PRODUCTS}>
                    <Button className="bg-indigo-600 hover:bg-indigo-700">
                      Start Shopping
                    </Button>
                  </Link>
                </div>
              ) : (
                <div className="space-y-4">
                  {orders.slice(0, 5).map((order) => (
                    <Link
                      key={order.id}
                      to={ROUTES.BUYER_ORDER_DETAIL.replace(':id', order.id)}
                      className="block"
                    >
                      <div className="p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition">
                        <div className="flex justify-between items-start mb-2">
                          <h4 className="font-bold">
                            Order #{order.orderNumber}
                          </h4>
                          <span
                            className={`text-xs px-3 py-1 rounded-full font-semibold ${
                              order.status === 'DELIVERED'
                                ? 'bg-green-100 text-green-800'
                                : order.status === 'SHIPPED'
                                  ? 'bg-blue-100 text-blue-800'
                                  : order.status === 'CANCELLED'
                                    ? 'bg-red-100 text-red-800'
                                    : 'bg-yellow-100 text-yellow-800'
                            }`}
                          >
                            {order.status}
                          </span>
                        </div>
                        <div className="flex justify-between text-sm text-gray-600">
                          <span>
                            {new Date(order.createdAt).toLocaleDateString()}
                          </span>
                          <span className="font-bold text-indigo-600">
                            ${order.totalPrice}
                          </span>
                        </div>
                      </div>
                    </Link>
                  ))}
                </div>
              )}
            </div>

            {/* Quick Actions */}
            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-xl font-bold mb-4">Quick Actions</h3>
              <div className="space-y-3">
                <Link to={ROUTES.PRODUCTS} className="block">
                  <Button className="w-full bg-indigo-600 hover:bg-indigo-700 justify-start">
                    <ShoppingCart className="w-5 h-5 mr-2" /> Continue Shopping
                  </Button>
                </Link>
                <Link to={ROUTES.BUYER_ORDERS} className="block">
                  <Button variant="outline" className="w-full justify-start">
                    <Truck className="w-5 h-5 mr-2" /> View All Orders
                  </Button>
                </Link>
                <Link to={ROUTES.BUYER_WISHLIST} className="block">
                  <Button variant="outline" className="w-full justify-start">
                    <Heart className="w-5 h-5 mr-2" /> Wishlist
                  </Button>
                </Link>
                <Link to={ROUTES.BUYER_CART} className="block">
                  <Button variant="outline" className="w-full justify-start">
                    <ShoppingCart className="w-5 h-5 mr-2" /> Shopping Cart
                  </Button>
                </Link>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default BuyerDashboard;
