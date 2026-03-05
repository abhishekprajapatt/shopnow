import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import axios from 'axios';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

interface Coupon {
  id: number;
  code: string;
  description: string;
  discountType: string;
  discountValue: number;
  maxDiscountAmount?: number;
  minimumOrderValue?: number;
  isActive: boolean;
  startDate: string;
  endDate: string;
}

export default function Coupons() {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [loading, setLoading] = useState(false);
  const [couponCode, setCouponCode] = useState('');
  const [appliedCoupon, setAppliedCoupon] = useState<any>(null);
  const [discountAmount, setDiscountAmount] = useState(0);

  useEffect(() => {
    fetchActiveCoupons();
  }, []);

  const fetchActiveCoupons = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_BASE_URL}/coupons/active`);
      setCoupons(response.data.data || []);
    } catch (error) {
      console.error('Error fetching coupons:', error);
      alert('Failed to load coupons');
    }
    setLoading(false);
  };

  const handleValidateCoupon = async () => {
    try {
      const response = await axios.post(`${API_BASE_URL}/coupons/validate`, {
        code: couponCode,
        orderAmount: 5000, // This should be dynamic from cart
      });
      setAppliedCoupon(response.data.data);
      setDiscountAmount(response.data.data.discountAmount);
      alert('Coupon applied successfully!');
    } catch (error) {
      console.error('Error validating coupon:', error);
      alert('Invalid coupon code');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Coupons & Offers</h1>
        <p className="text-gray-600">Apply coupon codes to get discounts</p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Apply Coupon Code</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex gap-4">
            <Input
              placeholder="Enter coupon code"
              value={couponCode}
              onChange={(e) => setCouponCode(e.target.value.toUpperCase())}
            />
            <Button onClick={handleValidateCoupon}>Apply</Button>
          </div>

          {appliedCoupon && (
            <div className="bg-green-50 border border-green-200 p-4 rounded">
              <p className="text-green-800">
                <span className="font-semibold">✓ Coupon Applied!</span>
              </p>
              <p className="text-green-700 mt-2">
                Discount: ₹{discountAmount.toFixed(2)}
              </p>
            </div>
          )}
        </CardContent>
      </Card>

      {loading ? (
        <div className="text-center py-8">Loading...</div>
      ) : (
        <div>
          <h2 className="text-xl font-semibold mb-4">Available Coupons</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {coupons.map((coupon) => (
              <Card key={coupon.id}>
                <CardContent className="pt-6">
                  <div className="space-y-3">
                    <div className="flex justify-between items-start">
                      <div>
                        <p className="text-sm text-gray-600">Code</p>
                        <p className="font-bold text-lg">{coupon.code}</p>
                      </div>
                      <Badge variant="default">
                        {coupon.discountType === 'PERCENTAGE'
                          ? `${coupon.discountValue}%`
                          : `₹${coupon.discountValue}`}
                      </Badge>
                    </div>

                    {coupon.description && (
                      <p className="text-sm text-gray-700">
                        {coupon.description}
                      </p>
                    )}

                    <div className="space-y-1 text-xs text-gray-600">
                      {coupon.minimumOrderValue && (
                        <p>Min Order: ₹{coupon.minimumOrderValue}</p>
                      )}
                      {coupon.maxDiscountAmount && (
                        <p>Max Discount: ₹{coupon.maxDiscountAmount}</p>
                      )}
                      <p>
                        Valid: {new Date(coupon.startDate).toLocaleDateString()}{' '}
                        - {new Date(coupon.endDate).toLocaleDateString()}
                      </p>
                    </div>

                    <Button
                      className="w-full"
                      size="sm"
                      onClick={() => {
                        setCouponCode(coupon.code);
                      }}
                    >
                      Use Code
                    </Button>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
