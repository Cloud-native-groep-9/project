'use client';

import { Card } from '@/components/ui/card';
import { formatCurrency } from '@/lib/formatting';

interface DashboardStatsProps {
  totalBalance: number;
  monthlyIncome: number;
  monthlyExpense: number;
  walletCount: number;
}

export function DashboardStats({
  totalBalance,
  monthlyIncome,
  monthlyExpense,
  walletCount,
}: DashboardStatsProps) {
  return (
    <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
      <Card className="p-6">
        <div className="text-sm text-muted-foreground mb-2">Total Balance</div>
        <div className="text-2xl font-bold text-foreground">{formatCurrency(totalBalance)}</div>
        <p className="text-xs text-muted-foreground mt-2">Across all wallets</p>
      </Card>

      <Card className="p-6">
        <div className="text-sm text-muted-foreground mb-2">Monthly Income</div>
        <div className="text-2xl font-bold text-green-600">{formatCurrency(monthlyIncome)}</div>
        <p className="text-xs text-muted-foreground mt-2">This month</p>
      </Card>

      <Card className="p-6">
        <div className="text-sm text-muted-foreground mb-2">Monthly Expenses</div>
        <div className="text-2xl font-bold text-red-600">-{formatCurrency(Math.abs(monthlyExpense))}</div>
        <p className="text-xs text-muted-foreground mt-2">This month</p>
      </Card>

      <Card className="p-6">
        <div className="text-sm text-muted-foreground mb-2">Wallets</div>
        <div className="text-2xl font-bold text-foreground">{walletCount}</div>
        <p className="text-xs text-muted-foreground mt-2">Total wallets</p>
      </Card>
    </div>
  );
}
