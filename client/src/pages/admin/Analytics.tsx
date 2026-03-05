import { useState, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import axios from 'axios';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

interface SalesData {
  totalRevenue: number;
  totalOrders: number;
  averageOrderValue: number;
}

interface PaymentData {
  totalPayments: number;
  paymentMethods: Record<string, number>;
  successfulPayments: number;
  failedPayments: number;
  successRate: number;
}

interface ReturnData {
  totalReturns: number;
  totalRefunds: number;
  returnReasons: Record<string, number>;
  returnStatus: Record<string, number>;
}

interface CustomerData {
  totalCustomers: number;
  averageOrdersPerCustomer: number;
  averageSpendPerCustomer: number;
}

export default function Analytics() {
  const [sales, setSales] = useState<SalesData | null>(null);
  const [payments, setPayments] = useState<PaymentData | null>(null);
  const [returns, setReturns] = useState<ReturnData | null>(null);
  const [customers, setCustomers] = useState<CustomerData | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchAnalytics();
  }, []);

  const fetchAnalytics = async () => {
    setLoading(true);
    try {
      const startDate = new Date(new Date().getFullYear(), 0, 1)
        .toISOString()
        .split('T')[0];
      const endDate = new Date().toISOString().split('T')[0];

      const [salesRes, paymentRes, returnRes, customerRes] = await Promise.all([
        axios.get(`${API_BASE_URL}/analytics/sales`, {
          params: { startDate, endDate },
        }),
        axios.get(`${API_BASE_URL}/analytics/payments`),
        axios.get(`${API_BASE_URL}/analytics/returns`),
        axios.get(`${API_BASE_URL}/analytics/customers`),
      ]);

      setSales(salesRes.data.data || {});
      setPayments(paymentRes.data.data || {});
      setReturns(returnRes.data.data || {});
      setCustomers(customerRes.data.data || {});
    } catch (error) {
      console.error('Error fetching analytics:', error);
      alert('Failed to load analytics data');
    }
    setLoading(false);
  };

  if (loading)
    return <div className="text-center py-8">Loading analytics...</div>;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Analytics Dashboard</h1>
        <p className="text-gray-600">Monitor your business performance</p>
      </div>

      {/* Key Metrics */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium">Total Revenue</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">
              ₹{sales?.totalRevenue.toLocaleString('en-IN')}
            </div>
            <p className="text-xs text-gray-600">Current Year</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium">Total Orders</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{sales?.totalOrders}</div>
            <p className="text-xs text-gray-600">Current Year</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium">
              Avg Order Value
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">
              ₹
              {sales?.averageOrderValue.toLocaleString('en-IN', {
                maximumFractionDigits: 0,
              })}
            </div>
            <p className="text-xs text-gray-600">Per Order</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium">
              Total Customers
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">
              {customers?.totalCustomers}
            </div>
            <p className="text-xs text-gray-600">Unique Users</p>
          </CardContent>
        </Card>
      </div>

      {/* Payment Analytics */}
      <Card>
        <CardHeader>
          <CardTitle>Payment Analytics</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <div>
              <p className="text-sm text-gray-600">Successful Payments</p>
              <p className="text-2xl font-bold text-green-600">
                {payments?.successfulPayments}
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Failed Payments</p>
              <p className="text-2xl font-bold text-red-600">
                {payments?.failedPayments}
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Success Rate</p>
              <p className="text-2xl font-bold text-blue-600">
                {payments?.successRate.toFixed(2)}%
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Total Payments</p>
              <p className="text-2xl font-bold">
                ₹
                {payments?.totalPayments.toLocaleString('en-IN', {
                  maximumFractionDigits: 0,
                })}
              </p>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Returns & Refunds */}
      <Card>
        <CardHeader>
          <CardTitle>Returns & Refunds</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <div>
              <p className="text-sm text-gray-600">Total Returns</p>
              <p className="text-2xl font-bold">{returns?.totalReturns}</p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Total Refunds</p>
              <p className="text-2xl font-bold">
                ₹
                {returns?.totalRefunds.toLocaleString('en-IN', {
                  maximumFractionDigits: 0,
                })}
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Return Rate</p>
              <p className="text-2xl font-bold">
                {sales
                  ? (
                      ((returns?.totalReturns as any) / sales.totalOrders) *
                      100
                    ).toFixed(2)
                  : 0}
                %
              </p>
            </div>
          </div>

          {returns?.returnReasons && (
            <div className="mt-4">
              <p className="font-semibold mb-2">Return Reasons</p>
              <div className="space-y-1">
                {Object.entries(returns.returnReasons).map(
                  ([reason, count]) => (
                    <div key={reason} className="flex justify-between text-sm">
                      <span>{reason}</span>
                      <span className="font-medium">{count}</span>
                    </div>
                  ),
                )}
              </div>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Customer Analytics */}
      <Card>
        <CardHeader>
          <CardTitle>Customer Insights</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <p className="text-sm text-gray-600">Total Customers</p>
              <p className="text-2xl font-bold">{customers?.totalCustomers}</p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Avg Orders Per Customer</p>
              <p className="text-2xl font-bold">
                {customers?.averageOrdersPerCustomer.toFixed(2)}
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Avg Spend Per Customer</p>
              <p className="text-2xl font-bold">
                ₹
                {customers?.averageSpendPerCustomer.toLocaleString('en-IN', {
                  maximumFractionDigits: 0,
                })}
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
