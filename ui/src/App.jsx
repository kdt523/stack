import { useEffect, useState } from 'react';
import { getState, push } from './api.js';

export default function App() {
  const [items, setItems] = useState([]);
  const [input, setInput] = useState('');

  useEffect(() => {
    getState().then((s) => setItems(s.items));
  }, []);

  async function handlePush() {
    const s = await push(input);
    setItems(s.items);
    setInput('');
  }

  return (
    <main className="p-8 font-sans">
      <h1 className="mb-4 text-2xl font-bold">Stack Inspector</h1>

      <div className="mb-4 flex gap-2">
        <input
          className="rounded border px-2 py-1"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Value"
        />
        <button className="rounded border px-3 py-1" onClick={handlePush}>
          Push
        </button>
        {/* TODO: Pop, Clear, min, size */}
      </div>

      <ul className="w-64">
        {items.map((v, i) => (
          <li key={i} className="my-0.5 border px-2 py-1">
            {v} {i === 0 && <span className="ml-2 text-xs font-bold">TOP</span>}
          </li>
        ))}
      </ul>
    </main>
  );
}
