import { Layout, Menu, Typography } from "antd";
import { Outlet, useLocation, useNavigate } from "react-router-dom";

const { Header, Content, Sider } = Layout;

const MainLayout = () => {
  const location = useLocation();
  const navigate = useNavigate();

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Sider theme="dark" width={240}>
        <div style={{ padding: "16px" }}>
          <Typography.Title level={4} style={{ color: "#fff", margin: 0 }}>
            Traceability Admin
          </Typography.Title>
          <Typography.Text style={{ color: "#aaa" }}>
            Commit ↔ Unit Design
          </Typography.Text>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={[
            {
              key: "/commits",
              label: "Commits",
              onClick: () => navigate("/commits"),
            },
          ]}
        />
      </Sider>
      <Layout>
        <Header style={{ background: "#fff", padding: "0 24px" }}>
          <Typography.Title level={3} style={{ margin: 0 }}>
            Git Commit ↔ Unit Design 추적성
          </Typography.Title>
        </Header>
        <Content style={{ padding: "24px" }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
};

export default MainLayout;
