import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '../../components/ui/button';
import { Input } from '../../components/ui/input';
import { Label } from '../../components/ui/label';
import { useUserStore } from '../../store/userStore';
import { userAPI } from '../../services/apiService';
import { toast } from 'sonner';
import { Plus, Trash2, Edit2, MapPin, User } from 'lucide-react';

const profileSchema = z.object({
  firstName: z.string().min(2, 'First name required'),
  lastName: z.string().min(2, 'Last name required'),
  email: z.string().email('Invalid email'),
  phone: z.string().min(10, 'Phone must be at least 10 digits'),
});

const addressSchema = z.object({
  street: z.string().min(5, 'Street address required'),
  city: z.string().min(2, 'City required'),
  state: z.string().min(2, 'State required'),
  zipCode: z.string().min(5, 'Zip code required'),
  label: z.string().min(3, 'Address label required (Home, Office, etc)'),
  isDefault: z.boolean(),
});

type ProfileForm = z.infer<typeof profileSchema>;
type AddressForm = z.infer<typeof addressSchema>;

const BuyerProfile: React.FC = () => {
  const user = useUserStore((state) => state.user);
  const updateUser = useUserStore((state) => state.updateUser);
  const [isEditing, setIsEditing] = useState(false);
  const [addresses, setAddresses] = useState<any[]>([]);
  const [showAddAddressForm, setShowAddAddressForm] = useState(false);
  const [editingAddressId, setEditingAddressId] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const profileForm = useForm<ProfileForm>({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      firstName: user?.firstName || '',
      lastName: user?.lastName || '',
      email: user?.email || '',
      phone: user?.phone || '',
    },
  });

  const addressForm = useForm<AddressForm>({
    resolver: zodResolver(addressSchema),
    defaultValues: {
      street: '',
      city: '',
      state: '',
      zipCode: '',
      label: '',
      isDefault: false,
    },
  });

  useEffect(() => {
    loadAddresses();
  }, []);

  const loadAddresses = async () => {
    try {
      const response = await (userAPI as any).getUserAddresses();
      setAddresses(response.data);
    } catch (error) {
      console.error('Failed to load addresses:', error);
    }
  };

  const onProfileSubmit = async (data: ProfileForm) => {
    setIsLoading(true);
    try {
      await userAPI.updateProfile(data);
      updateUser({ ...user, ...data });
      setIsEditing(false);
      toast.success('Profile updated successfully');
    } catch (error) {
      console.error('Failed to update profile:', error);
      toast.error('Failed to update profile');
    } finally {
      setIsLoading(false);
    }
  };

  const onAddressSubmit = async (data: AddressForm) => {
    setIsLoading(true);
    try {
      if (editingAddressId) {
        await (userAPI as any).updateAddress(editingAddressId, data);
        toast.success('Address updated successfully');
      } else {
        await (userAPI as any).addAddress(data);
        toast.success('Address added successfully');
      }
      loadAddresses();
      addressForm.reset();
      setShowAddAddressForm(false);
      setEditingAddressId(null);
    } catch (error) {
      console.error('Failed to save address:', error);
      toast.error('Failed to save address');
    } finally {
      setIsLoading(false);
    }
  };

  const deleteAddress = async (addressId: string) => {
    if (!window.confirm('Are you sure you want to delete this address?'))
      return;

    try {
      await (userAPI as any).deleteAddress(addressId);
      setAddresses(addresses.filter((a) => a.id !== addressId));
      toast.success('Address deleted successfully');
    } catch (error) {
      console.error('Failed to delete address:', error);
      toast.error('Failed to delete address');
    }
  };

  const setDefaultAddress = async (addressId: string) => {
    try {
      await (userAPI as any).setDefaultAddress(addressId);
      loadAddresses();
      toast.success('Default address updated');
    } catch (error) {
      console.error('Failed to set default address:', error);
      toast.error('Failed to set default address');
    }
  };

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-4xl font-bold mb-2">My Profile</h1>
        <p className="text-gray-600">
          Manage your personal information and addresses
        </p>
      </div>

      {/* Profile Information */}
      <div className="bg-white rounded-lg shadow p-6">
        <div className="flex items-center justify-between mb-6 pb-6 border-b">
          <div className="flex items-center gap-3">
            <User className="w-6 h-6 text-indigo-600" />
            <h2 className="text-2xl font-bold">Personal Information</h2>
          </div>
          {!isEditing && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsEditing(true)}
              className="flex gap-2"
            >
              <Edit2 className="w-4 h-4" />
              Edit Profile
            </Button>
          )}
        </div>

        {isEditing ? (
          <form
            onSubmit={profileForm.handleSubmit(onProfileSubmit)}
            className="space-y-4"
          >
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <Label htmlFor="firstName">First Name</Label>
                <Input
                  id="firstName"
                  placeholder="First name"
                  {...profileForm.register('firstName')}
                  className="mt-2"
                />
                {profileForm.formState.errors.firstName && (
                  <p className="text-red-600 text-sm mt-1">
                    {profileForm.formState.errors.firstName.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="lastName">Last Name</Label>
                <Input
                  id="lastName"
                  placeholder="Last name"
                  {...profileForm.register('lastName')}
                  className="mt-2"
                />
                {profileForm.formState.errors.lastName && (
                  <p className="text-red-600 text-sm mt-1">
                    {profileForm.formState.errors.lastName.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="email">Email</Label>
                <Input
                  id="email"
                  type="email"
                  placeholder="Email"
                  {...profileForm.register('email')}
                  className="mt-2"
                />
                {profileForm.formState.errors.email && (
                  <p className="text-red-600 text-sm mt-1">
                    {profileForm.formState.errors.email.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="phone">Phone</Label>
                <Input
                  id="phone"
                  placeholder="Phone number"
                  {...profileForm.register('phone')}
                  className="mt-2"
                />
                {profileForm.formState.errors.phone && (
                  <p className="text-red-600 text-sm mt-1">
                    {profileForm.formState.errors.phone.message}
                  </p>
                )}
              </div>
            </div>

            <div className="flex gap-4 pt-4">
              <Button type="submit" disabled={isLoading}>
                {isLoading ? 'Saving...' : 'Save Changes'}
              </Button>
              <Button
                type="button"
                variant="outline"
                onClick={() => setIsEditing(false)}
              >
                Cancel
              </Button>
            </div>
          </form>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <p className="text-gray-600 text-sm font-medium">First Name</p>
              <p className="text-lg font-semibold">{user?.firstName}</p>
            </div>
            <div>
              <p className="text-gray-600 text-sm font-medium">Last Name</p>
              <p className="text-lg font-semibold">{user?.lastName}</p>
            </div>
            <div>
              <p className="text-gray-600 text-sm font-medium">Email</p>
              <p className="text-lg font-semibold">{user?.email}</p>
            </div>
            <div>
              <p className="text-gray-600 text-sm font-medium">Phone</p>
              <p className="text-lg font-semibold">{user?.phone}</p>
            </div>
          </div>
        )}
      </div>

      {/* Addresses */}
      <div className="bg-white rounded-lg shadow p-6">
        <div className="flex items-center justify-between mb-6 pb-6 border-b">
          <div className="flex items-center gap-3">
            <MapPin className="w-6 h-6 text-indigo-600" />
            <h2 className="text-2xl font-bold">Saved Addresses</h2>
          </div>
          {!showAddAddressForm && (
            <Button
              onClick={() => setShowAddAddressForm(true)}
              size="sm"
              className="flex gap-2"
            >
              <Plus className="w-4 h-4" />
              Add Address
            </Button>
          )}
        </div>

        {showAddAddressForm ? (
          <form
            onSubmit={addressForm.handleSubmit(onAddressSubmit)}
            className="space-y-4 mb-6 p-4 bg-gray-50 rounded-lg"
          >
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <Label htmlFor="label">Address Label</Label>
                <Input
                  id="label"
                  placeholder="e.g., Home, Office"
                  {...addressForm.register('label')}
                  className="mt-2"
                />
                {addressForm.formState.errors.label && (
                  <p className="text-red-600 text-sm mt-1">
                    {addressForm.formState.errors.label.message}
                  </p>
                )}
              </div>

              <div className="flex items-end">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    {...addressForm.register('isDefault')}
                    className="rounded"
                  />
                  <span className="text-sm">Set as default</span>
                </label>
              </div>

              <div className="md:col-span-2">
                <Label htmlFor="street">Street Address</Label>
                <Input
                  id="street"
                  placeholder="Street address"
                  {...addressForm.register('street')}
                  className="mt-2"
                />
                {addressForm.formState.errors.street && (
                  <p className="text-red-600 text-sm mt-1">
                    {addressForm.formState.errors.street.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="city">City</Label>
                <Input
                  id="city"
                  placeholder="City"
                  {...addressForm.register('city')}
                  className="mt-2"
                />
                {addressForm.formState.errors.city && (
                  <p className="text-red-600 text-sm mt-1">
                    {addressForm.formState.errors.city.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="state">State</Label>
                <Input
                  id="state"
                  placeholder="State"
                  {...addressForm.register('state')}
                  className="mt-2"
                />
                {addressForm.formState.errors.state && (
                  <p className="text-red-600 text-sm mt-1">
                    {addressForm.formState.errors.state.message}
                  </p>
                )}
              </div>

              <div>
                <Label htmlFor="zipCode">Zip Code</Label>
                <Input
                  id="zipCode"
                  placeholder="12345"
                  {...addressForm.register('zipCode')}
                  className="mt-2"
                />
                {addressForm.formState.errors.zipCode && (
                  <p className="text-red-600 text-sm mt-1">
                    {addressForm.formState.errors.zipCode.message}
                  </p>
                )}
              </div>
            </div>

            <div className="flex gap-4 pt-4">
              <Button type="submit" disabled={isLoading}>
                {isLoading ? 'Saving...' : 'Save Address'}
              </Button>
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setShowAddAddressForm(false);
                  setEditingAddressId(null);
                  addressForm.reset();
                }}
              >
                Cancel
              </Button>
            </div>
          </form>
        ) : null}

        {addresses.length > 0 ? (
          <div className="space-y-4">
            {addresses.map((address) => (
              <div
                key={address.id}
                className={`p-4 rounded-lg border-2 ${
                  address.isDefault
                    ? 'border-indigo-600 bg-indigo-50'
                    : 'border-gray-200'
                }`}
              >
                <div className="flex justify-between items-start mb-3">
                  <div>
                    <div className="flex items-center gap-2">
                      <h3 className="font-bold text-lg">{address.label}</h3>
                      {address.isDefault && (
                        <span className="px-2 py-1 bg-indigo-600 text-white text-xs rounded font-semibold">
                          Default
                        </span>
                      )}
                    </div>
                  </div>
                  <div className="flex gap-2">
                    <button
                      onClick={() => {
                        setEditingAddressId(address.id);
                        addressForm.reset(address);
                        setShowAddAddressForm(true);
                      }}
                      className="text-blue-600 hover:text-blue-800"
                      title="Edit address"
                    >
                      <Edit2 className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => deleteAddress(address.id)}
                      className="text-red-600 hover:text-red-800"
                      title="Delete address"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                <p className="text-gray-700">{address.street}</p>
                <p className="text-gray-700">
                  {address.city}, {address.state} {address.zipCode}
                </p>

                {!address.isDefault && (
                  <button
                    onClick={() => setDefaultAddress(address.id)}
                    className="mt-3 text-sm text-indigo-600 hover:text-indigo-800 font-semibold"
                  >
                    Set as default
                  </button>
                )}
              </div>
            ))}
          </div>
        ) : (
          <div className="text-center py-8">
            <MapPin className="w-12 h-12 text-gray-300 mx-auto mb-3" />
            <p className="text-gray-600">No addresses saved yet</p>
            <Button
              onClick={() => setShowAddAddressForm(true)}
              variant="outline"
              className="mt-4"
            >
              Add Your First Address
            </Button>
          </div>
        )}
      </div>
    </div>
  );
};

export default BuyerProfile;
