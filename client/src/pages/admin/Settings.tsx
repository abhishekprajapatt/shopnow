import React, { useState } from 'react';
import { Settings, Save, AlertCircle } from 'lucide-react';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';

const AdminSettings: React.FC = () => {
  const [settings, setSettings] = useState({
    siteName: 'ShopNow',
    supportEmail: 'support@shopnow.com',
    supportPhone: '+1-800-SHOPNOW',
    maxFileSize: 5,
    taxRate: 10,
    shippingCost: 5,
    maintenanceMode: false,
  });

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>,
  ) => {
    const { name, value, type } = e.target as HTMLInputElement;
    setSettings((prev) => ({
      ...prev,
      [name]:
        type === 'checkbox' ? (e.target as HTMLInputElement).checked : value,
    }));
  };

  const handleSave = () => {
    console.log('Saving settings:', settings);
  };

  return (
    <div>
      <h1 className="text-4xl font-bold mb-8 flex items-center gap-3">
        <Settings className="w-8 h-8" />
        Admin Settings
      </h1>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Settings */}
        <div className="lg:col-span-2 space-y-6">
          {/* General Settings */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-xl font-bold mb-6">General Settings</h3>
            <div className="space-y-4">
              <div>
                <Label htmlFor="siteName">Site Name</Label>
                <Input
                  id="siteName"
                  name="siteName"
                  value={settings.siteName}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>

              <div>
                <Label htmlFor="supportEmail">Support Email</Label>
                <Input
                  id="supportEmail"
                  name="supportEmail"
                  type="email"
                  value={settings.supportEmail}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>

              <div>
                <Label htmlFor="supportPhone">Support Phone</Label>
                <Input
                  id="supportPhone"
                  name="supportPhone"
                  value={settings.supportPhone}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>
            </div>
          </div>

          {/* Business Settings */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-xl font-bold mb-6">Business Settings</h3>
            <div className="space-y-4">
              <div>
                <Label htmlFor="taxRate">Tax Rate (%)</Label>
                <Input
                  id="taxRate"
                  name="taxRate"
                  type="number"
                  value={settings.taxRate}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>

              <div>
                <Label htmlFor="shippingCost">Default Shipping Cost ($)</Label>
                <Input
                  id="shippingCost"
                  name="shippingCost"
                  type="number"
                  value={settings.shippingCost}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>

              <div>
                <Label htmlFor="maxFileSize">Max File Upload Size (MB)</Label>
                <Input
                  id="maxFileSize"
                  name="maxFileSize"
                  type="number"
                  value={settings.maxFileSize}
                  onChange={handleChange}
                  className="mt-2"
                />
              </div>
            </div>
          </div>

          {/* System Settings */}
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-xl font-bold mb-6">System Settings</h3>
            <div className="space-y-4">
              <div className="flex items-center justify-between p-4 bg-yellow-50 rounded-lg">
                <div className="flex items-center gap-3">
                  <AlertCircle className="w-5 h-5 text-yellow-600" />
                  <div>
                    <p className="font-semibold">Maintenance Mode</p>
                    <p className="text-sm text-gray-600">
                      Site will be unavailable for users
                    </p>
                  </div>
                </div>
                <input
                  type="checkbox"
                  name="maintenanceMode"
                  checked={settings.maintenanceMode}
                  onChange={handleChange}
                  className="w-5 h-5"
                  title="Enable or disable maintenance mode"
                />
              </div>
            </div>
          </div>

          <Button
            onClick={handleSave}
            className="w-full bg-green-600 hover:bg-green-700 flex items-center justify-center gap-2"
          >
            <Save className="w-5 h-5" />
            Save Settings
          </Button>
        </div>

        {/* Quick Info */}
        <div className="space-y-6">
          <div className="bg-blue-50 rounded-lg p-6 border border-blue-200">
            <h4 className="font-bold mb-2">System Status</h4>
            <div className="space-y-2 text-sm">
              <p>✓ Database: Connected</p>
              <p>✓ API: Running</p>
              <p>✓ Storage: 78% used</p>
              <p>✓ Cache: Active</p>
            </div>
          </div>

          <div className="bg-green-50 rounded-lg p-6 border border-green-200">
            <h4 className="font-bold mb-2">Performance</h4>
            <div className="space-y-2 text-sm">
              <p>Uptime: 99.9%</p>
              <p>Response Time: 145ms</p>
              <p>Active Users: 1,234</p>
              <p>Requests/min: 450</p>
            </div>
          </div>

          <div className="bg-purple-50 rounded-lg p-6 border border-purple-200">
            <h4 className="font-bold mb-2">Version Info</h4>
            <div className="space-y-2 text-sm">
              <p>App Version: 1.0.0</p>
              <p>API Version: v1</p>
              <p>Database: v8.0</p>
              <p>Last Update: Today</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminSettings;
