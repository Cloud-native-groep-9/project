"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";
import { Button } from "@/components/ui/button";
import { DashboardStats } from "@/components/DashboardStats";
import { SpendingChart } from "@/components/SpendingChart";
import { IncomeExpenseChart } from "@/components/IncomeExpenseChart";
import { RecentTransactions } from "@/components/RecentTransactions";
import { api } from "@/lib/api";
import {
  Category,
  TransactionWithDetails,
  WalletWithBalance,
} from "@/lib/types";
import { isThisMonth } from "@/lib/formatting";

type RawWallet = WalletWithBalance;

type RawTransaction = {
  id: string;
  amount: number;
  description: string;
  category: Category | string;
  type?: "income" | "expense";
  transactionDate?: string;
  dateTransaction?: string;
  walletIds?: string[];
};

const CATEGORY_COLORS = [
  "#3b82f6",
  "#ef4444",
  "#10b981",
  "#f59e0b",
  "#8b5cf6",
  "#ec4899",
  "#14b8a6",
  "#f97316",
];

function toCategoryLabel(value: Category | string): string {
  const label = String(value || "OTHER").replace(/_/g, " ");
  return label.charAt(0) + label.slice(1).toLowerCase();
}

function isIncomeTransaction(tx: RawTransaction): boolean {
  return tx.amount > 0;
}

function monthKey(date: Date): string {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
}

function monthLabel(date: Date): string {
  return date.toLocaleDateString("nl-BE", { month: "short", year: "numeric" });
}

export default function DashboardPage() {
  const { user } = useAuth();

  const [wallets, setWallets] = useState<RawWallet[]>([]);
  const [transactions, setTransactions] = useState<RawTransaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let isActive = true;

    const loadDashboard = async () => {
      try {
        setLoading(true);
        setError(null);

        const [walletsResult, transactionsResult] = await Promise.all([
          api.getWallets(),
          api.getTransactions(),
        ]);

        const normalizedWallets = Array.isArray(walletsResult)
          ? walletsResult
          : [];
        const normalizedTransactions = Array.isArray(transactionsResult)
          ? transactionsResult
          : [];

        if (!isActive) return;

        setWallets(normalizedWallets as RawWallet[]);
        setTransactions(normalizedTransactions as RawTransaction[]);
      } catch (err: any) {
        if (!isActive) return;
        setError(err?.message || "Failed to load dashboard data.");
      } finally {
        if (isActive) setLoading(false);
      }
    };

    loadDashboard();

    return () => {
      isActive = false;
    };
  }, []);

  const mappedTransactions = useMemo<TransactionWithDetails[]>(() => {
    return transactions
      .map((tx) => ({
        id: tx.id,
        amount: Number(tx.amount) || 0,
        description: tx.description || "",
        category: {
          id: String(tx.category),
          category: String(tx.category),
        } as any,
        type: tx.type || (isIncomeTransaction(tx) ? "income" : "expense"),
        dateTransaction: tx.transactionDate || tx.dateTransaction,
        walletId: tx.walletIds?.[0],
      }))
      .sort((a, b) => {
        const aTime = a.dateTransaction
          ? new Date(a.dateTransaction).getTime()
          : 0;
        const bTime = b.dateTransaction
          ? new Date(b.dateTransaction).getTime()
          : 0;
        return bTime - aTime;
      });
  }, [transactions]);

  const totalBalance = useMemo(
    () =>
      wallets.reduce((sum, wallet) => sum + (Number(wallet.balance) || 0), 0),
    [wallets],
  );

  const walletCount = wallets.length;

  const monthlyIncome = useMemo(
    () =>
      mappedTransactions
        .filter(
          (tx) =>
            tx.type === "income" &&
            tx.dateTransaction &&
            isThisMonth(tx.dateTransaction),
        )
        .reduce((sum, tx) => sum + tx.amount, 0),
    [mappedTransactions],
  );

  const monthlyExpense = useMemo(
    () =>
      mappedTransactions
        .filter(
          (tx) =>
            tx.type === "expense" &&
            tx.dateTransaction &&
            isThisMonth(tx.dateTransaction),
        )
        .reduce((sum, tx) => sum + tx.amount, 0),
    [mappedTransactions],
  );

  const spendingByCategory = useMemo(() => {
    const map = new Map<string, number>();

    mappedTransactions
      .filter((tx) => tx.type === "expense")
      .forEach((tx) => {
        const categoryValue =
          typeof tx.category === "object" && tx.category !== null
            ? (tx.category as { category?: unknown }).category
            : tx.category;

        const key = String(categoryValue || "OTHER");
        map.set(key, (map.get(key) || 0) + Math.abs(tx.amount));
      });

    return Array.from(map.entries())
      .map(([name, value], index) => ({
        name: toCategoryLabel(name),
        value,
        color: CATEGORY_COLORS[index % CATEGORY_COLORS.length],
      }))
      .sort((a, b) => b.value - a.value);
  }, [mappedTransactions]);

  const incomeExpenseData = useMemo(() => {
    const byMonth = new Map<
      string,
      { date: string; income: number; expense: number }
    >();

    mappedTransactions.forEach((tx) => {
      if (!tx.dateTransaction) return;
      const d = new Date(tx.dateTransaction);
      if (Number.isNaN(d.getTime())) return;

      const key = monthKey(d);
      const existing = byMonth.get(key) || {
        date: monthLabel(d),
        income: 0,
        expense: 0,
      };

      if (tx.type === "income") existing.income += tx.amount;
      else existing.expense += tx.amount;

      byMonth.set(key, existing);
    });

    return Array.from(byMonth.entries())
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([, value]) => value)
      .slice(-6);
  }, [mappedTransactions]);

  if (loading) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground">Dashboard</h1>
          <p className="text-muted-foreground mt-2">Loading dashboard...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-7xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground">Dashboard</h1>
          <p className="text-red-500 mt-2">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Dashboard</h1>
            <p className="text-muted-foreground mt-1">
              Welcome back, {user?.name || "User"}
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

        <div className="mb-8">
          <DashboardStats
            totalBalance={totalBalance}
            monthlyIncome={monthlyIncome}
            monthlyExpense={monthlyExpense}
            walletCount={walletCount}
          />
        </div>

        <div className="grid gap-8 lg:grid-cols-2 mb-8">
          <SpendingChart data={spendingByCategory} />
          <IncomeExpenseChart data={incomeExpenseData} />
        </div>

        <div className="mb-8">
          <RecentTransactions transactions={mappedTransactions} limit={10} />
        </div>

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
        </div>
      </div>
    </div>
  );
}
