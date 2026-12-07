// 액세스 토큰 보관소. 저장 위치를 바꾸고 싶으면 이 파일만 수정하면 된다.
const TOKEN_KEY = "accessToken";

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};
