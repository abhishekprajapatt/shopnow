import React, { useState, useEffect } from 'react';
import { FiSave, FiX } from 'react-icons/fi';

interface FormData {
  email: string;
  password?: string;
  firstName: string;
  lastName: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  role: 'CUSTOMER' | 'ADMIN' | 'WAREHOUSE_MANAGER' | 'DRIVER';
}

interface UserFormProps {
  user?: FormData;
  onSubmit: (formData: FormData) => void;
  onCancel: () => void;
}

const UserForm: React.FC<UserFormProps> = ({ user, onSubmit, onCancel }) => {
  const [formData, setFormData] = useState<FormData>({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: '',
    address: '',
    city: '',
    state: '',
    zipCode: '',
    country: '',
    role: 'CUSTOMER',
  });

  useEffect(() => {
    if (user) {
      setFormData(user);
    }
  }, [user]);

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>,
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <form
      className="bg-white rounded-lg p-8 max-w-2xl mx-auto shadow"
      onSubmit={handleSubmit}
    >
      <h2 className="text-2xl font-bold text-gray-800 mb-6">
        {user ? 'Edit User' : 'Create New User'}
      </h2>

      <div className="mb-5">
        <label className="block text-gray-700 font-bold mb-2">Email *</label>
        <input
          type="email"
          name="email"
          value={formData.email}
          onChange={handleChange}
          required
          className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
          title="User email address"
        />
      </div>

      {!user && (
        <div className="mb-5">
          <label className="block text-gray-700 font-bold mb-2">
            Password *
          </label>
          <input
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="User password"
          />
        </div>
      )}

      <div className="grid grid-cols-2 gap-5 mb-5">
        <div>
          <label className="block text-gray-700 font-bold mb-2">
            First Name *
          </label>
          <input
            type="text"
            name="firstName"
            value={formData.firstName}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="First name"
          />
        </div>

        <div>
          <label className="block text-gray-700 font-bold mb-2">
            Last Name *
          </label>
          <input
            type="text"
            name="lastName"
            value={formData.lastName}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="Last name"
          />
        </div>
      </div>

      <div className="mb-5">
        <label className="block text-gray-700 font-bold mb-2">Phone *</label>
        <input
          type="tel"
          name="phone"
          value={formData.phone}
          onChange={handleChange}
          required
          className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
          title="Phone number"
        />
      </div>

      <div className="mb-5">
        <label className="block text-gray-700 font-bold mb-2">Address *</label>
        <input
          type="text"
          name="address"
          value={formData.address}
          onChange={handleChange}
          required
          className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
          title="Street address"
        />
      </div>

      <div className="grid grid-cols-3 gap-5 mb-5">
        <div>
          <label className="block text-gray-700 font-bold mb-2">City *</label>
          <input
            type="text"
            name="city"
            value={formData.city}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="City"
          />
        </div>

        <div>
          <label className="block text-gray-700 font-bold mb-2">State *</label>
          <input
            type="text"
            name="state"
            value={formData.state}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="State"
          />
        </div>

        <div>
          <label className="block text-gray-700 font-bold mb-2">
            ZIP Code *
          </label>
          <input
            type="text"
            name="zipCode"
            value={formData.zipCode}
            onChange={handleChange}
            required
            className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
            title="ZIP code"
          />
        </div>
      </div>

      <div className="mb-5">
        <label className="block text-gray-700 font-bold mb-2">Country *</label>
        <input
          type="text"
          name="country"
          value={formData.country}
          onChange={handleChange}
          required
          className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
          title="Country"
        />
      </div>

      <div className="mb-6">
        <label className="block text-gray-700 font-bold mb-2">Role *</label>
        <select
          name="role"
          value={formData.role}
          onChange={handleChange}
          required
          className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-200"
          title="User role"
        >
          <option value="CUSTOMER">Customer</option>
          <option value="ADMIN">Admin</option>
          <option value="WAREHOUSE_MANAGER">Warehouse Manager</option>
          <option value="DRIVER">Driver</option>
        </select>
      </div>

      <div className="flex gap-4">
        <button
          type="submit"
          className="flex-1 bg-green-500 hover:bg-green-600 text-white px-6 py-3 rounded font-bold flex items-center justify-center gap-2 transition"
        >
          <FiSave /> {user ? 'Update User' : 'Create User'}
        </button>
        <button
          type="button"
          className="flex-1 bg-red-500 hover:bg-red-600 text-white px-6 py-3 rounded font-bold flex items-center justify-center gap-2 transition"
          onClick={onCancel}
        >
          <FiX /> Cancel
        </button>
      </div>
    </form>
  );
};

export default UserForm;
