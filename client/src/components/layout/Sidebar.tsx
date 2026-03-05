import React from 'react';
import { Link } from 'react-router-dom';
import {
  LayoutDashboard,
  Package,
  ShoppingCart,
  TrendingUp,
  Users,
  Truck,
  BarChart3,
  Settings,
  LogOut,
} from 'lucide-react';
import { useUserStore } from '../../store/userStore';
import { USER_ROLES, ROUTES } from '../../config';

interface SidebarProps {
  isOpen: boolean;
}

const Sidebar: React.FC<SidebarProps> = ({ isOpen }) => {
  const { user, logout } = useUserStore();

  const getMenuItems = () => {
    switch (user?.role) {
      case USER_ROLES.ADMIN:
        return [
          {
            icon: LayoutDashboard,
            label: 'Dashboard',
            href: ROUTES.ADMIN_DASHBOARD,
          },
          { icon: Users, label: 'Users', href: ROUTES.ADMIN_USERS },
          { icon: ShoppingCart, label: 'Orders', href: ROUTES.ADMIN_ORDERS },
          { icon: Truck, label: 'Shipments', href: ROUTES.ADMIN_SHIPMENTS },
          { icon: BarChart3, label: 'Reports', href: ROUTES.ADMIN_REPORTS },
          { icon: Settings, label: 'Settings', href: ROUTES.ADMIN_SETTINGS },
        ];
      case USER_ROLES.SELLER:
        return [
          {
            icon: LayoutDashboard,
            label: 'Dashboard',
            href: ROUTES.SELLER_DASHBOARD,
          },
          { icon: Package, label: 'Products', href: ROUTES.SELLER_PRODUCTS },
          { icon: ShoppingCart, label: 'Orders', href: ROUTES.SELLER_ORDERS },
          {
            icon: TrendingUp,
            label: 'Analytics',
            href: ROUTES.SELLER_ANALYTICS,
          },
          { icon: Settings, label: 'Settings', href: ROUTES.SELLER_SETTINGS },
        ];
      case USER_ROLES.DELIVERY_PARTNER:
        return [
          {
            icon: LayoutDashboard,
            label: 'Dashboard',
            href: ROUTES.DELIVERY_DASHBOARD,
          },
          {
            icon: Truck,
            label: 'Assignments',
            href: ROUTES.DELIVERY_ASSIGNMENTS,
          },
          { icon: Package, label: 'History', href: ROUTES.DELIVERY_HISTORY },
          { icon: Settings, label: 'Profile', href: ROUTES.DELIVERY_PROFILE },
        ];
      case USER_ROLES.BUYER:
        return [
          {
            icon: LayoutDashboard,
            label: 'Dashboard',
            href: ROUTES.BUYER_DASHBOARD,
          },
          { icon: ShoppingCart, label: 'Orders', href: ROUTES.BUYER_ORDERS },
          { icon: Package, label: 'Wishlist', href: ROUTES.BUYER_WISHLIST },
          { icon: Settings, label: 'Profile', href: ROUTES.BUYER_PROFILE },
        ];
      default:
        return [];
    }
  };

  const menuItems = getMenuItems();

  return (
    <>
      <div
        className={`${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        } fixed md:static md:translate-x-0 transition-transform duration-300 z-30 w-64 h-screen bg-gray-800 text-white flex flex-col`}
      >
        <div className="p-6 border-b border-gray-700">
          <h2 className="text-xl font-bold">ShopNow</h2>
        </div>

        <nav className="flex-1 p-4 space-y-2 overflow-y-auto">
          {menuItems.map((item) => {
            const Icon = item.icon;
            return (
              <Link
                key={item.href}
                to={item.href}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-gray-700 transition"
              >
                <Icon className="w-5 h-5" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-gray-700 space-y-2">
          <Link
            to={ROUTES.BUYER_PROFILE}
            className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-gray-700 transition"
          >
            <Settings className="w-5 h-5" />
            <span>Account Settings</span>
          </Link>
          <button
            onClick={logout}
            className="w-full flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-red-700 transition text-left"
          >
            <LogOut className="w-5 h-5" />
            <span>Logout</span>
          </button>
        </div>
      </div>

      {isOpen && (
        <div
          className="fixed inset-0 bg-black/50 md:hidden z-20"
          onClick={() => {}}
        />
      )}
    </>
  );
};

export default Sidebar;
