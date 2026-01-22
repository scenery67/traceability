import apiClient from "./apiClient";
import { UnitDesign } from "../types/unitDesign";
import { mockUnitDesigns } from "./mockData";

const useMock = true;

export const fetchUnitDesigns = async (fileId: string): Promise<UnitDesign[]> => {
  if (useMock) {
    return Promise.resolve(mockUnitDesigns[fileId] || []);
  }
  const response = await apiClient.get<UnitDesign[]>(`/api/files/${fileId}/unit-designs`);
  return response.data;
};
