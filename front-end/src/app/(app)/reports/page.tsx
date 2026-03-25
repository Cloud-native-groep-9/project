'use client';

import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';

export default function ReportsPage() {
  const monthlyData = [
    { month: 'January', income: 4500, expense: 3200, savings: 1300 },
    { month: 'February', income: 4500, expense: 3400, savings: 1100 },
    { month: 'March', income: 5000, expense: 3600, savings: 1400 },
  ];

  const savingsRate = '28%';

  const totalIncome = monthlyData.reduce((sum, m) => sum + m.income, 0);
  const totalExpense = monthlyData.reduce((sum, m) => sum + m.expense, 0);

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Financial Reports</h1>
            <p className="text-muted-foreground mt-1">Detailed analysis of your finances</p>
          </div>
          <Link href="/dashboard">
            <Button variant="outline">Back to Dashboard</Button>
          </Link>
        </div>

        {/* Summary Stats */}
        <div className="grid gap-4 md:grid-cols-3 mb-8">
          <Card className="p-6">
            <p className="text-sm text-muted-foreground mb-2">Total Income (Last 3 Months)</p>
            <p className="text-2xl font-bold text-foreground">${totalIncome.toLocaleString()}</p>
          </Card>

          <Card className="p-6">
            <p className="text-sm text-muted-foreground mb-2">Total Expenses (Last 3 Months)</p>
            <p className="text-2xl font-bold text-foreground">${totalExpense.toLocaleString()}</p>
          </Card>

          <Card className="p-6">
            <p className="text-sm text-muted-foreground mb-2">Savings Rate (Current Month)</p>
            <p className="text-2xl font-bold text-green-600">{savingsRate}</p>
          </Card>
        </div>

        {/* Monthly Table */}
        <Card className="mb-8">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="border-b border-border">
                <tr>
                  <th className="text-left p-4 font-semibold">Month</th>
                  <th className="text-right p-4 font-semibold">Income</th>
                  <th className="text-right p-4 font-semibold">Expenses</th>
                  <th className="text-right p-4 font-semibold">Savings</th>
                </tr>
              </thead>
              <tbody>
                {monthlyData.map((row) => (
                  <tr key={row.month} className="border-b border-border last:border-0 hover:bg-secondary">
                    <td className="p-4">{row.month}</td>
                    <td className="p-4 text-right text-green-600">+${row.income}</td>
                    <td className="p-4 text-right text-red-600">-${row.expense}</td>
                    <td className="p-4 text-right font-semibold">${row.savings}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>

        {/* Insights */}
        <Card className="p-6">
          <h3 className="text-lg font-semibold text-foreground mb-4">Insights & Recommendations</h3>
          <div className="space-y-4">
            <div className="p-4 bg-primary/5 border border-primary/20 rounded-lg">
              <h4 className="font-semibold text-foreground mb-1">Highest Spending Category</h4>
              <p className="text-sm text-muted-foreground">
                Groceries accounts for 30% of your spending. Consider meal planning to optimize your budget.
              </p>
            </div>
            <div className="p-4 bg-green-600/5 border border-green-600/20 rounded-lg">
              <h4 className="font-semibold text-foreground mb-1">Positive Trend</h4>
              <p className="text-sm text-muted-foreground">
                Your savings rate is {savingsRate}, which is above your 6-month average. Keep up the great work!
              </p>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
}
