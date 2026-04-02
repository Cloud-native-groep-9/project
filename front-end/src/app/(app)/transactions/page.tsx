'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';

export default function TransactionsPage() {
  const [typeFilter, setTypeFilter] = useState<'all' | 'income' | 'expense'>('all');

  const mockTransactions = [
    { id: '1', description: 'Grocery Shopping', amount: 125.50, type: 'expense', category: 'Groceries', date: '2024-03-20' },
    { id: '2', description: 'Monthly Salary', amount: 4500, type: 'income', category: 'Salary', date: '2024-03-15' },
    { id: '3', description: 'Gas', amount: 65, type: 'expense', category: 'Transportation', date: '2024-03-18' },
  ];

  const filteredTransactions = mockTransactions.filter(
    (t) => typeFilter === 'all' || t.type === typeFilter
  );

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-6xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Transactions</h1>
            <p className="text-muted-foreground mt-1">View and manage your transactions</p>
          </div>
          <Link href="/transactions/create">
            <Button size="lg">Add Transaction</Button>
          </Link>
        </div>

        <Card className="p-6 mb-6">
          <label className="text-sm font-medium block mb-2">Filter by Type</label>
          <select
            value={typeFilter}
            onChange={(e) => setTypeFilter(e.target.value as any)}
            className="w-full px-3 py-2 border border-input rounded-md bg-background text-foreground focus:outline-none focus:ring-2 focus:ring-ring"
          >
            <option value="all">All Types</option>
            <option value="income">Income</option>
            <option value="expense">Expense</option>
          </select>
        </Card>

        {filteredTransactions.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-muted-foreground mb-4">No transactions found</p>
            <Link href="/transactions/create">
              <Button>Add Your First Transaction</Button>
            </Link>
          </div>
        ) : (
          <Card>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="border-b border-border">
                  <tr>
                    <th className="text-left p-4 font-semibold">Description</th>
                    <th className="text-left p-4 font-semibold">Category</th>
                    <th className="text-left p-4 font-semibold">Date</th>
                    <th className="text-right p-4 font-semibold">Amount</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredTransactions.map((tx) => (
                    <tr key={tx.id} className="border-b border-border last:border-0 hover:bg-secondary">
                      <td className="p-4">{tx.description}</td>
                      <td className="p-4 text-muted-foreground">{tx.category}</td>
                      <td className="p-4 text-muted-foreground">{tx.date}</td>
                      <td className={`p-4 text-right font-semibold ${tx.type === 'income' ? 'text-green-600' : 'text-foreground'}`}>
                        {tx.type === 'income' ? '+' : '-'}${tx.amount.toFixed(2)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        )}
      </div>
    </div>
  );
}
