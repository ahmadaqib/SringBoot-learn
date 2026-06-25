'use client';

import * as React from "react";
import { useQuery } from "@tanstack/react-query";
import { batchJobService } from "@/services/batchJobService";
import { Search } from "lucide-react";
import {
  CommandDialog,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/components/ui/command";

export function JobCommandMenu({ onSelectJob }: { onSelectJob: (jobId: string) => void }) {
  const [open, setOpen] = React.useState(false);

  const { data: jobs } = useQuery({
    queryKey: ['all-jobs'],
    queryFn: () => batchJobService.getJobs(),
    enabled: open,
  });

  React.useEffect(() => {
    const down = (e: KeyboardEvent) => {
      if (e.key === "k" && (e.metaKey || e.ctrlKey)) {
        e.preventDefault();
        setOpen((open) => !open);
      }
    };

    document.addEventListener("keydown", down);
    return () => document.removeEventListener("keydown", down);
  }, []);

  return (
    <>
      <div 
        className="text-sm text-zinc-500 flex items-center gap-2 cursor-pointer border border-zinc-200 px-3 py-1.5 hover:bg-zinc-50 w-full sm:w-auto shadow-sm"
        onClick={() => setOpen(true)}
      >
        <Search className="w-4 h-4" />
        <span>Cari riwayat pekerjaan...</span>
        <kbd className="pointer-events-none inline-flex h-5 select-none items-center gap-1 bg-zinc-100 px-1.5 font-mono text-[10px] font-medium text-zinc-600 ml-auto border border-zinc-200">
          <span className="text-xs">⌘</span>K
        </kbd>
      </div>
      
      <CommandDialog open={open} onOpenChange={setOpen}>
        <CommandInput placeholder="Ketik nama file untuk mencari..." className="border-b border-zinc-200" />
        <CommandList className="max-h-[300px]">
          <CommandEmpty>Pekerjaan tidak ditemukan.</CommandEmpty>
          <CommandGroup heading="Riwayat Pekerjaan (Batch Jobs)">
            {jobs?.map((job) => (
              <CommandItem 
                key={job.id} 
                value={job.filename} 
                onSelect={() => {
                  onSelectJob(job.id);
                  setOpen(false);
                }}
                className="cursor-pointer"
              >
                <span>{job.filename}</span>
                <span className="ml-auto text-xs text-zinc-500">
                  {new Date(job.startTime).toLocaleString()}
                </span>
              </CommandItem>
            ))}
          </CommandGroup>
        </CommandList>
      </CommandDialog>
    </>
  );
}
