'use client';

import { useParams } from 'next/navigation';
import { useState, useEffect } from 'react';
import { ProtectedRoute } from '@/components/ProtectedRoute';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { useApi } from '@/hooks/useApi';
import { api } from '@/lib/api';
import { WalletWithBalance } from '@/lib/types';
import { formatCurrency } from '@/lib/formatting';
import Link from 'next/link';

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

  const { execute: fetchWallet, loading } = useApi(
    () => api.getTransactions(walletId),
    {
      onSuccess: (data) => {
        // For now, we'll just show the wallet structure
        // In a real app, we'd also fetch the wallet details separately
      },
    }
  );

  useEffect(() => {
    fetchWallet();
  }, [walletId]);

  if (loading) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">Loading wallet...</div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background p-4 sm:p-8">
      <div className="max-w-4xl mx-auto">
        <Link href="/wallets">
          <Button variant="ghost" className="mb-6">
            ← Back to Wallets
          </Button>
        </Link>

        <div className="grid gap-6">
          <Card>
            <CardHeader>
              <CardTitle>Wallet Details</CardTitle>
              <CardDescription>View and manage your wallet information</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <p className="text-muted-foreground">
                  Wallet transactions will be displayed here. Integrate with your backend to fetch transaction data.
                </p>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Recent Transactions</CardTitle>
            </CardHeader>
            <CardContent>
              <p className="text-muted-foreground">No transactions yet.</p>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
