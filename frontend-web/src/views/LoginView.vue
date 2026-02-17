<template>
  <main class="login">
    <h1>JavaOrAI Login</h1>
    <input v-model.trim="username" placeholder="Username" />
    <input v-model.trim="password" type="password" placeholder="Password" />
    <button :disabled="loading" @click="doLogin">
      {{ loading ? "Logging in..." : "Login" }}
    </button>
    <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
    <p class="hint">Test account: mobile / mobile123456</p>
  </main>
</template>

<script setup>
import { ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";

const username = ref("mobile");
const password = ref("mobile123456");
const loading = ref(false);
const errorMsg = ref("");
const store = useAuthStore();
const router = useRouter();
const route = useRoute();

const doLogin = async () => {
  try {
    loading.value = true;
    errorMsg.value = "";
    await store.login(username.value, password.value);
    const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "/feed";
    await router.push(redirect);
  } catch (error) {
    errorMsg.value = "Login failed. Please check your username/password.";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login {
  max-width: 360px;
  margin: 120px auto;
  display: grid;
  gap: 12px;
  padding: 20px;
  background: #fff;
  border-radius: 16px;
}
input,
button {
  height: 40px;
  border-radius: 8px;
  border: 1px solid #ccd5ea;
  padding: 0 12px;
}
button {
  background: #1f6fff;
  color: #fff;
  border: none;
}
button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
.error {
  margin: 0;
  color: #c1121f;
  font-size: 14px;
}
.hint {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}
</style>
