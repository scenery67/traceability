import { useEffect, useState } from "react";
import { Card, Space, Typography } from "antd";
import CommitTable from "../components/CommitTable";
import ErrorAlert from "../components/ErrorAlert";
import LoadingBlock from "../components/LoadingBlock";
import { CommitSummary } from "../types/commit";
import { fetchCommits } from "../services/commitService";

const CommitListPage = () => {
  const [commits, setCommits] = useState<CommitSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    fetchCommits()
      .then((data) => {
        if (mounted) {
          setCommits(data);
          setError(null);
        }
      })
      .catch((err) => {
        if (mounted) {
          setError(err.message || "Commit 목록을 불러오지 못했습니다.");
        }
      })
      .finally(() => {
        if (mounted) {
          setLoading(false);
        }
      });

    return () => {
      mounted = false;
    };
  }, []);

  return (
    <Space direction="vertical" size="large" style={{ width: "100%" }}>
      <Card>
        <Typography.Title level={4} style={{ margin: 0 }}>
          Commit 목록
        </Typography.Title>
        <Typography.Text type="secondary">
          Webhook으로 수집된 커밋의 기본 정보를 확인합니다.
        </Typography.Text>
      </Card>

      {loading ? (
        <LoadingBlock />
      ) : error ? (
        <ErrorAlert message={error} />
      ) : (
        <CommitTable commits={commits} loading={false} />
      )}
    </Space>
  );
};

export default CommitListPage;
