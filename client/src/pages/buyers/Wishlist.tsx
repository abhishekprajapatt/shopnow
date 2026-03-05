import React, { useState } from 'react';
import { Heart, ShoppingCart } from 'lucide-react';
import { Button } from '../../components/ui/button';
import { Link } from 'react-router-dom';
import { ROUTES } from '../../config';

const BuyerWishlist: React.FC = () => {
  const [wishlistItems, setWishlistItems] = useState<any[]>([]);

  const removeFromWishlist = (productId: string) => {
    setWishlistItems(
      wishlistItems.filter((item) => item.productId !== productId),
    );
  };

  const addToCart = (productId: string) => {
    console.log('Added to cart:', productId);
  };

  if (wishlistItems.length === 0) {
    return (
      <div className="min-h-screen bg-gray-50 py-12">
        <div className="max-w-4xl mx-auto px-4">
          <div className="text-center py-12">
            <Heart className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <h1 className="text-3xl font-bold mb-2">Your Wishlist is Empty</h1>
            <p className="text-gray-600 mb-6">
              Save your favorite items for later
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
        <h1 className="text-4xl font-bold mb-8">My Wishlist</h1>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {wishlistItems.map((item) => (
            <div
              key={item.productId}
              className="bg-white rounded-lg shadow hover:shadow-lg transition overflow-hidden"
            >
              <div className="h-48 bg-gray-200" />
              <div className="p-4">
                <h3 className="font-bold mb-2">{item.name}</h3>
                <p className="text-xl font-bold text-indigo-600 mb-4">
                  ${item.price}
                </p>
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    className="flex-1 text-red-600"
                    onClick={() => removeFromWishlist(item.productId)}
                  >
                    <Heart className="w-4 h-4 mr-2" />
                    Remove
                  </Button>
                  <Button
                    className="flex-1 bg-indigo-600 hover:bg-indigo-700"
                    onClick={() => addToCart(item.productId)}
                  >
                    <ShoppingCart className="w-4 h-4 mr-2" />
                    Add
                  </Button>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default BuyerWishlist;
