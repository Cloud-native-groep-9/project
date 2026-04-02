import { useState, useCallback, useRef, useEffect } from 'react';
import { ApiError } from '@/lib/types';

interface UseApiState<T> {
  data: T | null;
  loading: boolean;
  error: ApiError | null;
}

interface UseApiOptions {
  immediate?: boolean;
  onSuccess?: (data: any) => void;
  onError?: (error: ApiError) => void;
}

export function useApi<T = any>(
  callback: () => Promise<T>,
  options: UseApiOptions = {}
) {
  const { immediate = false, onSuccess, onError } = options;
  const [state, setState] = useState<UseApiState<T>>({
    data: null,
    loading: immediate,
    error: null,
  });

  const isMounted = useRef(true);

  useEffect(() => {
    return () => {
      isMounted.current = false;
    };
  }, []);

  const execute = useCallback(async () => {
    setState({ data: null, loading: true, error: null });
    try {
      const result = await callback();
      if (isMounted.current) {
        setState({ data: result, loading: false, error: null });
        onSuccess?.(result);
      }
      return result;
    } catch (err) {
      const error = err as ApiError;
      if (isMounted.current) {
        setState({ data: null, loading: false, error });
        onError?.(error);
      }
      throw error;
    }
  }, [callback, onSuccess, onError]);

  useEffect(() => {
    if (immediate) {
      execute();
    }
  }, [immediate, execute]);

  return { ...state, execute, refetch: execute };
}

export function useApiMutation<T = any>(
  callback: (...args: any[]) => Promise<T>,
  options: UseApiOptions = {}
) {
  const { onSuccess, onError } = options;
  const [state, setState] = useState<UseApiState<T>>({
    data: null,
    loading: false,
    error: null,
  });

  const isMounted = useRef(true);

  useEffect(() => {
    return () => {
      isMounted.current = false;
    };
  }, []);

  const execute = useCallback(
    async (...args: any[]) => {
      setState({ data: null, loading: true, error: null });
      try {
        const result = await callback(...args);
        if (isMounted.current) {
          setState({ data: result, loading: false, error: null });
          onSuccess?.(result);
        }
        return result;
      } catch (err) {
        const error = err as ApiError;
        if (isMounted.current) {
          setState({ data: null, loading: false, error });
          onError?.(error);
        }
        throw error;
      }
    },
    [callback, onSuccess, onError]
  );

  return { ...state, execute };
}
