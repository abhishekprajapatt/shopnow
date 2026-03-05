import React, { useEffect } from 'react';
import { ShoppingCart, Trash2 } from 'lucide-react';
import { useCartStore } from '../../store/cartStore';
import { Button } from '../../components/ui/button';
import { Link } from 'react-router-dom';
import { ROUTES } from '../../config';

const BuyerCart: React.FC = () => {
  const { items, totalPrice, removeItem, updateQuantity, calculateTotal } =
    useCartStore();

  useEffect(() => {
    calculateTotal();
  }, [items]);

  if (items.length === 0) {
    return (
      <div className="min-h-screen bg-gray-50 py-12">
        <div className="max-w-4xl mx-auto px-4">
          <div className="text-center py-12">
            <ShoppingCart className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <h1 className="text-3xl font-bold mb-2">Your Cart is Empty</h1>
            <p className="text-gray-600 mb-6">
              Start shopping to add items to your cart
            </p>
            <Link to={ROUTES.PRODUCTS}>
              <Button className="bg-indigo-600 hover:bg-indigo-700">
                Continue Shopping
              </Button>
            </Link>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-12">
      <div className="max-w-6xl mx-auto px-4">
        <h1 className="text-4xl font-bold mb-8">Shopping Cart</h1>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2">
            <div className="bg-white rounded-lg shadow p-6">
              <table className="w-full">
                <thead className="border-b">
                  <tr>
                    <th className="text-left font-bold py-2">Product</th>
                    <th className="text-left font-bold py-2">Price</th>
                    <th className="text-left font-bold py-2">Quantity</th>
                    <th className="text-left font-bold py-2">Total</th>
                    <th className="text-left font-bold py-2">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {items.map((item) => (
                    <tr key={item.productId}>
                      <td className="py-4">Product {item.productId}</td>
                      <td className="py-4">${item.price}</td>
                      <td className="py-4">
                        <input
                          type="number"
                          min="1"
                          value={item.quantity}
                          onChange={(e) =>
                            updateQuantity(
                              item.productId,
                              parseInt(e.target.value),
                            )
                          }
                          className="w-16 px-2 py-1 border rounded"
                          title="Product quantity"
                        />
                      </td>
                      <td className="py-4 font-bold">
                        ${(item.price * item.quantity).toFixed(2)}
                      </td>
                      <td className="py-4">
                        <button
                          onClick={() => removeItem(item.productId)}
                          className="text-red-600 hover:text-red-700"
                          title="Remove item from cart"
                        >
                          <Trash2 className="w-5 h-5" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-2xl font-bold mb-6">Order Summary</h3>
            <div className="space-y-4 mb-6">
              <div className="flex justify-between">
                <span>Subtotal</span>
                <span className="font-bold">${totalPrice.toFixed(2)}</span>
              </div>
              <div className="flex justify-between">
                <span>Shipping</span>
                <span className="font-bold">$5.00</span>
              </div>
              <div className="flex justify-between">
                <span>Tax</span>
                <span className="font-bold">
                  ${(totalPrice * 0.1).toFixed(2)}
                </span>
              </div>
              <div className="border-t pt-4 flex justify-between text-lg">
                <span className="font-bold">Total</span>
                <span className="font-bold text-indigo-600">
                  ${(totalPrice + 5 + totalPrice * 0.1).toFixed(2)}
                </span>
              </div>
            </div>
            <Button className="w-full bg-indigo-600 hover:bg-indigo-700">
              Checkout
            </Button>
            <Link to={ROUTES.PRODUCTS}>
              <Button variant="outline" className="w-full mt-3">
                Continue Shopping
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default BuyerCart;
