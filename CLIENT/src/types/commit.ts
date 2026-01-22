export interface CommitSummary {
  id: string;
  shortId: string;
  message: string;
  author: string;
  committedAt: string;
  changedFileCount: number;
}

export interface CommitDetail {
  id: string;
  message: string;
  author: string;
  committedAt: string;
}
