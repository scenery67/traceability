import apiClient from "./apiClient";
import { CommitDetail, CommitSummary } from "../types/commit";
import { mockCommits, mockCommitDetails } from "./mockData";

const useMock = true;

export const fetchCommits = async (): Promise<CommitSummary[]> => {
  if (useMock) {
    return Promise.resolve(mockCommits);
  }
  const response = await apiClient.get<CommitSummary[]>("/api/commits");
  return response.data;
};

export const fetchCommitDetail = async (commitId: string): Promise<CommitDetail> => {
  if (useMock) {
    const detail = mockCommitDetails[commitId];
    if (!detail) {
      throw new Error("Commit not found");
    }
    return Promise.resolve(detail);
  }
  const response = await apiClient.get<CommitDetail>(`/api/commits/${commitId}`);
  return response.data;
};
