"use client";

import { TransactionWithDetails } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { formatCurrency, formatDateShort } from "@/lib/formatting";
import Link from "next/link";

interface TransactionTableProps {
  transactions: TransactionWithDetails[];
  onDelete?: (id: string) => void;
  isDeleting?: string | null;
  showWallet?: boolean;
}

export function TransactionTable({
  transactions,
  onDelete,
  isDeleting,
  showWallet = false,
}: TransactionTableProps) {
  if (transactions.length === 0) {
    return (
      <div className="text-center py-8 text-muted-foreground">
        No transactions found
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-border">
            <th className="text-left py-3 px-4 font-medium text-muted-foreground">
              Date
            </th>
            <th className="text-left py-3 px-4 font-medium text-muted-foreground">
              Description
            </th>
            <th className="text-left py-3 px-4 font-medium text-muted-foreground">
              Category
            </th>
            {showWallet && (
              <th className="text-left py-3 px-4 font-medium text-muted-foreground">
                Wallet
              </th>
            )}
            <th className="text-right py-3 px-4 font-medium text-muted-foreground">
              Amount
            </th>
            <th className="text-right py-3 px-4 font-medium text-muted-foreground">
              Actions
            </th>
          </tr>
        </thead>
        <tbody>
          {transactions.map((tx) => (
            <tr
              key={tx.id}
              className="border-b border-border hover:bg-secondary/50 transition-colors"
            >
              <td className="py-3 px-4">
                {tx.dateTransaction ? formatDateShort(tx.dateTransaction) : "-"}
              </td>
              <td className="py-3 px-4">{tx.description}</td>
              <td className="py-3 px-4">{tx.category || "-"}</td>
              {showWallet && (
                <td className="py-3 px-4">{tx.walletId || "-"}</td>
              )}
              <td className="py-3 px-4 text-right">
                <span
                  className={
                    tx.type === "income"
                      ? "text-green-600 font-semibold"
                      : "font-semibold"
                  }
                >
                  {formatCurrency(tx.amount)}
                </span>
              </td>
              <td className="py-3 px-4 text-right flex gap-2 justify-end">
                <Link href={`/transactions/${tx.id}/edit`}>
                  <Button variant="ghost" size="sm">
                    Edit
                  </Button>
                </Link>
                {onDelete && (
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-destructive hover:bg-destructive/10"
                    onClick={() => onDelete(tx.id)}
                    disabled={isDeleting === tx.id}
                  >
                    Delete
                  </Button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
