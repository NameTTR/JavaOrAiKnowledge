import { defineStore } from "pinia";
import api from "../api";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: localStorage.getItem("accessToken") || ""
  }),
  actions: {
    async login(username, password) {
      const { data } = await api.post("/auth/login", { username, password });
      this.token = data.data.accessToken;
      localStorage.setItem("accessToken", this.token);
    },
    logout() {
      this.token = "";
      localStorage.removeItem("accessToken");
    }
  }
});
