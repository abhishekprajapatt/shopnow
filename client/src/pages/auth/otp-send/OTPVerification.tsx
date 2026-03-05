import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { Mail } from 'lucide-react';
import { toast } from 'sonner';
import { authAPI } from '../../../services/apiService';
import { ROUTES } from '../../../config';
import { Button } from '../../../components/ui/button';
import { Input } from '../../../components/ui/input';
import { Label } from '../../../components/ui/label';

const OTPVerification: React.FC = () => {
  const navigate = useNavigate();
  const { state } = useLocation();
  const [isLoading, setIsLoading] = useState(false);
  const [otp, setOtp] = useState('');
  const [email, setEmail] = useState(state?.email || '');
  const [timer, setTimer] = useState(60);
  const [canResend, setCanResend] = useState(false);

  useEffect(() => {
    if (timer > 0) {
      const interval = setTimeout(() => setTimer(timer - 1), 1000);
      return () => clearTimeout(interval);
    } else if (timer === 0) {
      setCanResend(true);
    }
  }, [timer]);

  const handleVerifyOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      await authAPI.verifyOtp(email, otp);
      toast.success('Email verified successfully!');
      navigate(ROUTES.LOGIN);
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'OTP verification failed');
    } finally {
      setIsLoading(false);
    }
  };

  const handleResendOtp = async () => {
    setIsLoading(true);

    try {
      await authAPI.sendOtp(email);
      toast.success('OTP sent to your email');
      setTimer(60);
      setCanResend(false);
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to resend OTP');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="bg-white rounded-lg shadow-xl p-8 max-w-md w-full">
      <h1 className="text-3xl font-bold text-center mb-2">Verify Email</h1>
      <p className="text-center text-gray-600 mb-8">
        We've sent a verification code to your email
      </p>

      <form onSubmit={handleVerifyOtp} className="space-y-6">
        <div>
          <Label htmlFor="email">Email Address</Label>
          <div className="mt-2 relative">
            <Mail className="absolute left-3 top-3 w-5 h-5 text-gray-400" />
            <Input
              id="email"
              type="email"
              placeholder="you@example.com"
              value={email}
              onChange={(e: any) => setEmail(e.target.value)}
              required
              className="pl-10"
            />
          </div>
        </div>

        <div>
          <Label htmlFor="otp">Verification Code</Label>
          <Input
            id="otp"
            placeholder="Enter 6-digit code"
            value={otp}
            onChange={(e: any) =>
              setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))
            }
            maxLength={6}
            required
            className="text-center text-2xl tracking-widest"
          />
        </div>

        <div className="text-center text-sm text-gray-600">
          {!canResend ? (
            <p>Resend code in {timer}s</p>
          ) : (
            <button
              type="button"
              onClick={handleResendOtp}
              disabled={isLoading}
              className="text-indigo-600 hover:text-indigo-700 font-semibold"
            >
              Resend Code
            </button>
          )}
        </div>

        <Button
          type="submit"
          disabled={isLoading || otp.length !== 6}
          className="w-full bg-indigo-600 hover:bg-indigo-700"
        >
          {isLoading ? 'Verifying...' : 'Verify Email'}
        </Button>
      </form>
    </div>
  );
};

export default OTPVerification;
