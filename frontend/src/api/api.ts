
import axios from "axios";
import { tokenStorage } from "../auth/tokenStorage";

// .env 가 없어서 VITE_API_URL 이 비어 있으면 "undefined/api" 로 요청이 가서
// Vite 의 index.html 이 응답으로 돌아온다. 이를 막기 위해 기본값을 둔다.
const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

const api = axios.create({
  baseURL: `${API_URL}/api`,
});

// 모든 요청에 저장된 토큰을 Authorization 헤더로 붙인다
api.interceptors.request.use(config => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 토큰이 만료되었거나 잘못되어 401 이 오면 저장된 토큰을 지운다
api.interceptors.response.use(
  res => res,
  err => {
    if (axios.isAxiosError(err) && err.response?.status === 401) {
      tokenStorage.clear();
    }
    return Promise.reject(err);
  }
);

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
