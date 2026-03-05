import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import axios from 'axios';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

interface Return {
  id: number;
  returnNumber: string;
  orderId: number;
  status: string;
  reason: string;
  refundAmount: number;
  requestedDate: string;
  approvalDate?: string;
  refundDate?: string;
}

export default function Returns() {
  const [returns, setReturns] = useState<Return[]>([]);
  const [loading, setLoading] = useState(false);
  const [selectedReturn, setSelectedReturn] = useState<Return | null>(null);

  useEffect(() => {
    fetchReturns();
  }, []);

  const fetchReturns = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_BASE_URL}/returns/user`);
      setReturns(response.data.data || []);
    } catch (error) {
      console.error('Error fetching returns:', error);
      alert('Failed to load returns');
    }
    setLoading(false);
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'INITIATED':
        return 'bg-blue-100 text-blue-800';
      case 'APPROVED':
        return 'bg-green-100 text-green-800';
      case 'REJECTED':
        return 'bg-red-100 text-red-800';
      case 'REFUNDED':
        return 'bg-purple-100 text-purple-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Return & Refund Requests</h1>
        <p className="text-gray-600">Track your return and refund requests</p>
      </div>

      {loading ? (
        <div className="text-center py-8">Loading...</div>
      ) : returns.length === 0 ? (
        <Card>
          <CardContent className="pt-6 text-center text-gray-500">
            No return requests yet
          </CardContent>
        </Card>
      ) : (
        <div className="overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Return ID</TableHead>
                <TableHead>Order ID</TableHead>
                <TableHead>Reason</TableHead>
                <TableHead>Refund Amount</TableHead>
                <TableHead>Status</TableHead>
                <TableHead>Requested Date</TableHead>
                <TableHead>Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {returns.map((returnItem) => (
                <TableRow key={returnItem.id}>
                  <TableCell className="font-semibold">
                    {returnItem.returnNumber}
                  </TableCell>
                  <TableCell>#{returnItem.orderId}</TableCell>
                  <TableCell>{returnItem.reason}</TableCell>
                  <TableCell>₹{returnItem.refundAmount}</TableCell>
                  <TableCell>
                    <Badge className={getStatusColor(returnItem.status)}>
                      {returnItem.status}
                    </Badge>
                  </TableCell>
                  <TableCell>
                    {new Date(returnItem.requestedDate).toLocaleDateString()}
                  </TableCell>
                  <TableCell>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setSelectedReturn(returnItem)}
                    >
                      View Details
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>
      )}

      {selectedReturn && (
        <Card>
          <CardHeader>
            <CardTitle>Return Request Details</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <p className="text-sm text-gray-600">Return Number</p>
                <p className="font-semibold">{selectedReturn.returnNumber}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Order ID</p>
                <p className="font-semibold">#{selectedReturn.orderId}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Status</p>
                <Badge className={getStatusColor(selectedReturn.status)}>
                  {selectedReturn.status}
                </Badge>
              </div>
              <div>
                <p className="text-sm text-gray-600">Refund Amount</p>
                <p className="font-semibold">₹{selectedReturn.refundAmount}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Reason</p>
                <p className="font-semibold">{selectedReturn.reason}</p>
              </div>
              <div>
                <p className="text-sm text-gray-600">Requested Date</p>
                <p className="font-semibold">
                  {new Date(selectedReturn.requestedDate).toLocaleDateString()}
                </p>
              </div>
              {selectedReturn.approvalDate && (
                <div>
                  <p className="text-sm text-gray-600">Approval Date</p>
                  <p className="font-semibold">
                    {new Date(selectedReturn.approvalDate).toLocaleDateString()}
                  </p>
                </div>
              )}
              {selectedReturn.refundDate && (
                <div>
                  <p className="text-sm text-gray-600">Refund Date</p>
                  <p className="font-semibold">
                    {new Date(selectedReturn.refundDate).toLocaleDateString()}
                  </p>
                </div>
              )}
            </div>
            <Button variant="outline" onClick={() => setSelectedReturn(null)}>
              Close
            </Button>
          </CardContent>
        </Card>
      )}
    </div>
  );
}
