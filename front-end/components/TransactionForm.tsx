'use client';

import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { FieldGroup, Field, FieldLabel } from '@/components/ui/field';
import { CategorySelector } from '@/components/CategorySelector';
import { TransactionWithDetails } from '@/lib/types';
import { toast } from 'sonner';

interface TransactionFormProps {
  transaction?: TransactionWithDetails;
  onSubmit: (data: any) => Promise<void>;
  isLoading?: boolean;
  submitLabel?: string;
  walletId?: string;
}

export function TransactionForm({
  transaction,
  onSubmit,
  isLoading = false,
  submitLabel = transaction ? 'Update Transaction' : 'Add Transaction',
  walletId,
}: TransactionFormProps) {
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [type, setType] = useState<'income' | 'expense'>('expense');
  const [selectedWallet, setSelectedWallet] = useState(walletId || '');

  useEffect(() => {
    if (transaction) {
      setAmount(transaction.amount.toString());
      setDescription(transaction.description);
      setCategoryId(transaction.categoryId);
      setType(transaction.type || 'expense');
      if (transaction.walletId) {
        setSelectedWallet(transaction.walletId);
      }
    }
  }, [transaction]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!description.trim()) {
      toast.error('Description is required');
      return;
    }

    const amountNum = parseFloat(amount);
    if (isNaN(amountNum) || amountNum <= 0) {
      toast.error('Please enter a valid amount');
      return;
    }

    if (!categoryId) {
      toast.error('Please select a category');
      return;
    }

    if (!selectedWallet && !walletId) {
      toast.error('Please select a wallet');
      return;
    }

    try {
      await onSubmit({
        amount: amountNum,
        description,
        categoryId,
        type,
        walletId: selectedWallet || walletId,
      });
    } catch (error: any) {
      toast.error(error.message || 'Failed to save transaction');
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>{transaction ? 'Edit Transaction' : 'Add Transaction'}</CardTitle>
        <CardDescription>
          {transaction ? 'Update transaction details' : 'Record a new income or expense'}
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
                    checked={type === 'expense'}
                    onChange={(e) => setType(e.target.value as 'income' | 'expense')}
                    disabled={isLoading}
                  />
                  <span>Expense</span>
                </label>
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="radio"
                    value="income"
                    checked={type === 'income'}
                    onChange={(e) => setType(e.target.value as 'income' | 'expense')}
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
              <CategorySelector
                value={categoryId}
                onChange={setCategoryId}
                disabled={isLoading}
              />
            </Field>
          </FieldGroup>

          {!walletId && (
            <FieldGroup>
              <Field>
                <FieldLabel>Wallet</FieldLabel>
                <Input
                  type="text"
                  placeholder="Wallet ID"
                  value={selectedWallet}
                  onChange={(e) => setSelectedWallet(e.target.value)}
                  disabled={isLoading}
                />
              </Field>
            </FieldGroup>
          )}

          <Button
            type="submit"
            className="w-full"
            disabled={isLoading}
            size="lg"
          >
            {isLoading ? 'Saving...' : submitLabel}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}
