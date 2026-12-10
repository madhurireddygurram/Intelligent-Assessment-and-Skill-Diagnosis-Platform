import { useEffect, useRef, useState } from 'react';

/**
 * Formats seconds into MM:SS or HH:MM:SS.
 */
export function formatDurationSeconds(totalSeconds) {
  const safe = Math.max(0, Math.floor(Number(totalSeconds) || 0));
  const hrs = Math.floor(safe / 3600);
  const mins = Math.floor((safe % 3600) / 60);
  const secs = safe % 60;

  const mm = String(mins).padStart(2, '0');
  const ss = String(secs).padStart(2, '0');

  if (hrs > 0) {
    return `${String(hrs).padStart(2, '0')}:${mm}:${ss}`;
  }
  return `${mm}:${ss}`;
}

/**
 * Formats ISO/LocalDateTime strings from Spring Boot cleanly.
 */
export function formatDateTime(value) {
  if (!value) return '—';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return String(value);
  return parsed.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

/**
 * Countdown hook synchronized with a backend time-fetch callback.
 */
export function useCountdown({ initialSeconds, active, syncIntervalMs = 20000, onSync, onExpire }) {
  const [secondsLeft, setSecondsLeft] = useState(
    initialSeconds != null ? Math.max(0, Number(initialSeconds)) : null
  );
  const expiredTriggeredRef = useRef(false);
  const onExpireRef = useRef(onExpire);
  const onSyncRef = useRef(onSync);

  onExpireRef.current = onExpire;
  onSyncRef.current = onSync;

  useEffect(() => {
    if (initialSeconds != null) {
      setSecondsLeft(Math.max(0, Number(initialSeconds)));
      if (Number(initialSeconds) > 0) {
        expiredTriggeredRef.current = false;
      }
    }
  }, [initialSeconds]);

  // 1-second local tick
  useEffect(() => {
    if (!active || secondsLeft === null) return undefined;

    if (secondsLeft <= 0) {
      if (!expiredTriggeredRef.current) {
        expiredTriggeredRef.current = true;
        onExpireRef.current?.();
      }
      return undefined;
    }

    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev === null) return null;
        if (prev <= 1) return 0;
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [active, secondsLeft]);

  // Periodic backend sync
  useEffect(() => {
    if (!active || !onSyncRef.current) return undefined;

    const syncTimer = setInterval(async () => {
      try {
        const serverSeconds = await onSyncRef.current();
        if (typeof serverSeconds === 'number' && !Number.isNaN(serverSeconds)) {
          setSecondsLeft(Math.max(0, serverSeconds));
        }
      } catch {
        // Ignore transient sync failures; local tick continues and next action validates with backend.
      }
    }, syncIntervalMs);

    return () => clearInterval(syncTimer);
  }, [active, syncIntervalMs]);

  return {
    secondsLeft,
    setSecondsLeft,
    formatted: secondsLeft === null ? '--:--' : formatDurationSeconds(secondsLeft),
  };
}

