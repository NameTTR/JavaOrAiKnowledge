<template>
  <main class="feed">
    <header>
      <h1>AI Daily Content</h1>
      <div class="actions">
        <button @click="reload" :disabled="loading">{{ loading ? "Loading..." : "Refresh" }}</button>
        <button class="secondary" @click="logout">Logout</button>
      </div>
    </header>

    <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
    <p v-else-if="!loading && list.length === 0" class="empty">No content yet. Please refresh later.</p>

    <article v-for="item in list" :key="item.id" @click="go(item.id)">
      <h3>{{ item.title }}</h3>
      <p>{{ item.summary }}</p>
      <small>{{ item.tags }}</small>
    </article>
  </main>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import api from "../api";
import { useAuthStore } from "../stores/auth";

const list = ref([]);
const loading = ref(false);
const errorMsg = ref("");
const router = useRouter();
const store = useAuthStore();

const reload = async () => {
  try {
    loading.value = true;
    errorMsg.value = "";
    const { data } = await api.get("/content/feed?page=1&size=20");
    list.value = Array.isArray(data?.data?.list) ? data.data.list : [];
  } catch (error) {
    errorMsg.value = "Failed to load content. Please login again or refresh.";
  } finally {
    loading.value = false;
  }
};

const go = (id) => {
  router.push(`/content/${id}`);
};

const logout = async () => {
  store.logout();
  await router.push("/login");
};

onMounted(reload);
</script>

<style scoped>
.feed {
  max-width: 900px;
  margin: 24px auto;
  padding: 0 12px;
}
article {
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
}
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.actions {
  display: flex;
  gap: 8px;
}
button {
  border: none;
  border-radius: 8px;
  background: #1f6fff;
  color: #fff;
  padding: 8px 14px;
}
button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
.secondary {
  background: #475569;
}
.error {
  color: #c1121f;
}
.empty {
  color: #64748b;
}
</style>
