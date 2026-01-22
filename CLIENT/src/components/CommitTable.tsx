import { Button, Table, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { CommitSummary } from "../types/commit";
import { useNavigate } from "react-router-dom";

interface Props {
  commits: CommitSummary[];
  loading: boolean;
}

const CommitTable = ({ commits, loading }: Props) => {
  const navigate = useNavigate();

  const columns: ColumnsType<CommitSummary> = [
    {
      title: "Commit ID",
      dataIndex: "shortId",
      width: 140,
      render: (value: string) => <Tag color="blue">{value}</Tag>,
    },
    {
      title: "Commit Message",
      dataIndex: "message",
    },
    {
      title: "Author",
      dataIndex: "author",
      width: 160,
    },
    {
      title: "Commit Date",
      dataIndex: "committedAt",
      width: 180,
    },
    {
      title: "변경 파일 수",
      dataIndex: "changedFileCount",
      width: 120,
    },
    {
      title: "상세",
      key: "action",
      width: 100,
      render: (_, record) => (
        <Button type="link" onClick={() => navigate(`/commits/${record.id}`)}>
          보기
        </Button>
      ),
    },
  ];

  return (
    <Table
      rowKey="id"
      columns={columns}
      dataSource={commits}
      loading={loading}
      pagination={false}
    />
  );
};

export default CommitTable;
