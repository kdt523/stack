import { useEffect, useState } from 'react';
import { clear, getState, pop, push } from './api.js';
import { validateValue } from './validation.js';

const EMPTY = { items: [], size: 0, top: null, min: null };

export default function App() {
  const [stack, setStack] = useState(EMPTY);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(true);
  const [message, setMessage] = useState(null); // { kind: 'success' | 'error', text }

  // One request at a time: buttons are disabled while busy, so clicks can't interleave,
  // and the screen is always replaced by the state the server returned.
  async function run(action) {
    setBusy(true);
    try {
      const text = await action();
      setMessage(text ? { kind: 'success', text } : null);
    } catch (e) {
      setMessage({ kind: 'error', text: e.message });
      // The operation failed; re-read so the screen still matches the server.
      try {
        setStack(await getState());
      } catch {
        // Server unreachable; keep the last known state and the error message.
      }
    } finally {
      setBusy(false);
    }
  }

  useEffect(() => {
    run(async () => {
      setStack(await getState());
    });
  }, []);

  const inputError = input === '' ? null : validateValue(input);

  function handlePush() {
    const error = validateValue(input);
    if (error) {
      setMessage({ kind: 'error', text: error });
      return;
    }
    run(async () => {
      setStack(await push(input));
      setInput('');
      return `Pushed ${input}`;
    });
  }

  function handlePop() {
    run(async () => {
      const result = await pop();
      setStack(result.state);
      return `Popped ${result.popped}`;
    });
  }

  function handleClear() {
    run(async () => {
      setStack(await clear());
      return 'Stack cleared';
    });
  }

  const empty = stack.size === 0;
  // items are bottom first; draw top first.
  const rows = stack.items.map((value, index) => ({ value, index })).reverse();

  return (
    <main className="mx-auto max-w-xl p-8 font-sans text-slate-800">
      <h1 className="mb-6 text-2xl font-bold">Stack Inspector</h1>

      <form
        className="flex gap-2"
        onSubmit={(e) => {
          e.preventDefault();
          handlePush();
        }}
      >
        <input
          className={`flex-1 rounded-lg border px-3 py-2 font-mono outline-none focus:ring-2 ${
            inputError ? 'border-red-400 focus:ring-red-200' : 'border-slate-300 focus:ring-indigo-200'
          }`}
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="64-bit integer, e.g. -42"
          aria-label="Value to push"
          aria-invalid={inputError !== null}
          autoFocus
        />
        <button
          type="submit"
          className="rounded-lg bg-indigo-600 px-4 py-2 font-medium text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={busy || input === '' || inputError !== null}
        >
          Push
        </button>
        <button
          type="button"
          className="rounded-lg border border-slate-300 px-4 py-2 font-medium hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50"
          onClick={handlePop}
          disabled={busy || empty}
        >
          Pop
        </button>
        <button
          type="button"
          className="rounded-lg border border-red-300 px-4 py-2 font-medium text-red-700 hover:bg-red-50 disabled:cursor-not-allowed disabled:opacity-50"
          onClick={handleClear}
          disabled={busy || empty}
        >
          Clear
        </button>
      </form>

      <p className="mt-1 h-5 text-sm text-red-600">{inputError}</p>

      <div className="mb-4 flex h-6 items-center text-sm" role="status" aria-live="polite">
        {busy ? (
          <span className="text-slate-500">Working…</span>
        ) : message ? (
          <span className={message.kind === 'error' ? 'text-red-600' : 'text-green-700'}>{message.text}</span>
        ) : null}
      </div>

      <dl className="mb-4 flex gap-6 text-sm">
        <div>
          <dt className="inline text-slate-500">Size: </dt>
          <dd className="inline font-mono font-semibold">{stack.size}</dd>
        </div>
        <div className="min-w-0">
          <dt className="inline text-slate-500">Min: </dt>
          <dd className="inline break-all font-mono font-semibold text-emerald-700">{stack.min ?? '–'}</dd>
        </div>
      </dl>

      <div className="w-full max-w-sm rounded-b-xl border-x-4 border-b-4 border-slate-400 p-2">
        {empty ? (
          <p className="py-6 text-center text-sm text-slate-400">The stack is empty</p>
        ) : (
          <ol className="flex flex-col gap-1">
            {rows.map(({ value, index }) => {
              const isTop = index === stack.size - 1;
              const isMin = value === stack.min;
              return (
                <li
                  key={index}
                  className={`flex items-center justify-between gap-2 rounded-md border px-3 py-2 font-mono ${
                    isMin ? 'border-emerald-400 bg-emerald-50' : 'border-slate-200 bg-white'
                  } ${isTop ? 'ring-2 ring-indigo-400' : ''}`}
                >
                  <span className="break-all">{value}</span>
                  <span className="flex shrink-0 gap-1">
                    {isMin && (
                      <span className="rounded bg-emerald-600 px-1.5 text-xs font-bold text-white">MIN</span>
                    )}
                    {isTop && (
                      <span className="rounded bg-indigo-600 px-1.5 text-xs font-bold text-white">TOP</span>
                    )}
                  </span>
                </li>
              );
            })}
          </ol>
        )}
      </div>
    </main>
  );
}
