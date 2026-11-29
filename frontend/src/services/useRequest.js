import { useEffect, useRef, useState } from 'react';

export function useQuery(load, enabled = true) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState(null);

  useEffect(() => {
    if (!enabled) return;
    const controller = new AbortController();
    load(controller.signal).then(
      (data) => {
        if (!controller.signal.aborted) setResult({ load, attempt, data });
      },
      (error) => {
        if (!controller.signal.aborted) setResult({ load, attempt, error });
      },
    );
    return () => controller.abort();
  }, [load, enabled, attempt]);

  const current = enabled && result?.load === load && result?.attempt === attempt ? result : null;

  return {
    data: current?.data,
    error: current?.error,
    loading: enabled && !current,
    retry: () => setAttempt((value) => value + 1),
  };
}

export function useMutation() {
  const running = useRef(false);
  const [state, setState] = useState({ busy: false, error: null });

  async function run(action) {
    if (running.current) return;
    running.current = true;
    setState({ busy: true, error: null });
    try {
      await action();
      setState({ busy: false, error: null });
    } catch (error) {
      setState({ busy: false, error });
    } finally {
      running.current = false;
    }
  }

  return { ...state, run };
}
