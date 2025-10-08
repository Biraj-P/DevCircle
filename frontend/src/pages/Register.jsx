import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { authAPI } from '../services/api';
import Button from '../components/Button';
import Input from '../components/Input';
import Card from '../components/Card';
import { validateEmail, validatePassword, validateUsername, getPasswordStrength, debounce } from '../utils';

const Register = () => {
  const navigate = useNavigate();
  const { register, loading, error, clearError } = useAuth();
  
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    firstName: '',
    lastName: '',
    password: '',
    confirmPassword: ''
  });
  
  const [formErrors, setFormErrors] = useState({});
  const [availabilityChecks, setAvailabilityChecks] = useState({
    username: { checking: false, available: null },
    email: { checking: false, available: null }
  });
  const [passwordStrength, setPasswordStrength] = useState(null);
  
  // Debounced availability checks
  const checkUsernameAvailability = debounce(async (username) => {
    if (!username || !validateUsername(username)) return;
    
    setAvailabilityChecks(prev => ({
      ...prev,
      username: { checking: true, available: null }
    }));
    
    try {
      const response = await authAPI.checkUsername(username);
      setAvailabilityChecks(prev => ({
        ...prev,
        username: { checking: false, available: response.available }
      }));
    } catch (error) {
      setAvailabilityChecks(prev => ({
        ...prev,
        username: { checking: false, available: null }
      }));
    }
  }, 500);
  
  const checkEmailAvailability = debounce(async (email) => {
    if (!email || !validateEmail(email)) return;
    
    setAvailabilityChecks(prev => ({
      ...prev,
      email: { checking: true, available: null }
    }));
    
    try {
      const response = await authAPI.checkEmail(email);
      setAvailabilityChecks(prev => ({
        ...prev,
        email: { checking: false, available: response.available }
      }));
    } catch (error) {
      setAvailabilityChecks(prev => ({
        ...prev,
        email: { checking: false, available: null }
      }));
    }
  }, 500);
  
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    
    // Clear errors when user starts typing
    if (formErrors[name]) {
      setFormErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
    if (error) {
      clearError();
    }
    
    // Check availability for username and email
    if (name === 'username') {
      checkUsernameAvailability(value);
    } else if (name === 'email') {
      checkEmailAvailability(value);
    }
    
    // Update password strength
    if (name === 'password') {
      setPasswordStrength(getPasswordStrength(value));
    }
  };
  
  const validateForm = () => {
    const errors = {};
    
    if (!formData.username.trim()) {
      errors.username = 'Username is required';
    } else if (!validateUsername(formData.username)) {
      errors.username = 'Username must be 3-30 characters and contain only letters, numbers, and underscores';
    } else if (availabilityChecks.username.available === false) {
      errors.username = 'Username is already taken';
    }
    
    if (!formData.email.trim()) {
      errors.email = 'Email is required';
    } else if (!validateEmail(formData.email)) {
      errors.email = 'Please enter a valid email address';
    } else if (availabilityChecks.email.available === false) {
      errors.email = 'Email is already registered';
    }
    
    if (!formData.firstName.trim()) {
      errors.firstName = 'First name is required';
    }
    
    if (!formData.lastName.trim()) {
      errors.lastName = 'Last name is required';
    }
    
    if (!formData.password) {
      errors.password = 'Password is required';
    } else if (!validatePassword(formData.password)) {
      errors.password = 'Password must be at least 8 characters with uppercase, lowercase, and number';
    }
    
    if (!formData.confirmPassword) {
      errors.confirmPassword = 'Please confirm your password';
    } else if (formData.password !== formData.confirmPassword) {
      errors.confirmPassword = 'Passwords do not match';
    }
    
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) return;
    
    // Check if availability checks are still pending
    if (availabilityChecks.username.checking || availabilityChecks.email.checking) {
      return;
    }
    
    try {
      await register(formData);
      navigate('/dashboard', { replace: true });
    } catch (error) {
      // Error is handled by the auth context
    }
  };
  
  const getAvailabilityIcon = (field) => {
    const check = availabilityChecks[field];
    if (check.checking) {
      return <span className="text-gray-400">Checking...</span>;
    }
    if (check.available === true) {
      return <span className="text-green-500">✓ Available</span>;
    }
    if (check.available === false) {
      return <span className="text-red-500">✗ Not available</span>;
    }
    return null;
  };
  
  const getPasswordStrengthColor = () => {
    if (!passwordStrength) return 'bg-gray-200';
    const colors = {
      red: 'bg-red-500',
      yellow: 'bg-yellow-500',
      green: 'bg-green-500'
    };
    return colors[passwordStrength.color] || 'bg-gray-200';
  };
  
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8">
        <div className="text-center">
          <h1 className="text-3xl font-bold text-gray-900 dark:text-white">
            DevCircle
          </h1>
          <h2 className="mt-6 text-2xl font-semibold text-gray-900 dark:text-white">
            Create your account
          </h2>
          <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
            Already have an account?{' '}
            <Link 
              to="/login" 
              className="font-medium text-primary-600 hover:text-primary-500 dark:text-primary-400"
            >
              Sign in
            </Link>
          </p>
        </div>
        
        <Card>
          <Card.Content className="pt-6">
            <form onSubmit={handleSubmit} className="space-y-6">
              {error && (
                <div className="bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-md p-4">
                  <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
                </div>
              )}
              
              <div className="grid grid-cols-2 gap-4">
                <Input
                  name="firstName"
                  type="text"
                  label="First Name"
                  value={formData.firstName}
                  onChange={handleInputChange}
                  error={formErrors.firstName}
                  placeholder="John"
                  required
                />
                
                <Input
                  name="lastName"
                  type="text"
                  label="Last Name"
                  value={formData.lastName}
                  onChange={handleInputChange}
                  error={formErrors.lastName}
                  placeholder="Doe"
                  required
                />
              </div>
              
              <div>
                <Input
                  name="username"
                  type="text"
                  label="Username"
                  value={formData.username}
                  onChange={handleInputChange}
                  error={formErrors.username}
                  placeholder="johndoe"
                  required
                />
                {formData.username && (
                  <div className="mt-1 text-sm">
                    {getAvailabilityIcon('username')}
                  </div>
                )}
              </div>
              
              <div>
                <Input
                  name="email"
                  type="email"
                  label="Email"
                  value={formData.email}
                  onChange={handleInputChange}
                  error={formErrors.email}
                  placeholder="john@example.com"
                  required
                />
                {formData.email && (
                  <div className="mt-1 text-sm">
                    {getAvailabilityIcon('email')}
                  </div>
                )}
              </div>
              
              <div>
                <Input
                  name="password"
                  type="password"
                  label="Password"
                  value={formData.password}
                  onChange={handleInputChange}
                  error={formErrors.password}
                  placeholder="Create a strong password"
                  required
                />
                {formData.password && passwordStrength && (
                  <div className="mt-2">
                    <div className="flex items-center justify-between text-sm">
                      <span className="text-gray-600 dark:text-gray-400">Password strength:</span>
                      <span className={`font-medium ${passwordStrength.color === 'green' ? 'text-green-600' : passwordStrength.color === 'yellow' ? 'text-yellow-600' : 'text-red-600'}`}>
                        {passwordStrength.label}
                      </span>
                    </div>
                    <div className="mt-1 w-full bg-gray-200 rounded-full h-2">
                      <div 
                        className={`h-2 rounded-full transition-all duration-300 ${getPasswordStrengthColor()}`}
                        style={{ width: `${(passwordStrength.score / 6) * 100}%` }}
                      />
                    </div>
                  </div>
                )}
              </div>
              
              <Input
                name="confirmPassword"
                type="password"
                label="Confirm Password"
                value={formData.confirmPassword}
                onChange={handleInputChange}
                error={formErrors.confirmPassword}
                placeholder="Confirm your password"
                required
              />
              
              <Button
                type="submit"
                className="w-full"
                loading={loading}
                disabled={loading || availabilityChecks.username.checking || availabilityChecks.email.checking}
              >
                Create Account
              </Button>
            </form>
          </Card.Content>
        </Card>
        
        <div className="text-center text-sm text-gray-600 dark:text-gray-400">
          <p>
            By creating an account, you agree to our{' '}
            <Link to="/terms" className="text-primary-600 hover:text-primary-500 dark:text-primary-400">
              Terms of Service
            </Link>{' '}
            and{' '}
            <Link to="/privacy" className="text-primary-600 hover:text-primary-500 dark:text-primary-400">
              Privacy Policy
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Register;