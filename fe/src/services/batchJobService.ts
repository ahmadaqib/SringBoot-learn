import api from './api';

export interface BatchJob {
    id: string;
    filename: string;
    state: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
    startTime: string;
    endTime: string | null;
    totalRecords: number;
    processedRecords: number;
    failedRecords: number;
    errorMessage: string | null;
}

export interface ErrorLog {
    id: string;
    batchJobId: string;
    lineNumber: number;
    rawData: string;
    errorMessage: string;
    createdAt: string;
}

export interface PreviewRecord {
    id: string;
    batchJobId: string;
    payload: string;
    createdAt: string;
}

export const batchJobService = {
    uploadJob: async (file: File): Promise<string> => {
        const formData = new FormData();
        formData.append('file', file);
        const response = await api.post<string>('/jobs/upload', formData, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        });
        return response.data;
    },

    getJobs: async (): Promise<BatchJob[]> => {
        const response = await api.get<BatchJob[]>('/jobs');
        return response.data;
    },

    getJobStatus: async (jobId: string): Promise<BatchJob> => {
        const response = await api.get<BatchJob>(`/jobs/${jobId}`);
        return response.data;
    },

    getJobErrors: async (jobId: string): Promise<ErrorLog[]> => {
        const response = await api.get<ErrorLog[]>(`/jobs/${jobId}/errors`);
        return response.data;
    },

    getJobPreview: async (jobId: string, limit: number = 10): Promise<PreviewRecord[]> => {
        const response = await api.get<PreviewRecord[]>(`/jobs/${jobId}/preview?limit=${limit}`);
        return response.data;
    }
};
