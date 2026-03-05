import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Mail, ArrowLeft } from 'lucide-react';
import { toast } from 'sonner';
import { authAPI } from '../../../services/apiService';
import { ROUTES } from '../../../config';
import { Button } from '../../../components/ui/button';
import { Input } from '../../../components/ui/input';
import { Label } from '../../../components/ui/label';

const ForgotPassword: React.FC = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);
  const [email, setEmail] = useState('');
  const [emailSent, setEmailSent] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      await authAPI.sendOtp(email);
      toast.success('Password reset code sent to your email');
      setEmailSent(true);
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to send reset code');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="bg-white rounded-lg shadow-xl p-8 max-w-md w-full">
      <button
        onClick={() => navigate(-1)}
        className="flex items-center space-x-2 text-indigo-600 hover:text-indigo-700 mb-6"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>Back</span>
      </button>

      <h1 className="text-3xl font-bold text-center mb-2">Reset Password</h1>
      <p className="text-center text-gray-600 mb-8">
        {emailSent
          ? 'Check your email for a password reset code'
          : 'Enter your email to receive a password reset code'}
      </p>

      {!emailSent ? (
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <Label htmlFor="email">Email Address</Label>
            <div className="mt-2 relative">
              <Mail className="absolute left-3 top-3 w-5 h-5 text-gray-400" />
              <Input
                id="email"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                className="pl-10"
              />
            </div>
          </div>

          <Button
            type="submit"
            disabled={isLoading}
            className="w-full bg-indigo-600 hover:bg-indigo-700"
          >
            {isLoading ? 'Sending...' : 'Send Reset Code'}
          </Button>
        </form>
      ) : (
        <div className="space-y-6">
          <div>
            <Link
              to={ROUTES.RESET_PASSWORD.replace(':token', 'verify')}
              state={{ email }}
              className="block w-full px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-center rounded-lg transition font-semibold"
            >
              Proceed to Reset Password
            </Link>
          </div>

          <button
            onClick={() => {
              setEmailSent(false);
              setEmail('');
            }}
            className="w-full text-indigo-600 hover:text-indigo-700 font-semibold"
          >
            Use a different email
          </button>
        </div>
      )}

      <p className="text-center text-gray-600 mt-6">
        Remember your password?{' '}
        <Link
          to={ROUTES.LOGIN}
          className="text-indigo-600 hover:text-indigo-700 font-semibold"
        >
          Sign In
        </Link>
      </p>
    </div>
  );
};

export default ForgotPassword;
