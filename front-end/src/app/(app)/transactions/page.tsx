"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { api } from "@/lib/api";
import { formatCurrency, formatDateShort } from "@/lib/formatting";

type Transaction = {
  id: string;
  amount: number;
  description: string;
  category: string;
  type?: "income" | "expense";
  transactionDate?: string;
};

export default function TransactionsPage() {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [typeFilter, setTypeFilter] = useState<"all" | "income" | "expense">(
    "all",
  );
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const loadTransactions = async () => {
      try {
        setLoading(true);
        setError(null);

        const result = await api.getTransactions();
        const normalized = Array.isArray(result) ? result : [];
        setTransactions(normalized as Transaction[]);
      } catch (err: any) {
        setError(err?.message || "Failed to load transactions");
      } finally {
        setLoading(false);
      }
    };

    loadTransactions();
  }, []);

  const filteredTransactions = transactions
    .filter((t) => {
      if (typeFilter === "all") {
        return true;
      }

      return typeFilter === "income" ? t.amount > 0 : t.amount < 0;
    })
    .sort((left, right) => {
      const leftTime = left.transactionDate
        ? new Date(left.transactionDate).getTime()
        : 0;
      const rightTime = right.transactionDate
        ? new Date(right.transactionDate).getTime()
        : 0;

      return rightTime - leftTime;
    });

  if (loading) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            Transactions
          </h1>
          <p className="text-muted-foreground">Loading transactions...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            Transactions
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
            <h1 className="text-3xl font-bold text-foreground">Transactions</h1>
            <p className="text-muted-foreground mt-1">
              View and manage your transactions
            </p>
          </div>
          <Link href="/transactions/create">
            <Button size="lg">Add Transaction</Button>
          </Link>
        </div>

        <Card className="p-6 mb-6">
          <label className="text-sm font-medium block mb-2">
            Filter by Type
          </label>
          <select
            value={typeFilter}
            onChange={(e) =>
              setTypeFilter(e.target.value as "all" | "income" | "expense")
            }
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
                    <th className="text-left p-4 font-semibold">Amount</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredTransactions.map((tx) => (
                    <tr
                      key={tx.id}
                      className="border-b border-border last:border-0 hover:bg-secondary"
                    >
                      <td className="p-4">{tx.description}</td>
                      <td className="p-4 text-muted-foreground">
                        {tx.category}
                      </td>
                      <td className="p-4 text-muted-foreground">
                        {tx.transactionDate
                          ? formatDateShort(tx.transactionDate)
                          : "-"}
                      </td>
                      <td
                        className={`p-4 font-bold whitespace-nowrap ${tx.amount > 0 ? "text-green-600" : "text-red-600"}`}
                      >
                        {tx.amount < 0 ? "-" : ""}
                        {formatCurrency(Math.abs(tx.amount))}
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
