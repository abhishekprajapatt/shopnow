import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingBag, Heart, User, LogOut, Menu } from 'lucide-react';
import { useUserStore } from '../../store/userStore';
import { USER_ROLES, ROUTES } from '../../config';

interface HeaderProps {
  onMenuClick?: () => void;
}

const Header: React.FC<HeaderProps> = ({ onMenuClick }) => {
  const { user, isAuthenticated, logout } = useUserStore();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate(ROUTES.LOGIN);
  };

  const getDashboardRoute = () => {
    switch (user?.role) {
      case USER_ROLES.ADMIN:
        return ROUTES.ADMIN_DASHBOARD;
      case USER_ROLES.SELLER:
        return ROUTES.SELLER_DASHBOARD;
      case USER_ROLES.DELIVERY_PARTNER:
        return ROUTES.DELIVERY_DASHBOARD;
      case USER_ROLES.BUYER:
        return ROUTES.BUYER_DASHBOARD;
      default:
        return ROUTES.HOME;
    }
  };

  return (
    <header className="bg-white shadow sticky top-0 z-40">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          <Link to={ROUTES.HOME} className="flex items-center space-x-2">
            <ShoppingBag className="w-8 h-8 text-indigo-600" />
            <span className="text-2xl font-bold text-gray-900">ShopNow</span>
          </Link>

          {onMenuClick && (
            <button
              onClick={onMenuClick}
              className="md:hidden"
              title="Toggle menu"
            >
              <Menu className="w-6 h-6" />
            </button>
          )}

          <nav className="hidden md:flex items-center space-x-8">
            <Link
              to={ROUTES.PRODUCTS}
              className="text-gray-700 hover:text-indigo-600 transition"
            >
              Products
            </Link>
            {isAuthenticated && (
              <Link
                to={getDashboardRoute()}
                className="text-gray-700 hover:text-indigo-600 transition"
              >
                Dashboard
              </Link>
            )}
          </nav>

          <div className="flex items-center space-x-4">
            {!isAuthenticated ? (
              <>
                <Link
                  to={ROUTES.LOGIN}
                  className="text-gray-700 hover:text-indigo-600"
                >
                  Login
                </Link>
                <Link
                  to={ROUTES.SIGNUP}
                  className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 transition"
                >
                  Sign Up
                </Link>
              </>
            ) : (
              <>
                {user?.role === USER_ROLES.BUYER && (
                  <>
                    <Link
                      to={ROUTES.BUYER_WISHLIST}
                      className="text-gray-700 hover:text-indigo-600"
                    >
                      <Heart className="w-6 h-6" />
                    </Link>
                    <Link
                      to={ROUTES.BUYER_CART}
                      className="text-gray-700 hover:text-indigo-600"
                    >
                      <ShoppingBag className="w-6 h-6" />
                    </Link>
                  </>
                )}
                <div className="flex items-center space-x-2 text-sm">
                  <User className="w-5 h-5" />
                  <span>{user?.firstName}</span>
                </div>
                <button
                  onClick={handleLogout}
                  title="Logout from account"
                  className="text-gray-700 hover:text-red-600 transition"
                >
                  <LogOut className="w-5 h-5" />
                </button>
              </>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;
