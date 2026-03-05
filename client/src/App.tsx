import React, { useEffect, useState } from 'react';
import {
  createBrowserRouter,
  RouterProvider,
  Navigate,
} from 'react-router-dom';
import { Toaster } from 'sonner';
import { useUserStore } from './store/userStore';
import { ROUTES, USER_ROLES } from './config';

// Layouts
import PublicLayout from './layout/PublicLayout';
import AuthLayout from './layout/AuthLayout';
import DashboardLayout from './layout/DashboardLayout';

// Public Pages
import Home from './pages/public-pages/Home';
import Products from './pages/public-pages/Products';
import ProductDetail from './pages/public-pages/ProductDetail';

// Auth Pages
import SignIn from './pages/auth/sign-in/SignIn';
import SignUp from './pages/auth/sign-up/SignUp';
import OTPVerification from './pages/auth/otp-send/OTPVerification';
import ForgotPassword from './pages/auth/forgot-password/ForgotPassword';
import ResetPassword from './pages/auth/verify-email/ResetPassword';

// Admin Pages
import AdminDashboard from './pages/admin/Dashboard';
import AdminUsers from './pages/admin/Users';
import AdminOrders from './pages/admin/Orders';
import AdminShipments from './pages/admin/Shipments';
import AdminReports from './pages/admin/Reports';
import AdminSettings from './pages/admin/Settings';

// Seller Pages
import SellerDashboard from './pages/sellers/Dashboard';
import SellerProducts from './pages/sellers/Products';
import SellerOrders from './pages/sellers/Orders';
import SellerAnalytics from './pages/sellers/Analytics';
import SellerSettings from './pages/sellers/Settings';

// Buyer Pages
import BuyerDashboard from './pages/buyers/Dashboard';
import BuyerCart from './pages/buyers/Cart';
import BuyerOrders from './pages/buyers/Orders';
import BuyerWishlist from './pages/buyers/Wishlist';
import BuyerProfile from './pages/buyers/Profile';
import Checkout from './pages/buyers/Checkout';

// Delivery Pages
import DeliveryDashboard from './pages/delivery/Dashboard';
import DeliveryHistory from './pages/delivery/History';

// Route Guards
const ProtectedRoutes = ({ children }: { children: React.ReactNode }) => {
  const { isAuthenticated } = useUserStore();
  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} replace />;
  }
  return <>{children}</>;
};

const RoleBasedRoute = ({
  children,
  requiredRoles,
}: {
  children: React.ReactNode;
  requiredRoles: string[];
}) => {
  const { isAuthenticated, user: currentUser } = useUserStore();
  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} replace />;
  }
  if (!currentUser || !requiredRoles.includes(currentUser.role)) {
    return <Navigate to={ROUTES.HOME} replace />;
  }
  return <>{children}</>;
};

const AuthenticatedUserRoute = ({
  children,
}: {
  children: React.ReactNode;
}) => {
  const { isAuthenticated } = useUserStore();
  if (isAuthenticated) {
    return <Navigate to={ROUTES.HOME} replace />;
  }
  return <>{children}</>;
};

const appRouter = createBrowserRouter([
  // Public Routes
  {
    path: ROUTES.HOME,
    element: <PublicLayout />,
    children: [
      {
        index: true,
        element: <Home />,
      },
      {
        path: ROUTES.PRODUCTS,
        element: <Products />,
      },
      {
        path: '/products/:productId',
        element: <ProductDetail />,
      },
    ],
  },

  // Auth Routes
  {
    path: '/',
    element: <AuthLayout />,
    children: [
      {
        path: ROUTES.LOGIN,
        element: (
          <AuthenticatedUserRoute>
            <SignIn />
          </AuthenticatedUserRoute>
        ),
      },
      {
        path: ROUTES.SIGNUP,
        element: (
          <AuthenticatedUserRoute>
            <SignUp />
          </AuthenticatedUserRoute>
        ),
      },
      {
        path: ROUTES.OTP_VERIFICATION,
        element: <OTPVerification />,
      },
      {
        path: ROUTES.FORGOT_PASSWORD,
        element: (
          <AuthenticatedUserRoute>
            <ForgotPassword />
          </AuthenticatedUserRoute>
        ),
      },
      {
        path: ROUTES.VERIFY_EMAIL,
        element: <ResetPassword />,
      },
    ],
  },

  // Admin Routes
  {
    path: ROUTES.ADMIN_DASHBOARD,
    element: (
      <ProtectedRoutes>
        <RoleBasedRoute requiredRoles={[USER_ROLES.ADMIN]}>
          <DashboardLayout />
        </RoleBasedRoute>
      </ProtectedRoutes>
    ),
    children: [
      {
        index: true,
        element: <AdminDashboard />,
      },
      {
        path: 'users',
        element: <AdminUsers />,
      },
      {
        path: 'orders',
        element: <AdminOrders />,
      },
      {
        path: 'shipments',
        element: <AdminShipments />,
      },
      {
        path: 'reports',
        element: <AdminReports />,
      },
      {
        path: 'settings',
        element: <AdminSettings />,
      },
    ],
  },

  // Seller Routes
  {
    path: ROUTES.SELLER_DASHBOARD,
    element: (
      <ProtectedRoutes>
        <RoleBasedRoute requiredRoles={[USER_ROLES.SELLER]}>
          <DashboardLayout />
        </RoleBasedRoute>
      </ProtectedRoutes>
    ),
    children: [
      {
        index: true,
        element: <SellerDashboard />,
      },
      {
        path: 'products',
        element: <SellerProducts />,
      },
      {
        path: 'orders',
        element: <SellerOrders />,
      },
      {
        path: 'analytics',
        element: <SellerAnalytics />,
      },
      {
        path: 'settings',
        element: <SellerSettings />,
      },
    ],
  },

  // Buyer Routes
  {
    path: ROUTES.BUYER_DASHBOARD,
    element: (
      <ProtectedRoutes>
        <RoleBasedRoute requiredRoles={[USER_ROLES.BUYER]}>
          <DashboardLayout />
        </RoleBasedRoute>
      </ProtectedRoutes>
    ),
    children: [
      {
        index: true,
        element: <BuyerDashboard />,
      },
      {
        path: 'cart',
        element: <BuyerCart />,
      },
      {
        path: 'orders',
        element: <BuyerOrders />,
      },
      {
        path: 'wishlist',
        element: <BuyerWishlist />,
      },
      {
        path: 'profile',
        element: <BuyerProfile />,
      },
      {
        path: 'checkout',
        element: <Checkout />,
      },
    ],
  },

  // Delivery Routes
  {
    path: ROUTES.DELIVERY_DASHBOARD,
    element: (
      <ProtectedRoutes>
        <RoleBasedRoute requiredRoles={[USER_ROLES.DELIVERY_PARTNER]}>
          <DashboardLayout />
        </RoleBasedRoute>
      </ProtectedRoutes>
    ),
    children: [
      {
        index: true,
        element: <DeliveryDashboard />,
      },
      {
        path: 'history',
        element: <DeliveryHistory />,
      },
    ],
  },

  // Fallback
  {
    path: '*',
    element: <Navigate to={ROUTES.HOME} replace />,
  },
]);

function App() {
  const [isReady, setIsReady] = useState(false);

  useEffect(() => {
    setIsReady(true);
  }, []);

  if (!isReady) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="text-center">
          <p className="text-lg font-semibold mb-4">Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <>
      <RouterProvider router={appRouter} />
      <Toaster richColors position="top-right" />
    </>
  );
}

export default App;
