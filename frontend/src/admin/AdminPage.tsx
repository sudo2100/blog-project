import { useState } from "react";
import AdminDashboardTab from "./AdminDashboardTab";
import AdminUsersTab from "./AdminUsersTab";
import AdminPostsTab from "./AdminPostsTab";

type Tab = "dashboard" | "users" | "posts";

const TABS: { key: Tab; label: string }[] = [
  { key: "dashboard", label: "대시보드" },
  { key: "users", label: "회원 관리" },
  { key: "posts", label: "글 관리" },
];

const AdminPage = () => {
  const [tab, setTab] = useState<Tab>("dashboard");

  return (
    <div className="mx-auto" style={{ maxWidth: 960 }}>
      <h2 className="mb-3">관리자</h2>
      <ul className="nav nav-tabs mb-4">
        {TABS.map(t => (
          <li className="nav-item" key={t.key}>
            <button type="button" className={`nav-link ${tab === t.key ? "active" : ""}`}
              onClick={() => setTab(t.key)}>
              {t.label}
            </button>
          </li>
        ))}
      </ul>
      {/* 탭을 바꿀 때마다 새로 마운트되어 최신 데이터를 다시 불러온다 */}
      {tab === "dashboard" && <AdminDashboardTab />}
      {tab === "users" && <AdminUsersTab />}
      {tab === "posts" && <AdminPostsTab />}
    </div>
  );
}

export default AdminPage;
