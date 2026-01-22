import { Route, Routes, Navigate } from "react-router-dom";
import MainLayout from "./components/layout/MainLayout";
import CommitListPage from "./pages/CommitListPage";
import CommitDetailPage from "./pages/CommitDetailPage";

const App = () => {
  return (
    <Routes>
      <Route element={<MainLayout />}>
        <Route path="/" element={<Navigate to="/commits" replace />} />
        <Route path="/commits" element={<CommitListPage />} />
        <Route path="/commits/:commitId" element={<CommitDetailPage />} />
      </Route>
    </Routes>
  );
};

export default App;
