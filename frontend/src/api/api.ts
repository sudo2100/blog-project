
import axios from "axios";

const api = axios.create({
  baseURL: `${import.meta.env.VITE_API_URL}/api`,
  // 세션 쿠키(JSESSIONID)를 함께 보내기 위해 필요.
  // JWT 로 바꾸면 이 옵션 대신 Authorization 헤더를 붙이는 인터셉터를 추가하면 된다.
  withCredentials: true,
});

//에러 처리
export function getErrorMessage(err: unknown): string{
  if(axios.isAxiosError(err)){
    return err.response?.data?.error ?? err.response?.data?.message ?? err.message;
  }
  return "알 수 없는 오류가 발생했습니다."
}

export function isUnauthorized(err: unknown): boolean{
  return axios.isAxiosError(err) && err.response?.status === 401;
}

export default api;
