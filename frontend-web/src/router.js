import { createRouter, createWebHistory } from "vue-router";
import LoginView from "./views/LoginView.vue";
import FeedView from "./views/FeedView.vue";
import DetailView from "./views/DetailView.vue";

const routes = [
  {
    path: "/",
    redirect: () => (localStorage.getItem("accessToken") ? "/feed" : "/login")
  },
  { path: "/login", component: LoginView },
  { path: "/feed", component: FeedView, meta: { requiresAuth: true } },
  { path: "/content/:id", component: DetailView, meta: { requiresAuth: true } }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to) => {
  const token = localStorage.getItem("accessToken");
  if (to.meta.requiresAuth && !token) {
    return { path: "/login", query: { redirect: to.fullPath } };
  }
  if (to.path === "/login" && token) {
    return { path: "/feed" };
  }
  return true;
});

export default router;
