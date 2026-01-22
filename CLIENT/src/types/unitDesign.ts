export interface UnitDesign {
  id: string;
  name: string;
  description: string;
  hasHistory: boolean;
  matchedBy: "CLASS_NAME" | "FILE_NAME" | "MANUAL";
}
