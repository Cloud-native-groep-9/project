'use client';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { formatCurrency } from '@/lib/formatting';

interface WalletBudget {
  name: string;
  spent: number;
  budget: number;
  percentage: number;
}

interface BudgetStatusProps {
  wallets: WalletBudget[];
}

export function BudgetStatus({ wallets }: BudgetStatusProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Budget Status</CardTitle>
        <CardDescription>Spending vs budget limits</CardDescription>
      </CardHeader>
      <CardContent>
        {wallets.length === 0 ? (
          <div className="text-center py-8 text-muted-foreground">
            No wallets with budget limits
          </div>
        ) : (
          <div className="space-y-6">
            {wallets.map((wallet) => (
              <div key={wallet.name}>
                <div className="flex items-center justify-between mb-2">
                  <p className="font-medium text-foreground">{wallet.name}</p>
                  <p className="text-sm text-muted-foreground">
                    {formatCurrency(wallet.spent)} / {formatCurrency(wallet.budget)}
                  </p>
                </div>
                <div className="w-full bg-secondary rounded-full h-3 overflow-hidden">
                  <div
                    className={`h-full ${
                      wallet.percentage > 100 ? 'bg-destructive' : 'bg-primary'
                    } transition-all`}
                    style={{ width: `${Math.min(wallet.percentage, 100)}%` }}
                  />
                </div>
                <p className="text-xs text-muted-foreground mt-1">
                  {wallet.percentage > 100
                    ? `Over by ${formatCurrency(wallet.spent - wallet.budget)}`
                    : `${Math.round(wallet.percentage)}% used`}
                </p>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
}
