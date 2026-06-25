'use client';

import { useQuery } from '@tanstack/react-query';
import { batchJobService } from '@/services/batchJobService';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Loader2, AlertTriangle } from 'lucide-react';

export function ErrorLogTable({ jobId }: { jobId: string }) {
  const { data: errors, isLoading, isError } = useQuery({
    queryKey: ['job-errors', jobId],
    queryFn: () => batchJobService.getJobErrors(jobId),
    refetchInterval: 3000,
  });

  if (isLoading) {
    return (
      <div className="flex justify-center p-8 border border-zinc-200">
        <Loader2 className="h-4 w-4 animate-spin text-zinc-500" />
      </div>
    );
  }

  if (isError) {
    return (
      <div className="p-4 border border-zinc-200 text-sm text-red-600 bg-red-50 flex items-center">
        <AlertTriangle className="h-4 w-4 mr-2" /> Gagal memuat data error log.
      </div>
    );
  }

  if (!errors || errors.length === 0) {
    return (
      <div className="p-8 border border-zinc-200 text-sm text-zinc-500 text-center">
        Tidak ada baris data yang gagal diproses.
      </div>
    );
  }

  return (
    <div className="border border-zinc-200 bg-white shadow-sm overflow-hidden">
      <Table>
        <TableHeader className="bg-transparent border-b border-zinc-200">
          <TableRow className="hover:bg-transparent">
            <TableHead className="w-[100px] text-xs font-bold uppercase tracking-wider text-zinc-900">Baris</TableHead>
            <TableHead className="text-xs font-bold uppercase tracking-wider text-zinc-900">Pesan Error</TableHead>
            <TableHead className="text-xs font-bold uppercase tracking-wider text-zinc-900 hidden md:table-cell">Data Mentah</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {errors.map((error) => (
            <TableRow key={error.id} className="border-b border-zinc-200 hover:bg-zinc-50">
              <TableCell className="font-medium text-sm text-zinc-900">{error.lineNumber > 0 ? error.lineNumber : '-'}</TableCell>
              <TableCell className="text-sm text-red-600 font-medium">{error.errorMessage}</TableCell>
              <TableCell className="text-xs text-zinc-500 font-mono hidden md:table-cell break-all">
                {error.rawData}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}
