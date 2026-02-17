<template>
  <main class="detail" v-if="item">
    <h1>{{ item.title }}</h1>
    <p class="meta">Score: {{ item.reviewScore }} | Non-code chars: {{ item.wordCountExcludingCode }}</p>
    <article class="markdown" v-html="renderedBody"></article>
  </main>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { marked } from "marked";
import DOMPurify from "dompurify";
import api from "../api";

const route = useRoute();
const item = ref(null);

const renderedBody = computed(() => {
  const body = item.value?.body || "";
  if (!body) {
    return "";
  }
  const html = marked.parse(body, {
    gfm: true,
    breaks: true
  });
  return DOMPurify.sanitize(html);
});

onMounted(async () => {
  const { data } = await api.get(`/content/${route.params.id}`);
  item.value = data.data;
});
</script>

<style scoped>
.detail {
  max-width: 900px;
  margin: 24px auto;
  padding: 0 12px 40px;
}
.meta {
  color: #64748b;
}
.markdown {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  line-height: 1.7;
  color: #1f2937;
}
.markdown :deep(h1),
.markdown :deep(h2),
.markdown :deep(h3) {
  margin: 1.2em 0 0.6em;
  line-height: 1.3;
}
.markdown :deep(p) {
  margin: 0.8em 0;
}
.markdown :deep(ul),
.markdown :deep(ol) {
  padding-left: 1.3em;
}
.markdown :deep(code) {
  background: #f3f4f6;
  padding: 2px 6px;
  border-radius: 6px;
}
.markdown :deep(pre) {
  background: #0f172a;
  color: #e2e8f0;
  padding: 14px;
  border-radius: 10px;
  overflow-x: auto;
}
.markdown :deep(pre code) {
  background: transparent;
  padding: 0;
}
</style>
