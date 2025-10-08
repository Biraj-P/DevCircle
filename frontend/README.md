# DevCircle Frontend

A modern React frontend for the DevCircle collaborative coding platform, built with Vite, TypeScript support, and Tailwind CSS.

## 🚀 Features

### Authentication System
- **User Registration** with real-time validation
- **User Login** with JWT token management
- **Password Strength Indicators**
- **Username/Email Availability Checking**
- **Automatic Token Refresh**
- **Protected Routes** with role-based access

### User Interface
- **Modern Design** with Tailwind CSS
- **Dark/Light Theme Support**
- **Responsive Layout** for all devices
- **Loading States** and error handling
- **Accessible Components** with proper ARIA labels

### Dashboard
- **User Statistics** overview
- **Recent Projects** display
- **Quick Actions** for common tasks
- **Activity Timeline**
- **Project Management** interface

## 🛠️ Technology Stack

- **React 18** - Frontend framework
- **Vite** - Build tool and dev server
- **Tailwind CSS** - Utility-first CSS framework
- **React Router DOM** - Client-side routing
- **Axios** - HTTP client for API calls
- **Lucide React** - Modern icon library
- **Headless UI** - Unstyled accessible components

## 📁 Project Structure

```
src/
├── components/          # Reusable UI components
│   ├── Button.jsx       # Custom button component
│   ├── Input.jsx        # Input with validation
│   ├── Card.jsx         # Card component with variants
│   ├── LoadingSpinner.jsx # Loading states
│   └── ProtectedRoute.jsx # Route protection
├── pages/               # Page components
│   ├── Login.jsx        # Login page
│   ├── Register.jsx     # Registration page
│   └── Dashboard.jsx    # Main dashboard
├── contexts/            # React contexts
│   └── AuthContext.jsx  # Authentication state
├── services/            # API services
│   └── api.js           # Axios configuration and API calls
├── hooks/               # Custom React hooks
│   └── useApi.js        # API call hooks
├── utils/               # Utility functions
│   └── index.js         # Validation, formatting, etc.
└── App.jsx              # Main app component
```

## 🔧 Setup and Installation

### Prerequisites
- Node.js 18+ 
- npm or yarn
- DevCircle backend running on port 8080

### Installation

1. **Clone and navigate to frontend directory**
   ```bash
   cd e:/Personal/DevCircle/frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start development server**
   ```bash
   npm run dev
   ```

4. **Open browser**
   Navigate to `http://localhost:5174` (or the port shown in terminal)

### Build for Production

```bash
npm run build
```

## 🔌 API Integration

### Backend Connection
The frontend connects to the Spring Boot backend running on `http://localhost:8080/api`

### Authentication Flow
1. User logs in → receives JWT access token and refresh token
2. Tokens stored in localStorage
3. Axios interceptor adds Bearer token to requests
4. Automatic token refresh on 401 responses
5. Redirect to login on refresh failure

### API Endpoints Used
- `POST /auth/login` - User authentication
- `POST /auth/register` - User registration
- `POST /auth/refresh-token` - Token refresh
- `GET /auth/check-username/:username` - Username availability
- `GET /auth/check-email/:email` - Email availability
- `GET /users/me` - Current user profile
- `PUT /users/me` - Update user profile

## 🎨 UI Components

### Button Component
```jsx
<Button variant="primary" size="md" loading={false}>
  Click me
</Button>
```

**Variants:** `primary`, `secondary`, `outline`, `ghost`, `destructive`, `link`
**Sizes:** `sm`, `md`, `lg`, `icon`

### Input Component
```jsx
<Input
  label="Email"
  type="email"
  error={error}
  helperText="Enter your email address"
  required
/>
```

### Card Component
```jsx
<Card>
  <Card.Header>
    <Card.Title>Title</Card.Title>
    <Card.Description>Description</Card.Description>
  </Card.Header>
  <Card.Content>Content here</Card.Content>
  <Card.Footer>Footer actions</Card.Footer>
</Card>
```

## 🔐 Authentication Context

The `AuthContext` provides:

```jsx
const {
  user,           // Current user object
  loading,        // Loading state
  error,          // Error messages
  isAuthenticated, // Boolean auth status
  login,          // Login function
  register,       // Register function
  logout,         // Logout function
  updateUser,     // Update user data
  clearError,     // Clear error state
  isAdmin,        // Admin role check
  isModerator,    // Moderator role check
  isUser          // User role check
} = useAuth();
```

## 🚦 Routing

### Public Routes
- `/login` - Login page
- `/register` - Registration page

### Protected Routes
- `/dashboard` - Main dashboard (requires authentication)
- `/` - Redirects to dashboard

### Route Protection
```jsx
<ProtectedRoute requiredRole="ADMIN">
  <AdminPanel />
</ProtectedRoute>
```

## 🎯 Form Validation

### Real-time Validation
- **Email format** validation
- **Password strength** indicators
- **Username format** checking
- **Availability checks** for username/email
- **Password confirmation** matching

### Validation Rules
- **Username:** 3-30 characters, alphanumeric + underscores
- **Email:** Valid email format
- **Password:** 8+ characters, uppercase, lowercase, number
- **Names:** Required fields

## 🌙 Theme Support

### Theme Toggle
```jsx
import { toggleTheme, setTheme, getTheme } from './utils';

// Toggle between light/dark
const newTheme = toggleTheme();

// Set specific theme
setTheme('dark');

// Get current theme
const currentTheme = getTheme();
```

### CSS Classes
- Use `dark:` prefix for dark mode styles
- Theme persisted in localStorage
- Automatic system preference detection

## 📱 Responsive Design

### Breakpoints (Tailwind CSS)
- **sm:** 640px and up
- **md:** 768px and up
- **lg:** 1024px and up
- **xl:** 1280px and up

### Mobile-First Design
All components are designed mobile-first with responsive breakpoints.

## 🎉 Success Metrics

✅ **Authentication System** - Complete login/register flow
✅ **Responsive Design** - Mobile-first approach
✅ **API Integration** - Backend connectivity
✅ **Form Validation** - Real-time validation
✅ **Theme Support** - Dark/light mode
✅ **Route Protection** - Security implementation
✅ **Error Handling** - User-friendly errors
✅ **Loading States** - Better UX

The frontend is now ready for integration with the collaborative coding features!

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.
