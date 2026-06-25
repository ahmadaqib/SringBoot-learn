'use client';

import { useQuery } from '@tanstack/react-query';
import { batchJobService } from '@/services/batchJobService';
import { Loader2 } from 'lucide-react';

export function PreviewDataTable({ jobId }: { jobId: string }) {
    const { data: records, isLoading, isError } = useQuery({
        queryKey: ['job-preview', jobId],
        queryFn: () => batchJobService.getJobPreview(jobId, 10),
    });

    if (isLoading) {
        return (
            <div className="flex items-center justify-center p-8">
                <Loader2 className="h-6 w-6 animate-spin text-zinc-400" />
            </div>
        );
    }

    if (isError || !records) {
        return <div className="p-4 text-sm text-red-500">Gagal memuat pratinjau data.</div>;
    }

    if (records.length === 0) {
        return <div className="p-4 text-sm text-zinc-500 italic">Tidak ada data yang berhasil diproses untuk ditampilkan.</div>;
    }

    // Try to parse the first payload to get headers
    let headers: string[] = [];
    let parsedRecords: any[] = [];
    
    try {
        parsedRecords = records.map(r => JSON.parse(r.payload));
        if (parsedRecords.length > 0) {
            headers = Object.keys(parsedRecords[0]);
        }
    } catch (e) {
        return <div className="p-4 text-sm text-red-500">Data rusak atau bukan format JSON yang valid.</div>;
    }

    return (
        <div className="overflow-x-auto border border-zinc-200 rounded-md">
            <table className="min-w-full divide-y divide-zinc-200 text-sm">
                <thead className="bg-zinc-50">
                    <tr>
                        {headers.map(header => (
                            <th 
                                key={header} 
                                scope="col" 
                                className="px-4 py-3 text-left font-semibold text-zinc-900 uppercase tracking-wider text-[11px]"
                            >
                                {header}
                            </th>
                        ))}
                    </tr>
                </thead>
                <tbody className="bg-white divide-y divide-zinc-200">
                    {parsedRecords.map((row, index) => (
                        <tr key={index} className="hover:bg-zinc-50 transition-colors">
                            {headers.map(header => (
                                <td key={header} className="px-4 py-3 text-zinc-600 whitespace-nowrap">
                                    {row[header]?.toString() || '-'}
                                </td>
                            ))}
                        </tr>
                    ))}
                </tbody>
            </table>
            <div className="bg-zinc-50 border-t border-zinc-200 p-3 text-xs text-zinc-500 text-center">
                Menampilkan {records.length} baris pertama
            </div>
        </div>
    );
}
