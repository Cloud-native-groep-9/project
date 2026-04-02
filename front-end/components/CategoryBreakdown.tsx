'use client';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { formatCurrency, getPercentageChange } from '@/lib/formatting';

interface CategoryData {
  name: string;
  amount: number;
  percentage: number;
  trend?: number;
}

interface CategoryBreakdownProps {
  data: CategoryData[];
}

export function CategoryBreakdown({ data }: CategoryBreakdownProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Category Breakdown</CardTitle>
        <CardDescription>Detailed spending by category</CardDescription>
      </CardHeader>
      <CardContent>
        {data.length === 0 ? (
          <div className="text-center py-8 text-muted-foreground">
            No category data available
          </div>
        ) : (
          <div className="space-y-4">
            {data.map((category) => (
              <div key={category.name} className="space-y-2">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="font-medium text-foreground">{category.name}</p>
                    <p className="text-sm text-muted-foreground">
                      {formatCurrency(category.amount)}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="font-bold text-foreground">{category.percentage}%</p>
                    {category.trend !== undefined && (
                      <p className={`text-xs ${category.trend >= 0 ? 'text-destructive' : 'text-green-600'}`}>
                        {category.trend >= 0 ? '↑' : '↓'} {Math.abs(category.trend)}%
                      </p>
                    )}
                  </div>
                </div>
                <div className="w-full bg-secondary rounded-full h-2 overflow-hidden">
                  <div
                    className="h-full bg-primary"
                    style={{ width: `${Math.min(category.percentage, 100)}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
}
