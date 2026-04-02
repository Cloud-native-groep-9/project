'use client';

import { useRouter } from 'next/navigation';
import { ProtectedRoute } from '@/components/ProtectedRoute';
import { TransactionForm } from '@/components/TransactionForm';
import { useApiMutation } from '@/hooks/useApi';
import { api } from '@/lib/api';
import { toast } from 'sonner';

export default function CreateTransactionPage() {
  return (
    <ProtectedRoute>
      <CreateTransactionContent />
    </ProtectedRoute>
  );
}

function CreateTransactionContent() {
  const router = useRouter();

  const { execute: createTransaction, loading } = useApiMutation(
    (data: any) => api.createTransaction(
      data.walletId,
      data.amount,
      data.description,
      data.categoryId,
      data.type
    ),
    {
      onSuccess: () => {
        toast.success('Transaction added successfully!');
        router.push('/transactions');
      },
    }
  );

  return (
    <div className="min-h-screen bg-background p-4 sm:p-8">
      <div className="max-w-md mx-auto">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-foreground">Add Transaction</h1>
          <p className="text-muted-foreground mt-1">Record a new income or expense</p>
        </div>
        <TransactionForm onSubmit={createTransaction} isLoading={loading} />
      </div>
    </div>
  );
}
