import React, { useEffect, useState } from 'react';
import { BarChart3, Download } from 'lucide-react';
import { adminAPI } from '../../services/apiService';
import { Button } from '../../components/ui/button';

const AdminReports: React.FC = () => {
  const [reportData, setReportData] = useState<any>(null);
  const [reportType, setReportType] = useState('sales');
  const [dateRange, setDateRange] = useState('monthly');

  useEffect(() => {
    loadReports();
  }, [reportType, dateRange]);

  const loadReports = async () => {
    try {
      const response = await adminAPI.getReportsData(reportType, '', '');
      setReportData(response.data);
    } catch (error) {
      console.error('Failed to load reports:', error);
    }
  };

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8">Reports & Analytics</h1>

      <div className="mb-6 flex gap-4 flex-wrap">
        <select
          value={reportType}
          onChange={(e) => setReportType(e.target.value)}
          className="px-4 py-2 border rounded-lg"
          title="Select report type"
        >
          <option value="sales">Sales</option>
          <option value="users">Users</option>
          <option value="products">Products</option>
          <option value="revenue">Revenue</option>
        </select>

        <select
          value={dateRange}
          onChange={(e) => setDateRange(e.target.value)}
          className="px-4 py-2 border rounded-lg"
          title="Select date range"
        >
          <option value="daily">Daily</option>
          <option value="weekly">Weekly</option>
          <option value="monthly">Monthly</option>
          <option value="yearly">Yearly</option>
        </select>

        <Button className="bg-green-600 hover:bg-green-700 flex items-center gap-2">
          <Download className="w-4 h-4" />
          Export
        </Button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-xl font-bold mb-6">Chart</h3>
          <div className="h-80 bg-gradient-to-br from-blue-50 to-blue-100 rounded-lg flex items-center justify-center">
            <div className="text-center">
              <BarChart3 className="w-16 h-16 text-gray-400 mx-auto mb-4" />
              <p className="text-gray-600">Chart will be displayed here</p>
            </div>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-xl font-bold mb-6">Summary</h3>
          <div className="space-y-4">
            <div className="flex justify-between items-center p-4 bg-gradient-to-r from-blue-50 to-blue-100 rounded-lg">
              <span className="font-semibold">Total Revenue</span>
              <span className="text-2xl font-bold text-blue-600">
                ${reportData?.totalRevenue || 0}
              </span>
            </div>
            <div className="flex justify-between items-center p-4 bg-gradient-to-r from-green-50 to-green-100 rounded-lg">
              <span className="font-semibold">Total Orders</span>
              <span className="text-2xl font-bold text-green-600">
                {reportData?.totalOrders || 0}
              </span>
            </div>
            <div className="flex justify-between items-center p-4 bg-gradient-to-r from-purple-50 to-purple-100 rounded-lg">
              <span className="font-semibold">Avg Order Value</span>
              <span className="text-2xl font-bold text-purple-600">
                ${reportData?.avgOrderValue || 0}
              </span>
            </div>
            <div className="flex justify-between items-center p-4 bg-gradient-to-r from-yellow-50 to-yellow-100 rounded-lg">
              <span className="font-semibold">Growth Rate</span>
              <span className="text-2xl font-bold text-yellow-600">
                {reportData?.growthRate || 0}%
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminReports;
