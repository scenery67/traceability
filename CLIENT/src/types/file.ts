export interface CommitFile {
  id: string;
  path: string;
  name: string;
  changeType: "ADD" | "MODIFY" | "DELETE";
  linkedUnitDesignCount: number;
}
