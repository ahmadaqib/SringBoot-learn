'use client';

import { useState, useCallback } from 'react';
import { useMutation } from '@tanstack/react-query';
import { batchJobService } from '@/services/batchJobService';
import { UploadCloud } from 'lucide-react';
import clsx from 'clsx';
import { toast } from "sonner";

interface JobUploaderProps {
  onUploadSuccess: (jobId: string) => void;
}

export function JobUploader({ onUploadSuccess }: JobUploaderProps) {
  const [isDragging, setIsDragging] = useState(false);

  const uploadMutation = useMutation({
    mutationFn: (file: File) => batchJobService.uploadJob(file),
    onSuccess: (jobId) => {
      toast.success("File berhasil diunggah", {
        description: "Batch job telah ditambahkan ke antrean.",
      });
      onUploadSuccess(jobId);
    },
    onError: (error) => {
      console.error("Upload failed", error);
      toast.error("Gagal mengunggah file", {
        description: "Periksa format file dan coba lagi.",
      });
    }
  });

  const handleDrop = useCallback((e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    setIsDragging(false);
    
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      const file = e.dataTransfer.files[0];
      if (file.type === 'text/csv' || file.name.endsWith('.csv')) {
        uploadMutation.mutate(file);
      } else {
        alert("Harap unggah file CSV.");
      }
    }
  }, [uploadMutation]);

  const handleDragOver = useCallback((e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    setIsDragging(true);
  }, []);

  const handleDragLeave = useCallback((e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    setIsDragging(false);
  }, []);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      uploadMutation.mutate(e.target.files[0]);
    }
  };

  return (
    <div 
      className={clsx(
        "border-2 border-dashed flex flex-col items-center justify-center p-12 text-center transition-colors relative",
        isDragging ? "border-black bg-zinc-50" : "border-zinc-300 bg-zinc-50"
      )}
      onDrop={handleDrop}
      onDragOver={handleDragOver}
      onDragLeave={handleDragLeave}
    >
      <input 
        type="file" 
        accept=".csv" 
        onChange={handleFileChange}
        className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
        disabled={uploadMutation.isPending}
      />
      
      <UploadCloud className="h-10 w-10 text-zinc-400 mb-4" />
      <h3 className="text-sm font-semibold text-zinc-900">
        {uploadMutation.isPending ? "Mengunggah..." : "Seret & Letakkan file CSV di sini"}
      </h3>
      <p className="mt-1 text-xs text-zinc-500">atau klik untuk memilih file</p>
    </div>
  );
}
