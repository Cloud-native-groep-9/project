'use client';

import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';

export default function WalletsPage() {
  const mockWallets = [
    { id: '1', name: 'Checking Account', budget: 5000, balance: 3200 },
    { id: '2', name: 'Savings Account', budget: 10000, balance: 5800 },
  ];

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-6xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">My Wallets</h1>
            <p className="text-muted-foreground mt-1">Manage and track your accounts</p>
          </div>
          <Link href="/wallets/create">
            <Button size="lg">Create Wallet</Button>
          </Link>
        </div>

        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {mockWallets.map((wallet) => (
            <Card key={wallet.id} className="p-6">
              <h3 className="text-lg font-semibold text-foreground mb-2">{wallet.name}</h3>
              <p className="text-sm text-muted-foreground mb-4">Budget: ${wallet.budget}</p>
              <div className="mb-4">
                <p className="text-2xl font-bold text-foreground">${wallet.balance}</p>
                <div className="w-full bg-secondary rounded-full h-2 mt-2">
                  <div
                    className="h-2 rounded-full bg-primary transition-all"
                    style={{ width: `${(wallet.balance / wallet.budget) * 100}%` }}
                  />
                </div>
              </div>
              <Link href={`/wallets/${wallet.id}`}>
                <Button variant="outline" className="w-full">
                  View Details
                </Button>
              </Link>
            </Card>
          ))}
        </div>
      </div>
    </div>
  );
}
