'use client';

import { useEffect, useState } from 'react';
import { Category } from '@/lib/types';
import { useApi } from '@/hooks/useApi';
import { api } from '@/lib/api';

// Default categories if API doesn't provide them
const DEFAULT_CATEGORIES: Category[] = [
  { id: '1', category: 'Groceries' },
  { id: '2', category: 'Transportation' },
  { id: '3', category: 'Utilities' },
  { id: '4', category: 'Entertainment' },
  { id: '5', category: 'Healthcare' },
  { id: '6', category: 'Restaurant' },
  { id: '7', category: 'Shopping' },
  { id: '8', category: 'Education' },
  { id: '9', category: 'Other' },
  { id: '10', category: 'Salary' },
];

interface CategorySelectorProps {
  value: string;
  onChange: (value: string) => void;
  disabled?: boolean;
}

export function CategorySelector({ value, onChange, disabled }: CategorySelectorProps) {
  const [categories, setCategories] = useState<Category[]>(DEFAULT_CATEGORIES);

  const { execute: fetchCategories } = useApi(
    () => api.getCategories(),
    {
      onSuccess: (data) => {
        if (Array.isArray(data)) {
          setCategories(data);
        }
      },
    }
  );

  useEffect(() => {
    fetchCategories().catch(() => {
      // Use default categories if API fails
      setCategories(DEFAULT_CATEGORIES);
    });
  }, []);

  return (
    <select
      value={value}
      onChange={(e) => onChange(e.target.value)}
      disabled={disabled}
      className="w-full px-3 py-2 border border-input rounded-md bg-background text-foreground disabled:opacity-50 disabled:cursor-not-allowed focus:outline-none focus:ring-2 focus:ring-ring"
    >
      <option value="">Select a category</option>
      {categories.map((cat) => (
        <option key={cat.id} value={cat.id}>
          {cat.category}
        </option>
      ))}
    </select>
  );
}
