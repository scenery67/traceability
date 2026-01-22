import { Table, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { CommitFile } from "../types/file";

interface Props {
  files: CommitFile[];
  loading: boolean;
  onSelect: (file: CommitFile) => void;
}

const changeTypeColor = (type: CommitFile["changeType"]) => {
  switch (type) {
    case "ADD":
      return "green";
    case "DELETE":
      return "red";
    default:
      return "gold";
  }
};

const CommitFilesTable = ({ files, loading, onSelect }: Props) => {
  const columns: ColumnsType<CommitFile> = [
    {
      title: "File Path",
      dataIndex: "path",
    },
    {
      title: "File Name",
      dataIndex: "name",
      width: 200,
    },
    {
      title: "변경 유형",
      dataIndex: "changeType",
      width: 140,
      render: (value: CommitFile["changeType"]) => (
        <Tag color={changeTypeColor(value)}>{value}</Tag>
      ),
    },
    {
      title: "연결된 Unit Design 수",
      dataIndex: "linkedUnitDesignCount",
      width: 180,
    },
  ];

  return (
    <Table
      rowKey="id"
      columns={columns}
      dataSource={files}
      loading={loading}
      pagination={false}
      onRow={(record) => ({
        onClick: () => onSelect(record),
        style: { cursor: "pointer" },
      })}
    />
  );
};

export default CommitFilesTable;
