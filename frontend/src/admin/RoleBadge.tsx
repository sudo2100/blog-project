const RoleBadge = ({ role }: { role: string }) => (
  <span className={`badge ${role === "ADMIN" ? "text-bg-danger" : "text-bg-secondary"}`}>{role}</span>
);

export default RoleBadge;
