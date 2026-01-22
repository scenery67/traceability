import { useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import { Card, Space, Typography } from "antd";
import CommitDetailCard from "../components/CommitDetailCard";
import CommitFilesTable from "../components/CommitFilesTable";
import ErrorAlert from "../components/ErrorAlert";
import LoadingBlock from "../components/LoadingBlock";
import UnitDesignDrawer from "../components/UnitDesignDrawer";
import TraceabilityTree from "../components/TraceabilityTree";
import { CommitDetail } from "../types/commit";
import { CommitFile } from "../types/file";
import { UnitDesign } from "../types/unitDesign";
import { fetchCommitDetail } from "../services/commitService";
import { fetchCommitFiles } from "../services/fileService";
import { fetchUnitDesigns } from "../services/unitDesignService";

const CommitDetailPage = () => {
  const { commitId } = useParams();
  const [detail, setDetail] = useState<CommitDetail | null>(null);
  const [files, setFiles] = useState<CommitFile[]>([]);
  const [unitDesignsByFile, setUnitDesignsByFile] = useState<Record<string, UnitDesign[]>>({});
  const [selectedFile, setSelectedFile] = useState<CommitFile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!commitId) {
      setError("Commit ID가 없습니다.");
      setLoading(false);
      return;
    }

    let mounted = true;
    Promise.all([fetchCommitDetail(commitId), fetchCommitFiles(commitId)])
      .then(([detailData, fileData]) => {
        if (!mounted) return;
        setDetail(detailData);
        setFiles(fileData);
        setError(null);
      })
      .catch((err) => {
        if (mounted) {
          setError(err.message || "Commit 상세 정보를 불러오지 못했습니다.");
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
  }, [commitId]);

  const handleSelectFile = async (file: CommitFile) => {
    setSelectedFile(file);
    if (!unitDesignsByFile[file.id]) {
      try {
        const unitDesigns = await fetchUnitDesigns(file.id);
        setUnitDesignsByFile((prev) => ({ ...prev, [file.id]: unitDesigns }));
      } catch (err: any) {
        setError(err.message || "Unit Design 정보를 불러오지 못했습니다.");
      }
    }
  };

  const currentUnitDesigns = useMemo(() => {
    if (!selectedFile) return [];
    return unitDesignsByFile[selectedFile.id] || [];
  }, [selectedFile, unitDesignsByFile]);

  return (
    <Space direction="vertical" size="large" style={{ width: "100%" }}>
      <Card>
        <Typography.Title level={4} style={{ margin: 0 }}>
          Commit 상세
        </Typography.Title>
        <Typography.Text type="secondary">
          파일 변경과 Unit Design 연결 상태를 확인합니다.
        </Typography.Text>
      </Card>

      {loading ? (
        <LoadingBlock />
      ) : error ? (
        <ErrorAlert message={error} />
      ) : (
        <>
          {detail && <CommitDetailCard detail={detail} />}
          <Card title="변경 파일 목록">
            <CommitFilesTable files={files} loading={false} onSelect={handleSelectFile} />
          </Card>
          <TraceabilityTree commit={detail} files={files} unitDesignsByFile={unitDesignsByFile} />
        </>
      )}

      <UnitDesignDrawer
        open={!!selectedFile}
        fileName={selectedFile?.name || ""}
        unitDesigns={currentUnitDesigns}
        onClose={() => setSelectedFile(null)}
      />
    </Space>
  );
};

export default CommitDetailPage;
