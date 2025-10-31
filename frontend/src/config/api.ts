import axios from 'axios';

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE as string || 'http://localhost:8080/api/v1'
});


