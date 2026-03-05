import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Star,
  ArrowRight,
  Truck,
  Shield,
  Headphones,
  TrendingUp,
} from 'lucide-react';
import { ROUTES } from '../../config';
import { productAPI } from '../../services/apiService';
import { Product } from '../../types';
import { Button } from '../../components/ui/button';

const Home: React.FC = () => {
  const [products, setProducts] = useState<Product[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadFeaturedProducts();
  }, []);

  const loadFeaturedProducts = async () => {
    try {
      const response = await productAPI.getAllProducts(1, 8);
      setProducts(response.data.products || []);
    } catch (error) {
      console.error('Failed to load products:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-white">
      {/* Hero Section */}
      <section className="bg-gradient-to-r from-indigo-600 to-blue-600 text-white py-20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <h1 className="text-5xl md:text-6xl font-bold mb-6">
              Welcome to ShopNow
            </h1>
            <p className="text-xl md:text-2xl text-indigo-100 mb-8">
              Discover millions of products with fast delivery
            </p>
            <Link to={ROUTES.PRODUCTS}>
              <Button className="bg-white text-indigo-600 hover:bg-gray-100 text-lg px-8 py-3">
                Start Shopping <ArrowRight className="ml-2 w-5 h-5" />
              </Button>
            </Link>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="py-16 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
            {[
              {
                icon: Truck,
                title: 'Fast Delivery',
                desc: 'Get your orders within 24-48 hours',
              },
              {
                icon: Shield,
                title: 'Secure Shopping',
                desc: 'Your data is protected with encryption',
              },
              {
                icon: Headphones,
                title: '24/7 Support',
                desc: 'Round-the-clock customer service',
              },
              {
                icon: TrendingUp,
                title: 'Best Prices',
                desc: 'Get the best deals and discounts',
              },
            ].map((feature, idx) => {
              const Icon = feature.icon;
              return (
                <div key={idx} className="text-center">
                  <div className="flex justify-center mb-4">
                    <div className="bg-indigo-100 p-4 rounded-full">
                      <Icon className="w-8 h-8 text-indigo-600" />
                    </div>
                  </div>
                  <h3 className="text-lg font-bold mb-2">{feature.title}</h3>
                  <p className="text-gray-600">{feature.desc}</p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Featured Products */}
      <section className="py-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <h2 className="text-4xl font-bold mb-12">Featured Products</h2>

          {isLoading ? (
            <div className="text-center py-12">Loading products...</div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              {products.map((product) => (
                <Link
                  key={product.id}
                  to={ROUTES.PRODUCT_DETAIL.replace(':id', product.id)}
                >
                  <div className="bg-white rounded-lg shadow hover:shadow-lg transition overflow-hidden">
                    <div className="h-48 bg-gray-200 overflow-hidden">
                      <img
                        src={product.image}
                        alt={product.name}
                        className="w-full h-full object-cover hover:scale-110 transition"
                      />
                    </div>
                    <div className="p-4">
                      <h3 className="font-bold text-lg mb-2 line-clamp-2">
                        {product.name}
                      </h3>
                      <div className="flex items-center space-x-2 mb-3">
                        <div className="flex text-yellow-400">
                          {Array.from({ length: 5 }).map((_, i) => (
                            <Star
                              key={i}
                              className="w-4 h-4"
                              fill={
                                i < Math.floor(product.rating)
                                  ? 'currentColor'
                                  : 'none'
                              }
                            />
                          ))}
                        </div>
                        <span className="text-sm text-gray-600">
                          ({product.reviews})
                        </span>
                      </div>
                      <div className="flex items-center justify-between">
                        <div>
                          <p className="text-xl font-bold text-indigo-600">
                            ${product.price}
                          </p>
                          {product.discount && (
                            <p className="text-sm text-gray-500 line-through">
                              ${product.price / (1 - product.discount / 100)}
                            </p>
                          )}
                        </div>
                        <button className="bg-indigo-600 text-white p-2 rounded-full hover:bg-indigo-700">
                          +
                        </button>
                      </div>
                    </div>
                  </div>
                </Link>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Categories Section */}
      <section className="py-16 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <h2 className="text-4xl font-bold mb-12">Shop by Category</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-6 gap-4">
            {['Electronics', 'Fashion', 'Home', 'Sports', 'Books', 'Toys'].map(
              (category) => (
                <div
                  key={category}
                  className="bg-white p-6 rounded-lg text-center hover:shadow-lg transition cursor-pointer"
                >
                  <div className="text-4xl mb-3">📦</div>
                  <h3 className="font-bold">{category}</h3>
                </div>
              ),
            )}
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;
