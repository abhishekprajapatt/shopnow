export interface User {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  phone: string;
  address?: string;
  city?: string;
  state?: string;
  zipCode?: string;
  country?: string;
  role: 'ADMIN' | 'SELLER' | 'BUYER' | 'DELIVERY_PARTNER';
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignUpRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone: string;
  role: 'SELLER' | 'BUYER' | 'DELIVERY_PARTNER';
  address?: string;
  city?: string;
  state?: string;
  zipCode?: string;
  country?: string;
}

export interface AuthResponse {
  token: string;
  user: User;
  message?: string;
}

export interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  discount?: number;
  finalPrice?: number;
  category: string;
  image: string;
  stock: number;
  rating: number;
  reviews: number;
  sellerId: string;
  sellerName?: string;
  isActive: boolean;
  totalSales?: number;
  createdAt: string;
  updatedAt: string;
}

export interface CartItem {
  id: string;
  productId: string;
  // informational fields for display
  productName?: string;
  productImage?: string;
  name?: string; // alias used in components
  image?: string; // alias used in components
  quantity: number;
  price: number;
  subtotal: number;
}

export interface Cart {
  id: string;
  userId: string;
  items: CartItem[];
  totalPrice: number;
  totalItems: number;
}

export interface Order {
  id: string;
  orderNumber: string;
  userId: string;
  totalPrice: number;
  status:
    | 'PENDING'
    | 'CONFIRMED'
    | 'PROCESSING'
    | 'SHIPPED'
    | 'DELIVERED'
    | 'CANCELLED';
  paymentStatus: 'PENDING' | 'COMPLETED' | 'FAILED';
  shippingAddress: Address;
  items: OrderItem[];
  createdAt: string;
  updatedAt: string;
}

export interface OrderItem {
  id: string;
  orderId: string;
  productId: string;
  productName: string;
  quantity: number;
  price: number;
  subtotal: number;
}

export interface Address {
  street: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
}

export interface Shipment {
  id: string;
  trackingNumber: string;
  orderId: string;
  status: 'PROCESSING' | 'IN_TRANSIT' | 'DELIVERED' | 'FAILED';
  carrier: string;
  estimatedDelivery: string;
  actualDelivery?: string;
  createdAt: string;
  updatedAt: string;
  trackingHistory?: ShipmentTracking[];
}

export interface ShipmentTracking {
  id: string;
  shipmentId: string;
  status: string;
  location: string;
  timestamp: string;
  description?: string;
}

export interface Review {
  id: string;
  productId: string;
  userId: string;
  userName: string;
  rating: number;
  comment?: string;
  createdAt: string;
}

export interface Seller {
  id: string;
  userId: string;
  storeName: string;
  description?: string;
  rating: number;
  followers: number;
  productsCount: number;
  isVerified: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface DeliveryPartner {
  id: string;
  userId: string;
  licenseNumber: string;
  vehicleType: string;
  isActive: boolean;
  rating: number;
  deliveries: number;
  createdAt: string;
}

export interface ErrorResponse {
  message: string;
  code: string;
  details?: Record<string, any>;
}
