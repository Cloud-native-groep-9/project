"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { api } from "@/lib/api";
import { formatCurrency } from "@/lib/formatting";

type Wallet = {
  id: string;
  name: string;
  budget: number;
  balance?: number;
};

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
            {wallets.map((wallet) => (
              <Card key={wallet.id} className="p-6">
                <h3 className="text-lg font-semibold text-foreground mb-2">
                  {wallet.name}
                </h3>
                <p className="text-sm text-muted-foreground mb-4">
                  Budget: {formatCurrency(wallet.budget)}
                </p>
                <p className="text-sm text-muted-foreground mb-4">
                  Current balance: {formatCurrency(wallet.balance ?? 0)}
                </p>
                <div className="mb-4">
                  <p className="text-2xl font-bold text-foreground">
                    {formatCurrency(wallet.balance ?? 0)}
                  </p>
                  <div className="w-full bg-secondary rounded-full h-2 mt-2">
                    <div
                      className="h-2 rounded-full bg-primary transition-all"
                      style={{
                        width: `${Math.min(
                          ((wallet.balance ?? 0) / wallet.budget) * 100,
                          100,
                        )}%`,
                      }}
                    />
                  </div>
                </div>
                <Link href={`/wallets/get?id=${wallet.id}`}>
                  <Button variant="outline" className="w-full">
                    View Details
                  </Button>
                </Link>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
