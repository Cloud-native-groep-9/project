"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import Link from "next/link";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { api } from "@/lib/api";
import { WalletWithBalance, TransactionWithDetails } from "@/lib/types";
import { formatCurrency, formatDateShort } from "@/lib/formatting";

export default function WalletDetailsPage() {
  return (
    <ProtectedRoute>
      <WalletDetailsContent />
    </ProtectedRoute>
  );
}

function WalletDetailsContent() {
  const params = useParams();
  const walletId = params.id as string;

  const [wallet, setWallet] = useState<WalletWithBalance | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const loadWallet = async () => {
      try {
        setLoading(true);
        setError(null);

        const result = await api.getWalletById(walletId);
        setWallet(result as WalletWithBalance);
      } catch (err: any) {
        setError(err?.message || "Failed to load wallet");
      } finally {
        setLoading(false);
      }
    };

    if (walletId) {
      loadWallet();
    }
  }, [walletId]);

  if (loading) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">Loading wallet...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-red-500">{error}</div>
      </div>
    );
  }

  if (!wallet) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">No wallet found.</div>
      </div>
    );
  }

  const transactions = (wallet.transactions ?? []) as TransactionWithDetails[];

  return (
    <div className="min-h-screen bg-background p-4 sm:p-8">
      <div className="max-w-4xl mx-auto">
        <Link href="/wallets">
          <Button className="mb-6">
            Back to Wallets
          </Button>
        </Link>

        <div className="grid gap-6">
          <Card>
            <CardHeader>
              <CardTitle>{wallet.name}</CardTitle>
              <CardDescription>
                Wallet details and current balance
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
              <p className="text-muted-foreground">
                Budget: {formatCurrency(wallet.budget)}
              </p>
              <p className="text-muted-foreground">
                Current balance: {formatCurrency(wallet.balance ?? 0)}
              </p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Recent Transactions</CardTitle>
            </CardHeader>
            <CardContent>
              {transactions.length === 0 ? (
                <p className="text-muted-foreground">No transactions yet.</p>
              ) : (
                <div className="space-y-4">
                  {transactions.map((transaction) => (
                    <div
                      key={transaction.id}
                      className="flex items-center justify-between border-b border-border pb-3 last:border-0"
                    >
                      <div>
                        <p className="font-medium">{transaction.description}</p>
                        <p className="text-sm text-muted-foreground">
                          {transaction.category?.category ?? "-"} •{" "}
                          {transaction.dateTransaction
                            ? formatDateShort(transaction.dateTransaction)
                            : "-"}
                        </p>
                      </div>
                      <div className="font-semibold">
                        {formatCurrency(transaction.amount)}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
