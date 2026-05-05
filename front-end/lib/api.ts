const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";

interface ApiError {
  message: string;
  status?: number;
  code?: string;
}

interface ApiResponse<T> {
  data: T;
  error?: ApiError;
  success: boolean;
}

interface ApiListResponse<T> {
  data: T[];
  error?: ApiError;
  success: boolean;
}

interface RequestOptions extends RequestInit {
  headers?: Record<string, string>;
}

class ApiClient {
  private baseURL: string;

  constructor(baseURL: string = API_BASE_URL) {
    this.baseURL = baseURL;
  }

  private getAuthToken(): string | null {
    if (typeof window === "undefined") return null;
    return localStorage.getItem("auth_token");
  }

  private async request<T>(
    endpoint: string,
    options: RequestOptions = {},
  ): Promise<T> {
    const url = `${this.baseURL}${endpoint}`;
    const token = this.getAuthToken();

    const headers: Record<string, string> = {
      "Content-Type": "application/json",
      ...options.headers,
    };

    if (token) {
      headers["Authorization"] = `Bearer ${token}`;
    }

    try {
      const response = await fetch(url, {
        ...options,
        headers,
      });

      if (response.status === 401) {
        localStorage.removeItem("auth_token");
        localStorage.removeItem("user");
        if (typeof window !== "undefined") {
          window.location.href = "/auth/login";
        }
      }

      if (!response.ok) {
        const error = await response.json().catch(() => ({
          message: response.statusText,
        }));
        throw {
          message: error.message || `HTTP ${response.status}`,
          status: response.status,
          code: error.code,
        } as ApiError;
      }

      const data = await response.json();
      return data;
    } catch (error: any) {
      if (error && typeof error === "object" && "message" in error) {
        throw error;
      }
      if (error instanceof Error) {
        throw {
          message: error.message,
          code: "NETWORK_ERROR",
        } as ApiError;
      }
      throw {
        message: "Unknown error",
        code: "NETWORK_ERROR",
      } as ApiError;
    }
  }

  async login(email: string, password: string) {
    return this.request("/users/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    });
  }

  async register(name: string, email: string, password: string) {
    return this.request("/users/signup", {
      method: "POST",
      body: JSON.stringify({ name, email, password }),
    });
  }

  async getCurrentUser(userId: string) {
    return this.request(`/users/${userId}`, { method: "GET" });
  }

  async updateUser(
    userId: string,
    data: { name: string; email: string; password: string },
  ) {
    return this.request(`/users/${userId}`, {
      method: "PUT",
      body: JSON.stringify(data),
    });
  }

  async getWallets() {
    return this.request(`/users/me/wallets`, { method: "GET" });
  }

  async getWalletById(walletId: string) {
    return this.request(`/wallet/id?id=${walletId}`, { method: "GET" });
  }

  async createWallet(name: string, budget: number, balance: number) {
    return this.request("/wallet", {
      method: "POST",
      body: JSON.stringify({ name, budget, balance }),
    });
  }

  async getTransactions() {
    return this.request("/users/me/transactions", { method: "GET" });
  }

  async getTransactionById(transactionId: string) {
    return this.request(`/transactions/${transactionId}`, { method: "GET" });
  }

  async createTransaction(
    amount: number,
    description: string,
    category: string,
    walletId: string,
    type: "income" | "expense" = "expense",
  ) {
    return this.request("/transactions", {
      method: "POST",
      body: JSON.stringify({
        amount,
        description,
        category,
        walletIds: [walletId],
        type,
      }),
    });
  }

  async updateTransaction(transactionId: string, data: Partial<any>) {
    return this.request(`/transactions/${transactionId}`, {
      method: "PUT",
      body: JSON.stringify(data),
    });
  }

  async deleteTransaction(transactionId: string) {
    return this.request(`/transactions/${transactionId}`, { method: "DELETE" });
  }

  async getCategories() {
    return this.request("/categories", { method: "GET" });
  }

  async getMyWalletInvites() {
    return this.request("/wallet/invites", { method: "GET" });
  }

  async createWalletInvite(data: { walletId: string; toUserEmail: string }) {
    return this.request("/wallet/invites", {
      method: "POST",
      body: JSON.stringify(data),
    });
  }

  async acceptWalletInvite(inviteId: string): Promise<{ message: string }> {
    return this.request<{ message: string }>(
      `/wallet/invites/${inviteId}/accept`,
      {
        method: "POST",
      },
    );
  }

  async declineWalletInvite(inviteId: string): Promise<{ message: string }> {
    return this.request<{ message: string }>(
      `/wallet/invites/${inviteId}/decline`,
      {
        method: "POST",
      },
    );
  }

  async deleteWallet(walletId: string) {
    return this.request(`/wallet/delete?id=${walletId}`, { method: "DELETE" });
  }

  async leaveWallet(walletId: string) {
    return this.request(`/wallet/leave?id=${walletId}`, { method: "PUT" });
  }

  async kickUserFromWallet(walletId: string, userEmail: string) {
    return this.request(`/wallet/kick`, {
      method: "PUT",
      body: JSON.stringify({ walletId, userEmail }),
    });
  }

  async updateBudget(walletId: string, budget: number) {
    return this.request("/wallet/budget", {
      method: "PUT",
      body: JSON.stringify({ id: walletId, budget: budget }),
    });
  }
}

export const api = new ApiClient();
