
import axios from "axios";

const api = axios.create({
  baseURL: `${import.meta.env.VITE_API_URL}/api`,
});

//에러 처리
export function getErrorMessage(err: unknown): string{
  if(axios.isAxiosError(err)){
    return err.response?.data?.message ?? err.message;
  }
  return "알 수 없는 오류가 발생했습니다."
}

export default api;