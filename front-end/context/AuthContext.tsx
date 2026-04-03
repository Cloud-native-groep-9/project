"use client";

import {
  createContext,
  useContext,
  useState,
  useEffect,
  useCallback,
  ReactNode,
} from "react";
import { api } from "@/lib/api";

interface User {
  id: string;
  name: string;
  email: string;
}

interface ApiError {
  message: string;
  status?: number;
  code?: string;
}

interface AuthContextType {
  user: User | null;
  token: string | null;
  loading: boolean;
  error: ApiError | null;
  login: (email: string, password: string) => Promise<void>;
  register: (name: string, email: string, password: string) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<ApiError | null>(null);

  // Initialize auth from localStorage
  useEffect(() => {
    const storedToken = localStorage.getItem("auth_token");
    const storedUser = localStorage.getItem("user");

    if (storedToken && storedUser) {
      try {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      } catch (err) {
        localStorage.removeItem("auth_token");
        localStorage.removeItem("user");
      }
    }
    setLoading(false);
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    setLoading(true);
    setError(null);
    try {
      // Demo credentials for testing without backend
      // if (email === 'demo@example.com' && password === 'demo123') {
      //   const mockUser: User = {
      //     id: '1',
      //     name: 'Demo User',
      //     email: 'demo@example.com',
      //   };
      //   const mockToken = 'demo-token-123';
      //   localStorage.setItem('auth_token', mockToken);
      //   localStorage.setItem('user', JSON.stringify(mockUser));
      //   setToken(mockToken);
      //   setUser(mockUser);
      //   setLoading(false);
      //   return;
      // }

      // Try real API if backend is configured
      const response: any = await api.login(email, password);
      const payload = response?.data ?? response;

      if (payload?.token) {
        const user = {
          id: payload.userId ?? payload.user?.id,
          name: payload.name ?? payload.user?.name,
          email: payload.email ?? payload.user?.email,
        };

        localStorage.setItem("auth_token", payload.token);
        localStorage.setItem("user", JSON.stringify(user));
        setToken(payload.token);
        setUser(user);
      } else {
        throw { message: "Invalid response from server" };
      }
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError);
      throw apiError;
    } finally {
      setLoading(false);
    }
  }, []);

  const register = useCallback(
    async (name: string, email: string, password: string) => {
      setLoading(true);
      setError(null);
      try {
        const response: any = await api.register(name, email, password);

        if (response.data && response.data.token) {
          const { token, user } = response.data;
          localStorage.setItem("auth_token", token);
          localStorage.setItem("user", JSON.stringify(user));
          setToken(token);
          setUser(user);
        } else {
          throw { message: "Invalid response from server" };
        }
      } catch (err) {
        const apiError = err as ApiError;
        setError(apiError);
        throw apiError;
      } finally {
        setLoading(false);
      }
    },
    [],
  );

  const logout = useCallback(() => {
    localStorage.removeItem("auth_token");
    localStorage.removeItem("user");
    setToken(null);
    setUser(null);
    setError(null);
  }, []);

  const value: AuthContextType = {
    user,
    token,
    loading,
    error,
    login,
    register,
    logout,
    isAuthenticated: !!token && !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
