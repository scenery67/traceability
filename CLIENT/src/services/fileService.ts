import apiClient from "./apiClient";
import { CommitFile } from "../types/file";
import { mockCommitFiles } from "./mockData";

const useMock = true;

export const fetchCommitFiles = async (commitId: string): Promise<CommitFile[]> => {
  if (useMock) {
    return Promise.resolve(mockCommitFiles[commitId] || []);
  }
  const response = await apiClient.get<CommitFile[]>(`/api/commits/${commitId}/files`);
  return response.data;
};
