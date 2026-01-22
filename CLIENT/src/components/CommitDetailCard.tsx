import { Card, Descriptions, Tag } from "antd";
import { CommitDetail } from "../types/commit";

interface Props {
  detail: CommitDetail;
}

const CommitDetailCard = ({ detail }: Props) => {
  return (
    <Card title="Commit 기본 정보">
      <Descriptions column={1} size="small">
        <Descriptions.Item label="Commit ID">
          <Tag color="blue">{detail.id}</Tag>
        </Descriptions.Item>
        <Descriptions.Item label="Message">{detail.message}</Descriptions.Item>
        <Descriptions.Item label="Author">{detail.author}</Descriptions.Item>
        <Descriptions.Item label="Date">{detail.committedAt}</Descriptions.Item>
      </Descriptions>
    </Card>
  );
};

export default CommitDetailCard;
