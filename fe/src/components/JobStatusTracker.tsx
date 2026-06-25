'use client';

import { useQuery } from '@tanstack/react-query';
import { batchJobService } from '@/services/batchJobService';
import { CheckCircle2, AlertCircle, Loader2 } from 'lucide-react';
import clsx from 'clsx';
import { ErrorLogTable } from './ErrorLogTable';
import { PreviewDataTable } from './PreviewDataTable';

export function JobStatusTracker({ jobId }: { jobId: string }) {
  const { data: job, isLoading, isError } = useQuery({
    queryKey: ['job', jobId],
    queryFn: () => batchJobService.getJobStatus(jobId),
    refetchInterval: (query) => {
        const state = query.state?.data?.state;
        if (state === 'COMPLETED' || state === 'FAILED') {
            return false; // stop polling
        }
        return 2000; // poll every 2s
    },
  });

  if (isLoading) return <div className="text-sm text-zinc-500">Memuat status...</div>;
  if (isError || !job) return <div className="text-sm text-red-500">Gagal mengambil status job.</div>;

  const isCompleted = job.state === 'COMPLETED';
  const isFailed = job.state === 'FAILED';
  const isProcessing = job.state === 'PROCESSING';

  const executionTimeMs = job.endTime && job.startTime 
    ? new Date(job.endTime).getTime() - new Date(job.startTime).getTime() 
    : (job.startTime ? new Date().getTime() - new Date(job.startTime).getTime() : 0);
  const executionTimeSeconds = (executionTimeMs / 1000).toFixed(1);

  return (
    <div className="border border-zinc-200 bg-white p-6 shadow-sm flex flex-col space-y-6 rounded-md">
      <div className="flex items-center justify-between pb-4 border-b border-zinc-100">
        <h3 className="font-semibold text-zinc-900 text-sm tracking-tight">{job.filename}</h3>
        <div className="flex items-center space-x-2 text-[11px] font-bold uppercase tracking-wider bg-zinc-50 px-2 py-1 border border-zinc-200">
          {isProcessing && <><Loader2 className="h-4 w-4 animate-spin text-zinc-500" /> <span className="text-zinc-600">Processing</span></>}
          {isCompleted && <><CheckCircle2 className="h-4 w-4 text-emerald-600" /> <span className="text-emerald-700">Completed</span></>}
          {isFailed && <><AlertCircle className="h-4 w-4 text-red-600" /> <span className="text-red-700">Failed</span></>}
          {job.state === 'PENDING' && <span className="text-zinc-500">Pending</span>}
        </div>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="border border-zinc-200 bg-white p-4 shadow-sm rounded-md">
          <p className="text-xs text-zinc-500 uppercase font-semibold">Total Baris</p>
          <p className="text-2xl font-semibold text-zinc-900 mt-1">{job.totalRecords || 0}</p>
        </div>
        <div className="border border-zinc-200 bg-white p-4 shadow-sm rounded-md">
          <p className="text-xs text-zinc-500 uppercase font-semibold">Diproses</p>
          <p className="text-2xl font-semibold text-zinc-900 mt-1">{job.processedRecords || 0}</p>
        </div>
        <div className="border border-zinc-200 bg-white p-4 shadow-sm rounded-md">
          <p className="text-xs text-zinc-500 uppercase font-semibold">Gagal</p>
          <p className="text-2xl font-semibold text-red-600 mt-1">{job.failedRecords || 0}</p>
        </div>
        <div className="border border-zinc-200 bg-white p-4 shadow-sm rounded-md">
          <p className="text-xs text-zinc-500 uppercase font-semibold">Waktu Eksekusi</p>
          <p className="text-2xl font-semibold text-zinc-900 mt-1">{executionTimeSeconds}s</p>
        </div>
      </div>

      {job.errorMessage && (
        <div className="bg-red-50 border border-red-200 p-4 text-sm text-red-800 rounded-md">
          <span className="font-semibold block mb-1">Pesan Error:</span>
          {job.errorMessage}
        </div>
      )}

      {job.failedRecords && job.failedRecords > 0 ? (
        <div className="pt-4 border-t border-zinc-200">
          <h4 className="text-sm font-semibold text-zinc-900 mb-4">Log Error (Baris yang Gagal)</h4>
          <ErrorLogTable jobId={jobId} />
        </div>
      ) : null}

      {job.processedRecords && job.processedRecords > 0 ? (
        <div className="pt-4 border-t border-zinc-200">
          <h4 className="text-sm font-semibold text-zinc-900 mb-4">Preview Data (Baris Sukses)</h4>
          <PreviewDataTable jobId={jobId} />
        </div>
      ) : null}
    </div>
  );
}
