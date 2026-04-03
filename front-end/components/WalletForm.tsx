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
import { WalletWithBalance } from "@/lib/types";
import { toast } from "sonner";

interface WalletFormProps {
  wallet?: WalletWithBalance;
  onSubmit: (data: {
    name: string;
    budget: number;
    balance: number;
  }) => Promise<void>;
  isLoading?: boolean;
  submitLabel?: string;
}

export function WalletForm({
  wallet,
  onSubmit,
  isLoading = false,
  submitLabel = wallet ? "Update Wallet" : "Create Wallet",
}: WalletFormProps) {
  const [name, setName] = useState("");
  const [budget, setBudget] = useState("");
  const [balance, setBalance] = useState("");

  useEffect(() => {
    if (wallet) {
      setName(wallet.name);
      setBudget(wallet.budget.toString());
      setBalance((wallet.balance ?? 0).toString());
    }
  }, [wallet]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!name.trim()) {
      toast.error("Wallet name is required");
      return;
    }

    const budgetNum = parseFloat(budget);
    if (isNaN(budgetNum) || budgetNum < 0) {
      toast.error("Please enter a valid budget amount");
      return;
    }

    const balanceNum = parseFloat(balance);
    if (isNaN(balanceNum) || balanceNum < 0) {
      toast.error("Please enter a valid start balance");
      return;
    }

    try {
      await onSubmit({ name, budget: budgetNum, balance: balanceNum });
    } catch (error: any) {
      toast.error(error.message || "Failed to save wallet");
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>{wallet ? "Edit Wallet" : "Create New Wallet"}</CardTitle>
        <CardDescription>
          {wallet
            ? "Update your wallet details"
            : "Add a new wallet to track your finances"}
        </CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit} className="space-y-4">
          <FieldGroup>
            <Field>
              <FieldLabel>Wallet Name</FieldLabel>
              <Input
                type="text"
                placeholder="e.g., Checking Account, Savings, Credit Card"
                value={name}
                onChange={(e) => setName(e.target.value)}
                disabled={isLoading}
              />
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Start balance</FieldLabel>
              <Input
                type="number"
                placeholder="Enter balance"
                value={balance}
                onChange={(e) => setBalance(e.target.value)}
                disabled={isLoading}
                step="0.01"
                min="0"
              />
            </Field>
          </FieldGroup>

          <FieldGroup>
            <Field>
              <FieldLabel>Budget Limit</FieldLabel>
              <Input
                type="number"
                placeholder="Enter budget limit"
                value={budget}
                onChange={(e) => setBudget(e.target.value)}
                disabled={isLoading}
                step="0.01"
                min="0"
              />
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
