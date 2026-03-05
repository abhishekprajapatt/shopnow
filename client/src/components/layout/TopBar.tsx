import React from 'react';
import { Menu, Bell } from 'lucide-react';
import { useUserStore } from '../../store/userStore';

interface TopBarProps {
  onMenuClick: () => void;
}

const TopBar: React.FC<TopBarProps> = ({ onMenuClick }) => {
  const { user } = useUserStore();

  return (
    <div className="bg-white shadow sticky top-0 z-40">
      <div className="flex justify-between items-center h-16 px-6">
        <button
          onClick={onMenuClick}
          className="md:hidden text-gray-600"
          title="Toggle menu"
        >
          <Menu className="w-6 h-6" />
        </button>

        <div className="flex-1" />

        <div className="flex items-center space-x-6">
          <button
            className="relative text-gray-600 hover:text-gray-900"
            title="Notifications"
          >
            <Bell className="w-6 h-6" />
            <span className="absolute top-0 right-0 w-2 h-2 bg-red-500 rounded-full" />
          </button>

          <div className="flex items-center space-x-3 text-sm">
            <div className="w-8 h-8 rounded-full bg-gradient-to-br from-indigo-400 to-blue-500 flex items-center justify-center text-white font-bold">
              {user?.firstName?.[0]?.toUpperCase()}
            </div>
            <div>
              <p className="font-semibold text-gray-900">
                {user?.firstName} {user?.lastName}
              </p>
              <p className="text-xs text-gray-500">{user?.role}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TopBar;
