import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '../../components/ui/button';
import { useUserStore } from '../../store/userStore';
import { useCartStore } from '../../store/cartStore';
import { userAPI, orderAPI } from '../../services/apiService';
import { toast } from 'sonner';
import { Lock, Truck, CreditCard, Check, ArrowLeft } from 'lucide-react';
import axios from 'axios';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const Checkout: React.FC = () => {
  const navigate = useNavigate();
  const user = useUserStore((state) => state.user);
  const cartItems = useCartStore((state) => state.items);
  const cartTotal = useCartStore((state) => state.calculateTotal());
  const clearCart = useCartStore((state) => state.clearCart);

  const [addresses, setAddresses] = useState<any[]>([]);
  const [selectedAddress, setSelectedAddress] = useState<string>('');
  const [paymentMethod, setPaymentMethod] = useState<'card' | 'upi' | 'bank'>(
    'card',
  );
  const [isProcessing, setIsProcessing] = useState(false);
  const [orderStep, setOrderStep] = useState<
    'cart' | 'shipping' | 'payment' | 'confirmation'
  >('cart');

  const shippingCost = 49;
  const taxRate = 0.18;
  const subtotal = cartTotal as unknown as number;
  const tax = subtotal * taxRate;
  const total = subtotal + tax + shippingCost;

  useEffect(() => {
    loadAddresses();
    if (!user) {
      navigate('/auth/sign-in');
    }
  }, [user, navigate]);

  const loadAddresses = async () => {
    try {
      const response = await (userAPI as any).getUserAddresses();
      setAddresses(response.data);
      if (response.data.length > 0) {
        const defaultAddr = response.data.find((a: any) => a.isDefault);
        setSelectedAddress(defaultAddr?.id || response.data[0].id);
      }
    } catch (error) {
      console.error('Failed to load addresses:', error);
      toast.error('Failed to load addresses');
    }
  };

  const handlePaymentProcessor = async () => {
    // This function will create the order on the server and then kick off
    // Razorpay checkout using the backend payment API similar to
    // CheckoutNew.tsx logic.
    if (!selectedAddress) {
      toast.error('Please select a delivery address');
      return;
    }

    setIsProcessing(true);
    try {
      const orderPayload = {
        items: cartItems,
        addressId: selectedAddress,
        paymentMethod,
        totalPrice: total,
      };

      const orderResponse = await orderAPI.createOrder(orderPayload);

      // create payment intent on server
      const paymentResponse = await axios.post(`${API_BASE_URL}/payments`, {
        orderId: orderResponse.data.id,
        amount: orderResponse.data.totalPrice,
        paymentMethod: paymentMethod,
      });

      if (!paymentResponse.data.data) {
        throw new Error('Failed to create payment');
      }

      // load Razorpay script
      const script = document.createElement('script');
      script.src = 'https://checkout.razorpay.com/v1/checkout.js';
      script.async = true;
      script.onload = () => {
        const options = {
          key: import.meta.env.VITE_RAZORPAY_KEY_ID,
          amount: Math.round(orderResponse.data.totalPrice * 100),
          currency: 'INR',
          name: 'ShopNow',
          description: `Order #${orderResponse.data.id}`,
          order_id: paymentResponse.data.data.razorpayOrderId,
          handler: async (response: any) => {
            try {
              await axios.post(
                `${API_BASE_URL}/payments/${paymentResponse.data.data.id}/verify`,
                {
                  razorpayPaymentId: response.razorpay_payment_id,
                  razorpayOrderId: response.razorpay_order_id,
                  razorpaySignature: response.razorpay_signature,
                },
              );

              // On successful payment
              clearCart();
              setOrderStep('confirmation');
              toast.success('Order placed successfully!');
            } catch (err) {
              toast.error('Payment verification failed');
              console.error('Payment verification error:', err);
            }
          },
          prefill: {
            name: user ? `${user.firstName} ${user.lastName}` : '',
            email: user?.email || '',
            contact: user?.phone || '',
          },
          theme: {
            color: '#3399cc',
          },
        };

        const rzp = new (window as any).Razorpay(options);
        rzp.open();
      };
      document.body.appendChild(script);
    } catch (error) {
      console.error('Failed to process payment:', error);
      toast.error('Failed to process payment. Try again.');
    } finally {
      setIsProcessing(false);
    }
  };

  if (orderStep === 'confirmation') {
    return (
      <div className="min-h-screen flex items-center justify-center p-4">
        <div className="bg-white rounded-lg shadow-lg p-8 max-w-md text-center">
          <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
            <Check className="w-8 h-8 text-green-600" />
          </div>

          <h1 className="text-3xl font-bold mb-2">Order Confirmed!</h1>
          <p className="text-gray-600 mb-6">
            Thank you for your purchase. Your order has been successfully
            placed.
          </p>

          <div className="bg-gray-50 rounded-lg p-4 mb-6 text-left">
            <p className="text-sm text-gray-600 mb-2">Order Total</p>
            <p className="text-2xl font-bold text-green-600">
              ₹{total.toFixed(2)}
            </p>
          </div>

          <div className="space-y-3">
            <Button
              onClick={() => navigate('/buyers/orders')}
              className="w-full"
            >
              View Orders
            </Button>
            <Button
              onClick={() => navigate('/products')}
              variant="outline"
              className="w-full"
            >
              Continue Shopping
            </Button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="container mx-auto py-8 px-4">
        {/* Progress Steps */}
        <div className="flex items-center justify-between mb-8">
          <div
            className={`flex-1 text-center pb-4 border-b-4 ${orderStep === 'cart' ? 'border-indigo-600' : 'border-gray-300'}`}
          >
            <p className="font-semibold">Cart Review</p>
          </div>
          <div
            className={`flex-1 text-center pb-4 border-b-4 ${orderStep === 'shipping' ? 'border-indigo-600' : 'border-gray-300'}`}
          >
            <p className="font-semibold">Shipping</p>
          </div>
          <div
            className={`flex-1 text-center pb-4 border-b-4 ${orderStep === 'payment' ? 'border-indigo-600' : 'border-gray-300'}`}
          >
            <p className="font-semibold">Payment</p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Main Content */}
          <div className="lg:col-span-2">
            {/* Cart Review Step */}
            {orderStep === 'cart' && (
              <div className="bg-white rounded-lg shadow p-6">
                <h2 className="text-2xl font-bold mb-6">Order Review</h2>

                {cartItems.length > 0 ? (
                  <>
                    <div className="space-y-4 mb-6">
                      {cartItems.map((item) => (
                        <div key={item.id} className="flex gap-4 pb-4 border-b">
                          <img
                            src={item.image}
                            alt={item.name}
                            className="w-20 h-20 object-cover rounded"
                          />
                          <div className="flex-1">
                            <h3 className="font-semibold">{item.name}</h3>
                            <p className="text-gray-600 text-sm">
                              Qty: {item.quantity}
                            </p>
                          </div>
                          <div className="text-right">
                            <p className="font-bold">
                              ₹{(item.price * item.quantity).toFixed(2)}
                            </p>
                            <p className="text-gray-600 text-sm">
                              ₹{item.price}/unit
                            </p>
                          </div>
                        </div>
                      ))}
                    </div>

                    <Button
                      onClick={() => setOrderStep('shipping')}
                      className="w-full"
                    >
                      Continue to Shipping
                    </Button>
                  </>
                ) : (
                  <div className="text-center py-8">
                    <p className="text-gray-600 mb-4">Your cart is empty</p>
                    <Button
                      onClick={() => navigate('/products')}
                      variant="outline"
                    >
                      Continue Shopping
                    </Button>
                  </div>
                )}
              </div>
            )}

            {/* Shipping Step */}
            {orderStep === 'shipping' && (
              <div className="bg-white rounded-lg shadow p-6">
                <div className="flex items-center gap-3 mb-6">
                  <Truck className="w-6 h-6 text-indigo-600" />
                  <h2 className="text-2xl font-bold">Shipping Address</h2>
                </div>

                {addresses.length > 0 ? (
                  <>
                    <div className="space-y-3 mb-6">
                      {addresses.map((address) => (
                        <label
                          key={address.id}
                          className={`flex items-start p-4 border-2 rounded-lg cursor-pointer transition ${
                            selectedAddress === address.id
                              ? 'border-indigo-600 bg-indigo-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                        >
                          <input
                            type="radio"
                            name="address"
                            value={address.id}
                            checked={selectedAddress === address.id}
                            onChange={(e) => setSelectedAddress(e.target.value)}
                            className="mt-1"
                          />
                          <div className="ml-4 flex-1">
                            <p className="font-semibold">{address.label}</p>
                            <p className="text-gray-700">{address.street}</p>
                            <p className="text-gray-700">
                              {address.city}, {address.state} {address.zipCode}
                            </p>
                            {address.isDefault && (
                              <span className="inline-block mt-2 px-2 py-1 bg-gray-200 text-gray-800 text-xs rounded font-semibold">
                                Default
                              </span>
                            )}
                          </div>
                        </label>
                      ))}
                    </div>

                    <div className="flex gap-4">
                      <Button
                        onClick={() => setOrderStep('cart')}
                        variant="outline"
                        className="flex gap-2"
                      >
                        <ArrowLeft className="w-4 h-4" />
                        Back
                      </Button>
                      <Button
                        onClick={() => setOrderStep('payment')}
                        className="flex-1"
                      >
                        Continue to Payment
                      </Button>
                    </div>
                  </>
                ) : (
                  <div className="text-center py-8">
                    <p className="text-gray-600 mb-4">No addresses found</p>
                    <Button
                      onClick={() => navigate('/buyers/profile')}
                      variant="outline"
                    >
                      Add an Address
                    </Button>
                  </div>
                )}
              </div>
            )}

            {/* Payment Step */}
            {orderStep === 'payment' && (
              <div className="bg-white rounded-lg shadow p-6">
                <div className="flex items-center gap-3 mb-6">
                  <CreditCard className="w-6 h-6 text-indigo-600" />
                  <h2 className="text-2xl font-bold">Payment Method</h2>
                </div>

                <div className="space-y-3 mb-6">
                  {['card', 'upi', 'bank'].map((method) => (
                    <label
                      key={method}
                      className={`flex items-center p-4 border-2 rounded-lg cursor-pointer transition ${
                        paymentMethod === method
                          ? 'border-indigo-600 bg-indigo-50'
                          : 'border-gray-200 hover:border-gray-300'
                      }`}
                    >
                      <input
                        type="radio"
                        name="payment"
                        value={method}
                        checked={paymentMethod === (method as any)}
                        onChange={(e) =>
                          setPaymentMethod(e.target.value as any)
                        }
                      />
                      <span className="ml-4 font-semibold capitalize">
                        {method === 'card'
                          ? 'Credit/Debit Card'
                          : method === 'upi'
                            ? 'UPI'
                            : 'Bank Transfer'}
                      </span>
                    </label>
                  ))}
                </div>

                <div className="flex gap-4">
                  <Button
                    onClick={() => setOrderStep('shipping')}
                    variant="outline"
                    className="flex gap-2"
                  >
                    <ArrowLeft className="w-4 h-4" />
                    Back
                  </Button>
                  <Button
                    onClick={handlePaymentProcessor}
                    disabled={isProcessing}
                    className="flex-1 flex gap-2 items-center justify-center"
                  >
                    <Lock className="w-4 h-4" />
                    {isProcessing ? 'Processing...' : 'Place Order'}
                  </Button>
                </div>
              </div>
            )}
          </div>

          {/* Order Summary Sidebar */}
          <div className="bg-white rounded-lg shadow p-6 h-fit sticky top-4">
            <h3 className="text-xl font-bold mb-4">Order Summary</h3>

            <div className="space-y-3 mb-6 pb-6 border-b">
              <div className="flex justify-between">
                <span className="text-gray-600">Subtotal</span>
                <span className="font-semibold">₹{subtotal.toFixed(2)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-gray-600">Tax (18%)</span>
                <span className="font-semibold">₹{tax.toFixed(2)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-gray-600">Shipping</span>
                <span className="font-semibold">
                  ₹{shippingCost.toFixed(2)}
                </span>
              </div>
            </div>

            <div className="flex justify-between mb-6">
              <span className="text-lg font-bold">Total</span>
              <span className="text-2xl font-bold text-indigo-600">
                ₹{total.toFixed(2)}
              </span>
            </div>

            <div className="bg-green-50 border border-green-200 rounded-lg p-3 text-sm text-green-800">
              ✓ Secure & encrypted checkout
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Checkout;
