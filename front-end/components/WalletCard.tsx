'use client';

import Link from 'next/link';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { WalletWithBalance } from '@/lib/types';
import { formatCurrency } from '@/lib/formatting';

interface WalletCardProps {
  wallet: WalletWithBalance;
  onDelete?: (id: string) => void;
  isDeleting?: boolean;
}

export function WalletCard({ wallet, onDelete, isDeleting = false }: WalletCardProps) {
  const balance = wallet.balance ?? 0;
  const budgetUtilization = wallet.budget > 0 ? (balance / wallet.budget) * 100 : 0;
  const budgetExceeded = balance > wallet.budget;

  return (
    <Card className="hover:shadow-lg transition-shadow">
      <CardHeader>
        <div className="flex items-start justify-between">
          <div className="flex-1">
            <CardTitle className="text-lg">{wallet.name}</CardTitle>
            <p className="text-sm text-muted-foreground mt-1">
              Budget: {formatCurrency(wallet.budget)}
            </p>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div>
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm font-medium">Current Balance</span>
            <span className={`text-lg font-bold ${budgetExceeded ? 'text-destructive' : ''}`}>
              {formatCurrency(balance)}
            </span>
          </div>
          <div className="w-full bg-secondary rounded-full h-2 overflow-hidden">
            <div
              className={`h-full ${budgetExceeded ? 'bg-destructive' : 'bg-primary'} transition-all`}
              style={{ width: `${Math.min(budgetUtilization, 100)}%` }}
            />
          </div>
          <p className="text-xs text-muted-foreground mt-1">
            {budgetExceeded
              ? `Over budget by ${formatCurrency(balance - wallet.budget)}`
              : `${Math.round(budgetUtilization)}% of budget used`}
          </p>
        </div>

        <div className="flex gap-2 pt-2">
          <Link href={`/wallets/${wallet.id}`} className="flex-1">
            <Button variant="outline" className="w-full">
              View
            </Button>
          </Link>
          <Link href={`/wallets/${wallet.id}/edit`} className="flex-1">
            <Button variant="outline" className="w-full">
              Edit
            </Button>
          </Link>
          {onDelete && (
            <Button
              variant="outline"
              className="flex-1 text-destructive hover:bg-destructive/10"
              onClick={() => onDelete(wallet.id)}
              disabled={isDeleting}
            >
              Delete
            </Button>
          )}
        </div>
      </CardContent>
    </Card>
  );
}
