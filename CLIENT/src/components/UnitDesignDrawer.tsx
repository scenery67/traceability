import { Drawer, List, Tag, Typography } from "antd";
import { UnitDesign } from "../types/unitDesign";

interface Props {
  open: boolean;
  fileName: string;
  unitDesigns: UnitDesign[];
  onClose: () => void;
}

const matchLabel = (matchedBy: UnitDesign["matchedBy"]) => {
  switch (matchedBy) {
    case "CLASS_NAME":
      return "클래스명 기반";
    case "FILE_NAME":
      return "파일명 기반";
    case "MANUAL":
      return "수동 연결";
    default:
      return matchedBy;
  }
};

const UnitDesignDrawer = ({ open, fileName, unitDesigns, onClose }: Props) => {
  return (
    <Drawer title={`Unit Design 연결 상태: ${fileName}`} open={open} onClose={onClose} width={520}>
      <List
        dataSource={unitDesigns}
        locale={{ emptyText: "연결된 Unit Design이 없습니다." }}
        renderItem={(item) => (
          <List.Item>
            <List.Item.Meta
              title={
                <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
                  <Typography.Text strong>{item.name}</Typography.Text>
                  <Tag>{item.id}</Tag>
                  <Tag color={item.hasHistory ? "blue" : "default"}>
                    {item.hasHistory ? "History 있음" : "History 없음"}
                  </Tag>
                </div>
              }
              description={
                <>
                  <div>{item.description}</div>
                  <div>
                    <Tag color="purple">{matchLabel(item.matchedBy)}</Tag>
                  </div>
                </>
              }
            />
          </List.Item>
        )}
      />
    </Drawer>
  );
};

export default UnitDesignDrawer;
