"use client";

import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { FieldGroup, Field, FieldLabel } from "@/components/ui/field";
import { Category } from "@/lib/types";
import { Wallet } from "@/lib/types";
import { TransactionWithDetails } from "@/lib/types";
import { toast } from "sonner";

interface TransactionFormProps {
  wallets: Wallet[];
  transaction?: TransactionWithDetails;
  onSubmit: (data: {
    amount: number;
    description: string;
    category: Category;
    type: "income" | "expense";
    walletId: string;
  }) => Promise<void>;
  isLoading?: boolean;
  submitLabel?: string;
  walletId?: string;
  startWalletId?: string;
}

const categoryOptions = Object.values(Category);

export function TransactionForm({
  wallets,
  transaction,
  onSubmit,
  isLoading = false,
  submitLabel = transaction ? "Update Transaction" : "Add Transaction",
  walletId,
  startWalletId,
}: TransactionFormProps) {
  const [amount, setAmount] = useState("");
  const [description, setDescription] = useState("");
  const [category, setCategory] = useState<Category>(Category.OTHER);
  const [type, setType] = useState<"income" | "expense">("expense");
  const [selectedWallet, setSelectedWallet] = useState(walletId || "");

  useEffect(() => {
    if (transaction) {
      setDescription(transaction.description);
      setCategory(transaction.category);
      setAmount(Math.abs(transaction.amount).toString());
      setType(transaction.type || "expense");
      if (transaction.walletId) {
        setSelectedWallet(transaction.walletId);
      }
    }
  }, [transaction]);

  useEffect(() => {
    if (startWalletId && wallets.some((w) => w.id === startWalletId)) {
      setSelectedWallet(startWalletId);
    } else if (walletId) {
      setSelectedWallet(walletId);
    } else if (!selectedWallet && wallets.length > 0) {
      setSelectedWallet(wallets[0].id);
    }
  }, [wallets, startWalletId, walletId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!description.trim()) {
      toast.error("Description is required");
      return;
    }

    const amountNum = parseFloat(amount);
    if (isNaN(amountNum) || amountNum <= 0) {
      toast.error("Please enter a valid amount");
      return;
    }

    if (!category) {
      toast.error("Please select a category");
      return;
    }

    if (!selectedWallet && !walletId) {
      toast.error("Please select a wallet");
      return;
    }

    try {
      const normalizedAmount = Math.abs(amountNum);
      await onSubmit({
        amount: type === "expense" ? -normalizedAmount : normalizedAmount,
        description,
        category,
        type,
        walletId: selectedWallet || walletId || "",
      });
    } catch (error: any) {
      toast.error(error.message || "Failed to save transaction");
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>
          {transaction ? "Edit Transaction" : "Add Transaction"}
        </CardTitle>
        <CardDescription>
          {transaction
            ? "Update transaction details"
            : "Record a new income or expense"}
        </CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit} className="space-y-4">
          <FieldGroup>
            <Field>
              <FieldLabel>Type</FieldLabel>
              <div className="flex gap-4">
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="radio"
                    value="expense"
                    checked={type === "expense"}
                    onChange={(e) =>
                      setType(e.target.value as "income" | "expense")
                    }
                    disabled={isLoading}
                  />
                  <span>Expense</span>
                </label>
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="radio"
                    value="income"
                    checked={type === "income"}
                    onChange={(e) =>
                      setType(e.target.value as "income" | "expense")
                    }
                    disabled={isLoading}
                  />
                  <span>Income</span>
                </label>
              </div>
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Amount</FieldLabel>
              <Input
                type="number"
                placeholder="0.00"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                disabled={isLoading}
                step="0.01"
                min="0"
              />
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Description</FieldLabel>
              <Input
                type="text"
                placeholder="e.g., Grocery shopping, Gas"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                disabled={isLoading}
              />
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Category</FieldLabel>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value as Category)}
                disabled={isLoading}
                className="w-full rounded-md border border-input bg-background px-3 py-2 text-foreground"
              >
                {categoryOptions.map((option) => (
                  <option key={option} value={option}>
                    {option}
                  </option>
                ))}
              </select>
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Wallet</FieldLabel>
              <select
                value={selectedWallet}
                onChange={(e) => setSelectedWallet(e.target.value)}
                disabled={isLoading || wallets.length === 0}
                className="w-full rounded-md border border-input bg-background px-3 py-2 text-foreground"
              >
                <option value="">
                  {wallets.length === 0
                    ? "No wallets available"
                    : "Select a wallet"}
                </option>
                {wallets.map((wallet) => (
                  <option key={wallet.id} value={wallet.id}>
                    {wallet.name}
                  </option>
                ))}
              </select>
            </Field>
          </FieldGroup>

          <Button
            type="submit"
            className="w-full"
            disabled={isLoading}
            size="lg"
          >
            {isLoading ? "Saving..." : submitLabel}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}
