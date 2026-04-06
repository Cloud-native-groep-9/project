"use client";

import Link from "next/link";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { TransactionWithDetails } from "@/lib/types";
import { formatCurrency, formatDateShort } from "@/lib/formatting";

interface RecentTransactionsProps {
  transactions: TransactionWithDetails[];
  limit?: number;
}

export function RecentTransactions({
  transactions,
  limit = 5,
}: RecentTransactionsProps) {
  const recentTxs = transactions.slice(0, limit);

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0">
        <div>
          <CardTitle>Recent Transactions</CardTitle>
          <CardDescription>Your latest activity</CardDescription>
        </div>
        <Link href="/transactions">
          <Button variant="outline" size="sm">
            View All
          </Button>
        </Link>
      </CardHeader>
      <CardContent>
        {recentTxs.length === 0 ? (
          <div className="text-center py-8 text-muted-foreground">
            <p>No transactions yet</p>
            <Link
              href="/transactions/create"
              className="text-primary hover:underline mt-2 block"
            >
              Add your first transaction
            </Link>
          </div>
        ) : (
          <div className="space-y-4">
            {recentTxs.map((tx) => (
              <div
                key={tx.id}
                className="flex items-center justify-between pb-4 border-b last:border-0"
              >
                <div>
                  <p className="font-medium text-foreground">
                    {tx.description}
                  </p>
                  <p className="text-sm text-muted-foreground">
                    {tx.category?.category} •{" "}
                    {tx.dateTransaction
                      ? formatDateShort(tx.dateTransaction)
                      : "-"}
                  </p>
                </div>
                <span
                  className={`font-bold ${tx.type === "income" ? "text-green-600" : "text-red-600"}`}
                >
                  {tx.amount < 0 ? "-" : ""}
                  {formatCurrency(Math.abs(tx.amount))}
                </span>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
}
