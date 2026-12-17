// 서버 날짜 "2026-12-07T21:16:48.43" → "2026-12-07 21:16"
// (관리자 화면과 댓글에서 같이 쓴다. 값이 없으면 "-")
export function formatDate(value: string | null | undefined): string {
  return value ? value.slice(0, 16).replace("T", " ") : "-";
}
