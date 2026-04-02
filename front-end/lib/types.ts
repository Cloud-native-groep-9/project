// User & Authentication
export interface User {
  id: string;
  name: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface LoginRequest {
  email: string;
  pw: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  pw: string;
}

// Wallet
export interface Wallet {
  id: string;
  name: string;
  budget: number;
}

export interface UserWallet {
  id: string;
  userId: string;
  walletId: string;
}

// Category
export interface Category {
  id: string;
  category: string;
}

// Transaction
export interface Transaction {
  id: string;
  amount: number;
  description: string;
  categoryId: string;
  type?: 'income' | 'expense';
}

export interface TransactionWallet {
  id: string;
  transactionId: string;
  walletId: string;
  dateTransaction: string;
}

// Extended types for display
export interface TransactionWithDetails extends Transaction {
  category?: Category;
  dateTransaction?: string;
  walletId?: string;
}

export interface WalletWithBalance extends Wallet {
  balance?: number;
  transactions?: TransactionWithDetails[];
}

export interface ApiError {
  message: string;
  status?: number;
  code?: string;
}

export interface PaginatedResponse<T> {
  data: T[];
  total: number;
  page: number;
  limit: number;
}

// API Request/Response envelopes
export interface ApiResponse<T> {
  data: T;
  error?: ApiError;
  success: boolean;
}

export interface ApiListResponse<T> {
  data: T[];
  error?: ApiError;
  success: boolean;
}
