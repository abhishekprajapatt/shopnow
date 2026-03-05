import axios, { AxiosInstance, AxiosError } from 'axios';
import { useUserStore } from '../store/userStore';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const { token } = useUserStore.getState();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      useUserStore.getState().logout();
    }
    return Promise.reject(error);
  },
);

export const authAPI = {
  login: (email: string, password: string) =>
    apiClient.post('/auth/login', { email, password }),
  signup: (data: any) => apiClient.post('/auth/signup', data),
  verifyEmail: (token: string) =>
    apiClient.post('/auth/verify-email', { token }),
  sendOtp: (email: string) => apiClient.post('/auth/send-otp', { email }),
  verifyOtp: (email: string, otp: string) =>
    apiClient.post('/auth/verify-otp', { email, otp }),
  resetPassword: (email: string, otp: string, newPassword: string) =>
    apiClient.post('/auth/reset-password', { email, otp, newPassword }),
};

export const userAPI = {
  getProfile: () => apiClient.get('/users/profile'),
  updateProfile: (userData: any) => apiClient.put('/users/profile', userData),
  getUserById: (id: string) => apiClient.get(`/users/${id}`),
  getAllUsers: (page = 0, size = 10) =>
    apiClient.get(`/users?page=${page}&size=${size}`),
  deleteAccount: () => apiClient.delete('/users/delete'),
};

export const productAPI = {
  getAllProducts: (page = 0, size = 10) =>
    apiClient.get(`/products/public/all?page=${page}&size=${size}`),
  getProductById: (id: string) => apiClient.get(`/products/public/${id}`),
  searchProducts: (keyword: string, page = 0, size = 10) =>
    apiClient.get(
      `/products/public/search?keyword=${keyword}&page=${page}&size=${size}`,
    ),
  getProductsByCategory: (category: string, page = 0, size = 10) =>
    apiClient.get(
      `/products/public/category/${category}?page=${page}&size=${size}`,
    ),
  getSellerProducts: (sellerId: string, page = 0, size = 10) =>
    apiClient.get(`/products/seller/${sellerId}?page=${page}&size=${size}`),
  createProduct: (data: any) => apiClient.post('/products', data),
  updateProduct: (id: string, data: any) =>
    apiClient.put(`/products/${id}`, data),
  deleteProduct: (id: string) => apiClient.delete(`/products/${id}`),
};

export const cartAPI = {
  getCart: () => apiClient.get('/cart'),
  addToCart: (productId: string, quantity: number = 1) =>
    apiClient.post(`/cart/add?productId=${productId}&quantity=${quantity}`),
  removeFromCart: (cartItemId: string) =>
    apiClient.delete(`/cart/${cartItemId}`),
  updateCartItem: (cartItemId: string, quantity: number) =>
    apiClient.put(`/cart/${cartItemId}?quantity=${quantity}`),
  clearCart: () => apiClient.delete('/cart/clear'),
};

export const orderAPI = {
  getAllOrders: (page = 0, size = 10) =>
    apiClient.get(`/orders?page=${page}&size=${size}`),
  getOrderById: (id: string) => apiClient.get(`/orders/${id}`),
  getOrderByNumber: (orderNumber: string) =>
    apiClient.get(`/orders/${orderNumber}`),
  getUserOrders: () => apiClient.get('/orders/user'),
  createOrder: (data: any) => apiClient.post('/orders', data),
  updateOrderStatus: (id: string, status: string) =>
    apiClient.put(`/orders/${id}/status`, { status }),
  cancelOrder: (id: string) => apiClient.post(`/orders/${id}/cancel`),
};

export const shipmentAPI = {
  getShipmentByOrderId: (orderId: string) =>
    apiClient.get(`/shipments/order/${orderId}`),
  getShipmentByTrackingNumber: (trackingNumber: string) =>
    apiClient.get(`/shipments/tracking/${trackingNumber}`),
  getAllShipments: (page = 0, size = 10) =>
    apiClient.get(`/shipments?page=${page}&size=${size}`),
  updateShipmentStatus: (id: string, status: string) =>
    apiClient.put(`/shipments/${id}`, { status }),
  getTrackingHistory: (shipmentId: string) =>
    apiClient.get(`/shipments/${shipmentId}/tracking`),
};

export const reviewAPI = {
  getProductReviews: (productId: string, page = 0, size = 10) =>
    apiClient.get(`/reviews/product/${productId}?page=${page}&size=${size}`),
  addReview: (productId: string, data: any) =>
    apiClient.post(`/reviews/product/${productId}`, data),
  deleteReview: (reviewId: string) => apiClient.delete(`/reviews/${reviewId}`),
};

export const wishlistAPI = {
  getWishlist: (page = 0, size = 10) =>
    apiClient.get(`/wishlist?page=${page}&size=${size}`),
  addToWishlist: (productId: string) =>
    apiClient.post(`/wishlist/${productId}`),
  removeFromWishlist: (productId: string) =>
    apiClient.delete(`/wishlist/${productId}`),
  isInWishlist: (productId: string) => apiClient.get(`/wishlist/${productId}`),
};

export const sellerAPI = {
  getSellerProfile: () => apiClient.get('/sellers/profile'),
  updateStore: (data: any) => apiClient.put('/sellers/store', data),
  getSellerStats: () => apiClient.get('/sellers/stats'),
  getSellerOrders: (page = 0, size = 10) =>
    apiClient.get(`/sellers/orders?page=${page}&size=${size}`),
  getSellerProducts: (page = 0, size = 10) =>
    apiClient.get(`/sellers/products?page=${page}&size=${size}`),
};

export const deliveryAPI = {
  getDeliveryProfile: () => apiClient.get('/delivery/profile'),
  updateProfile: (data: any) => apiClient.put('/delivery/profile', data),
  getAssignedDeliveries: (status?: string) =>
    apiClient.get('/delivery/assigned', { params: { status } }),
  updateDeliveryStatus: (shipmentId: string, status: string) =>
    apiClient.put(`/delivery/${shipmentId}/status`, { status }),
};

export const adminAPI = {
  getDashboardStats: () => apiClient.get('/admin/stats'),
  getAllUsers: (page = 0, size = 10) =>
    apiClient.get(`/admin/users?page=${page}&size=${size}`),
  getAllOrders: (page = 0, size = 10) =>
    apiClient.get(`/admin/orders?page=${page}&size=${size}`),
  getAllShipments: (page = 0, size = 10) =>
    apiClient.get(`/admin/shipments?page=${page}&size=${size}`),
  getReportsData: (type: string, startDate?: string, endDate?: string) =>
    apiClient.get('/admin/reports', { params: { type, startDate, endDate } }),
};

export default apiClient;
