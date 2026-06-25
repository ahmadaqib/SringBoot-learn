'use client';

import { useState } from 'react';
import { JobUploader } from '@/components/JobUploader';
import { JobStatusTracker } from '@/components/JobStatusTracker';
import { JobCommandMenu } from '@/components/JobCommandMenu';

export default function Home() {
  const [activeJobId, setActiveJobId] = useState<string | null>(null);

  return (
    <main className="flex-1 bg-zinc-50 p-8">
      <div className="max-w-4xl mx-auto space-y-8">
        <header className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-semibold text-zinc-900 tracking-tight">Batch Processing Engine</h1>
            <p className="text-sm text-zinc-500 mt-1">Sistem Pemrosesan Data Massal</p>
          </div>
          <JobCommandMenu onSelectJob={(id) => setActiveJobId(id)} />
        </header>

        <section className="bg-white border border-zinc-200 p-6 shadow-sm">
          <h2 className="text-sm font-semibold text-zinc-900 mb-4 uppercase tracking-wider">Unggah Data Baru</h2>
          <JobUploader onUploadSuccess={(id) => setActiveJobId(id)} />
        </section>

        {activeJobId && (
          <section>
             <h2 className="text-sm font-semibold text-zinc-900 mb-4 uppercase tracking-wider">Status Pemrosesan</h2>
            <JobStatusTracker jobId={activeJobId} />
          </section>
        )}
      </div>
    </main>
  );
}
