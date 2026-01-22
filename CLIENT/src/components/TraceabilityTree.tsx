import { Card, Tree } from "antd";
import { CommitDetail } from "../types/commit";
import { CommitFile } from "../types/file";
import { UnitDesign } from "../types/unitDesign";

interface Props {
  commit: CommitDetail | null;
  files: CommitFile[];
  unitDesignsByFile: Record<string, UnitDesign[]>;
}

const TraceabilityTree = ({ commit, files, unitDesignsByFile }: Props) => {
  const treeData = [
    {
      title: commit ? `Commit ${commit.id}` : "Commit",
      key: "commit-root",
      children: files.map((file) => ({
        title: `${file.name} (${file.changeType})`,
        key: `file-${file.id}`,
        children: (unitDesignsByFile[file.id] || []).map((unit) => ({
          title: `${unit.name} [${unit.matchedBy}]`,
          key: `unit-${file.id}-${unit.id}`,
        })),
      })),
    },
  ];

  return (
    <Card title="추적성(Commit → File → Unit Design)">
      <Tree treeData={treeData} defaultExpandAll />
    </Card>
  );
};

export default TraceabilityTree;
