"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { api } from "@/lib/api";
import { formatCurrency } from "@/lib/formatting";

type Transaction = {
  id: string;
  amount: number;
  description: string;
  category: string;
  type?: "income" | "expense";
  transactionDate?: string;
  walletIds?: string[];
};

type Wallet = {
  id: string;
  name: string;
  budget: number;
  balance?: number;
  userEmails?: string[];
  transactions?: Transaction[];
};

function isThisMonth(dateString?: string) {
  if (!dateString) return false;

  const date = new Date(dateString);
  const now = new Date();

  return (
    date.getMonth() === now.getMonth() &&
    date.getFullYear() === now.getFullYear()
  );
}

export default function WalletsPage() {
  const [wallets, setWallets] = useState<Wallet[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const loadWallets = async () => {
      try {
        setLoading(true);
        setError(null);

        const result = await api.getWallets();
        setWallets((result ?? []) as Wallet[]);
      } catch (err: any) {
        setError(err?.message || "Failed to load wallets");
      } finally {
        setLoading(false);
      }
    };

    loadWallets();
  }, []);

  if (loading) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            My Wallets
          </h1>
          <p className="text-muted-foreground">Loading wallets...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            My Wallets
          </h1>
          <p className="text-red-500">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">My Wallets</h1>
            <p className="text-muted-foreground mt-1">
              Manage and track your accounts
            </p>
          </div>
          <Link href="/wallets/create">
            <Button size="lg">Create Wallet</Button>
          </Link>
        </div>

        {wallets.length === 0 ? (
          <div className="rounded-lg border border-border p-6 text-muted-foreground">
            No wallets found.
          </div>
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {wallets.map((wallet) => {
              const monthlySpent = (wallet.transactions ?? [])
                .filter(
                  (tx) => tx.amount < 0 && isThisMonth(tx.transactionDate),
                )
                .reduce((sum, tx) => sum + Math.abs(tx.amount), 0);

              const spentPercentage =
                wallet.budget > 0
                  ? Math.min((monthlySpent / wallet.budget) * 100, 100)
                  : 0;

              return (
                <Card key={wallet.id} className="p-4">
                  <h3 className="text-xl font-semibold text-foreground mb-1">
                    {wallet.name}
                  </h3>

                  <p className="text-sm text-muted-foreground mb-3">
                    Budget: {formatCurrency(wallet.budget)}
                  </p>

                  <div className="mb-3">
                    <div className="flex items-center justify-between">
                      <span className="text-muted-foreground">Balance</span>
                      <span className="font-medium text-foreground">
                        {formatCurrency(wallet.balance ?? 0)}
                      </span>
                    </div>

                    <div className="flex items-center justify-between text-sm text-muted-foreground mt-1">
                      <span>This month spent</span>
                      <span>{formatCurrency(monthlySpent)}</span>
                    </div>

                    <div className="w-full bg-secondary rounded-full h-1.5 mt-2">
                      <div
                        className="h-1.5 rounded-full bg-primary transition-all"
                        style={{ width: `${spentPercentage}%` }}
                      />
                    </div>
                  </div>

                  <Link href={`/wallets/get?id=${wallet.id}`}>
                    <Button variant="outline" className="w-full h-9">
                      View Details
                    </Button>
                  </Link>
                </Card>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
