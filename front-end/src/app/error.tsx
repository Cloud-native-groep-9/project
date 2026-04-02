'use client';

export default function ErrorPage({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <div className="min-h-screen flex items-center justify-center bg-background p-4">
      <div className="max-w-md w-full">
        <div className="text-center">
          <h1 className="text-4xl font-bold text-destructive mb-4">Oops!</h1>
          <h2 className="text-2xl font-semibold text-foreground mb-4">Something went wrong</h2>
          <p className="text-muted-foreground mb-6">
            {error.message || 'An unexpected error occurred. Please try again.'}
          </p>
          
          {error.digest && (
            <details className="bg-secondary p-4 rounded-lg mb-6 text-left">
              <summary className="cursor-pointer font-mono text-sm text-muted-foreground">
                Error details
              </summary>
              <pre className="mt-2 text-xs overflow-auto">{error.digest}</pre>
            </details>
          )}

          <button
            onClick={() => reset()}
            className="inline-flex items-center justify-center px-6 py-2 bg-primary text-primary-foreground rounded-lg font-medium hover:opacity-90 transition"
          >
            Try again
          </button>
        </div>
      </div>
    </div>
  );
}
