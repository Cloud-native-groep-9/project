'use client';

import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import { Button } from '@/components/ui/button';
import { DashboardStats } from '@/components/DashboardStats';
import { SpendingChart } from '@/components/SpendingChart';
import { IncomeExpenseChart } from '@/components/IncomeExpenseChart';
import { RecentTransactions } from '@/components/RecentTransactions';

export default function DashboardPage() {
  const { user } = useAuth();

  // Mock data for charts - replace with actual data from API
  const spendingByCategory = [
    { name: 'Groceries', value: 450, color: '#3b82f6' },
    { name: 'Transportation', value: 280, color: '#ef4444' },
    { name: 'Entertainment', value: 220, color: '#10b981' },
    { name: 'Utilities', value: 180, color: '#f59e0b' },
  ];

  const incomeExpenseData = [
    { date: 'Week 1', income: 2000, expense: 800 },
    { date: 'Week 2', income: 2000, expense: 950 },
    { date: 'Week 3', income: 2500, expense: 1100 },
    { date: 'Week 4', income: 2000, expense: 750 },
  ];

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Dashboard</h1>
            <p className="text-muted-foreground mt-1">
              Welcome back, {user?.name || 'User'}
            </p>
          </div>
          <div className="flex gap-2">
            <Link href="/wallets/create">
              <Button variant="outline">New Wallet</Button>
            </Link>
            <Link href="/transactions/create">
              <Button>Add Transaction</Button>
            </Link>
          </div>
        </div>

        {/* Stats Cards */}
        <div className="mb-8">
          <DashboardStats
            totalBalance={5250}
            monthlyIncome={4500}
            monthlyExpense={2100}
            walletCount={2}
          />
        </div>

        {/* Charts */}
        <div className="grid gap-8 lg:grid-cols-2 mb-8">
          <SpendingChart data={spendingByCategory} />
          <IncomeExpenseChart data={incomeExpenseData} />
        </div>

        {/* Recent Transactions */}
        <div className="mb-8">
          <RecentTransactions transactions={[]} limit={10} />
        </div>

        {/* Quick Actions */}
        <div className="grid gap-4 md:grid-cols-3">
          <Link href="/wallets">
            <Button variant="outline" className="w-full h-16 text-base">
              View All Wallets
            </Button>
          </Link>
          <Link href="/transactions">
            <Button variant="outline" className="w-full h-16 text-base">
              All Transactions
            </Button>
          </Link>
          <Link href="/reports">
            <Button variant="outline" className="w-full h-16 text-base">
              View Reports
            </Button>
          </Link>
        </div>
      </div>
    </div>
  );
}
