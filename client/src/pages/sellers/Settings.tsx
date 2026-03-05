import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { sellerAPI } from '../../services/apiService';
import { toast } from 'sonner';
import { Save, Store } from 'lucide-react';

const sellerSettingsSchema = z.object({
  storeName: z.string().min(3, 'Store name must be at least 3 characters'),
  description: z.string().min(10, 'Description must be at least 10 characters'),
  email: z.string().email('Invalid email'),
  phone: z.string().min(10, 'Phone must be at least 10 digits'),
  address: z.string().min(5, 'Address is required'),
  city: z.string().min(2, 'City is required'),
  state: z.string().min(2, 'State is required'),
  zipCode: z.string().min(5, 'Zip code is required'),
  bankAccount: z.string().min(10, 'Bank account is required'),
  ifscCode: z.string().min(4, 'IFSC code is required'),
  upiId: z.string().optional(),
});

type SellerSettingsForm = z.infer<typeof sellerSettingsSchema>;

const SellerSettings: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);
  const [storeInfo, setStoreInfo] = useState<any>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<SellerSettingsForm>({
    resolver: zodResolver(sellerSettingsSchema),
  });

  useEffect(() => {
    loadSellerSettings();
  }, []);

  const loadSellerSettings = async () => {
    try {
      const response = await sellerAPI.getSellerProfile();
      setStoreInfo(response.data);
      reset(response.data);
    } catch (error) {
      console.error('Failed to load settings:', error);
      toast.error('Failed to load settings');
    }
  };

  const onSubmit = async (data: SellerSettingsForm) => {
    setIsLoading(true);
    try {
      await sellerAPI.updateStore(data);
      toast.success('Settings updated successfully');
    } catch (error) {
      console.error('Failed to update settings:', error);
      toast.error('Failed to update settings');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-4xl font-bold mb-2">Store Settings</h1>
        <p className="text-gray-600">
          Manage your store information and payment settings
        </p>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
        {/* Store Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex items-center gap-3 mb-6 pb-6 border-b">
            <Store className="w-6 h-6 text-indigo-600" />
            <h2 className="text-2xl font-bold">Store Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <Label htmlFor="storeName">Store Name</Label>
              <Input
                id="storeName"
                placeholder="Your store name"
                {...register('storeName')}
                className="mt-2"
              />
              {errors.storeName && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.storeName.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="email">Email</Label>
              <Input
                id="email"
                type="email"
                placeholder="Store email"
                {...register('email')}
                className="mt-2"
              />
              {errors.email && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.email.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="phone">Phone</Label>
              <Input
                id="phone"
                placeholder="Contact phone"
                {...register('phone')}
                className="mt-2"
              />
              {errors.phone && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.phone.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="upiId">UPI ID (Optional)</Label>
              <Input
                id="upiId"
                placeholder="your.upi@bank"
                {...register('upiId')}
                className="mt-2"
              />
            </div>

            <div className="md:col-span-2">
              <Label htmlFor="description">Store Description</Label>
              <textarea
                id="description"
                placeholder="Tell customers about your store"
                {...register('description')}
                className="w-full p-3 border rounded-lg mt-2 font-sans"
                rows={4}
              />
              {errors.description && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.description.message}
                </p>
              )}
            </div>
          </div>
        </div>

        {/* Address Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-2xl font-bold mb-6 pb-6 border-b">Address</h2>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="md:col-span-2">
              <Label htmlFor="address">Street Address</Label>
              <Input
                id="address"
                placeholder="123 Main Street"
                {...register('address')}
                className="mt-2"
              />
              {errors.address && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.address.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="city">City</Label>
              <Input
                id="city"
                placeholder="City"
                {...register('city')}
                className="mt-2"
              />
              {errors.city && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.city.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="state">State</Label>
              <Input
                id="state"
                placeholder="State"
                {...register('state')}
                className="mt-2"
              />
              {errors.state && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.state.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="zipCode">Zip Code</Label>
              <Input
                id="zipCode"
                placeholder="12345"
                {...register('zipCode')}
                className="mt-2"
              />
              {errors.zipCode && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.zipCode.message}
                </p>
              )}
            </div>
          </div>
        </div>

        {/* Payment Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-2xl font-bold mb-6 pb-6 border-b">
            Payment Settings
          </h2>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <Label htmlFor="bankAccount">Bank Account</Label>
              <Input
                id="bankAccount"
                placeholder="Account number"
                {...register('bankAccount')}
                className="mt-2"
              />
              {errors.bankAccount && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.bankAccount.message}
                </p>
              )}
            </div>

            <div>
              <Label htmlFor="ifscCode">IFSC Code</Label>
              <Input
                id="ifscCode"
                placeholder="IFSC code"
                {...register('ifscCode')}
                className="mt-2"
              />
              {errors.ifscCode && (
                <p className="text-red-600 text-sm mt-1">
                  {errors.ifscCode.message}
                </p>
              )}
            </div>
          </div>

          <div className="mt-6 p-4 bg-blue-50 rounded-lg border border-blue-200">
            <p className="text-sm text-blue-900">
              💡 Your payment information is encrypted and secure. We never
              share your details with third parties.
            </p>
          </div>
        </div>

        {/* Submit Button */}
        <div className="flex gap-4">
          <Button type="submit" disabled={isLoading} className="flex gap-2">
            <Save className="w-4 h-4" />
            {isLoading ? 'Saving...' : 'Save Changes'}
          </Button>
          <Button type="button" variant="outline" onClick={() => reset()}>
            Cancel
          </Button>
        </div>
      </form>

      {/* Store Statistics */}
      <div className="bg-white rounded-lg shadow p-6">
        <h2 className="text-2xl font-bold mb-6">Store Statistics</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="p-4 bg-gradient-to-br from-blue-50 to-blue-100 rounded-lg">
            <p className="text-gray-600 text-sm font-medium">Store Created</p>
            <p className="text-2xl font-bold text-blue-600">
              {storeInfo?.createdAt
                ? new Date(storeInfo.createdAt).toLocaleDateString()
                : 'N/A'}
            </p>
          </div>

          <div className="p-4 bg-gradient-to-br from-green-50 to-green-100 rounded-lg">
            <p className="text-gray-600 text-sm font-medium">Total Products</p>
            <p className="text-2xl font-bold text-green-600">
              {storeInfo?.productsCount || 0}
            </p>
          </div>

          <div className="p-4 bg-gradient-to-br from-purple-50 to-purple-100 rounded-lg">
            <p className="text-gray-600 text-sm font-medium">Store Rating</p>
            <p className="text-2xl font-bold text-purple-600">
              ⭐ {storeInfo?.rating || 5.0}/5.0
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SellerSettings;
