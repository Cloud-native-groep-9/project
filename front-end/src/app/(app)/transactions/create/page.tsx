"use client";

import { useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import { TransactionForm } from "@/components/TransactionForm";
import { useApiMutation } from "@/hooks/useApi";
import { api } from "@/lib/api";
import { Wallet } from "@/lib/types";
import { toast } from "sonner";

type CreateTransactionInput = {
  amount: number;
  description: string;
  category: string;
  type: "income" | "expense";
  walletId: string;
};

let walletsRequest: Promise<Wallet[]> | null = null;

function loadWalletsOnce() {
  if (!walletsRequest) {
    walletsRequest = Promise.resolve(
      api.getWallets() as Promise<Wallet[]>,
    ).finally(() => {
      walletsRequest = null;
    });
  }

  return walletsRequest;
}

export default function CreateTransactionPage() {
  return (
    <ProtectedRoute>
      <CreateTransactionContent />
    </ProtectedRoute>
  );
}

function CreateTransactionContent() {
  const params = useSearchParams();
  const walletId = params.get("id");

  const router = useRouter();
  const [wallets, setWallets] = useState<Wallet[]>([]);
  const [walletsLoading, setWalletsLoading] = useState(true);
  const [walletsError, setWalletsError] = useState<string | null>(null);

  useEffect(() => {
    let isActive = true;

    const fetchWallets = async () => {
      try {
        setWalletsLoading(true);
        setWalletsError(null);

        const result = await loadWalletsOnce();
        const normalizedWallets = Array.isArray(result) ? result : [];

        if (isActive) {
          setWallets(normalizedWallets);
        }
      } catch (error: any) {
        if (isActive) {
          setWalletsError(error?.message || "Failed to load wallets.");
        }
      } finally {
        if (isActive) {
          setWalletsLoading(false);
        }
      }
    };

    fetchWallets();

    return () => {
      isActive = false;
    };
  }, []);

  const { execute: createTransaction, loading: createLoading } = useApiMutation(
    async (data: CreateTransactionInput) => {
      return api.createTransaction(
        data.amount,
        data.description,
        data.category,
        data.walletId,
        data.type,
      );
    },
    {
      onSuccess: () => {
        toast.success("Transaction added successfully!");
        router.push("/transactions");
      },
    },
  );

  const handleSubmit = async (data: CreateTransactionInput) => {
    await createTransaction(data);
  };

  if (walletsLoading) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">Loading wallets...</div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background p-6 sm:p-8">
      <div className="max-w-7xl mx-auto">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-foreground">
            Add Transaction
          </h1>
          <p className="text-muted-foreground mt-1">
            Record a new income or expense
          </p>
        </div>

        {walletsError ? (
          <div className="rounded-lg border border-border p-4 text-red-500">
            Failed to load wallets.
          </div>
        ) : wallets.length === 0 ? (
          <div className="rounded-lg border border-border p-4 text-muted-foreground">
            No wallets found.
          </div>
        ) : (
          <TransactionForm
            wallets={wallets}
            onSubmit={handleSubmit}
            isLoading={createLoading}
            startWalletId={walletId || ""}
          />
        )}
      </div>
    </div>
  );
}
