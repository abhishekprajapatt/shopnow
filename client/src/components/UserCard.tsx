import React from 'react';
import { FiEdit2, FiTrash2 } from 'react-icons/fi';

interface UserCardProps {
  user: {
    firstName: string;
    lastName: string;
    role: string;
    email: string;
    phone: string;
    address: string;
    city: string;
    state: string;
    zipCode: string;
    country: string;
    active: boolean;
  };
  onEdit: () => void;
  onDelete: () => void;
}

const UserCard: React.FC<UserCardProps> = ({ user, onEdit, onDelete }) => {
  return (
    <div className="border border-gray-200 rounded-lg p-5 m-2 bg-white shadow hover:shadow-lg hover:-translate-y-1 transition">
      <div className="flex justify-between items-center border-b-2 border-gray-100 pb-2 mb-2">
        <h3 className="text-lg font-bold text-gray-800 m-0">
          {user.firstName} {user.lastName}
        </h3>
        <span className="bg-green-500 text-white px-3 py-1 rounded-full text-xs font-bold">
          {user.role}
        </span>
      </div>
      <div className="text-sm text-gray-700 leading-relaxed">
        <p className="my-2">
          <strong>Email:</strong> {user.email}
        </p>
        <p className="my-2">
          <strong>Phone:</strong> {user.phone}
        </p>
        <p className="my-2">
          <strong>Address:</strong> {user.address}
        </p>
        <p className="my-2">
          <strong>City:</strong> {user.city}, {user.state} {user.zipCode}
        </p>
        <p className="my-2">
          <strong>Country:</strong> {user.country}
        </p>
        <p className="my-2">
          <strong>Status:</strong> {user.active ? 'Active' : 'Inactive'}
        </p>
      </div>
      <div className="flex gap-2 mt-4 pt-4 border-t border-gray-100">
        <button
          onClick={onEdit}
          className="flex-1 bg-blue-500 hover:bg-blue-600 text-white py-2 px-4 rounded font-bold transition flex items-center justify-center gap-2"
        >
          <FiEdit2 /> Edit
        </button>
        <button
          onClick={onDelete}
          className="flex-1 bg-red-500 hover:bg-red-700 text-white py-2 px-4 rounded font-bold transition flex items-center justify-center gap-2"
        >
          <FiTrash2 /> Delete
        </button>
      </div>
    </div>
  );
};

export default UserCard;
