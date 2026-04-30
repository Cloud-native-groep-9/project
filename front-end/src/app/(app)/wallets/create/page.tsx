"use client";

import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import { WalletForm } from "@/components/WalletForm";
import { useApiMutation } from "@/hooks/useApi";
import { api } from "@/lib/api";
import { toast } from "sonner";

export default function CreateWalletPage() {
  return (
    <ProtectedRoute>
      <CreateWalletContent />
    </ProtectedRoute>
  );
}

function CreateWalletContent() {
  const router = useRouter();
  const { user } = useAuth();

  const { execute: createWallet, loading } = useApiMutation(
    async (data: { name: string; budget: number; balance: number }) => {
      if (!user) {
        throw new Error("User not authenticated");
      }

      return await api.createWallet(data.name, data.budget, data.balance);
    },
    {
      onSuccess: () => {
        toast.success("Wallet created successfully!");
        router.push("/wallets");
      },
    },
  );

  const handleSubmit = async (data: {
    name: string;
    budget: number;
    balance: number;
  }) => {
    await createWallet(data);
  };

  return (
    <div className="min-h-screen bg-background p-6 sm:p-8">
      <div className="max-w-7xl mx-auto">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-foreground">Create Wallet</h1>
          <p className="text-muted-foreground mt-1">
            Add a new wallet to start tracking your finances
          </p>
        </div>
        <WalletForm onSubmit={handleSubmit} isLoading={loading} />
      </div>
    </div>
  );
}
