<template>
  <view class="container">
    <button class="btn" @click="load">刷新</button>
    <view v-for="item in list" :key="item.id" class="card">
      <view class="title">{{ item.title }}</view>
      <view class="summary">{{ item.summary }}</view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { request } from "../../utils/request";

const list = ref([]);

const load = async () => {
  const res = await request("/content/feed?page=1&size=20");
  list.value = res?.data?.list || [];
};

onMounted(load);
</script>

<style scoped>
.container {
  padding: 24rpx;
}
.btn {
  margin-bottom: 20rpx;
  background: #1f6fff;
  color: #fff;
}
.card {
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}
.title {
  font-size: 34rpx;
  font-weight: 600;
}
.summary {
  font-size: 26rpx;
  color: #64748b;
  margin-top: 8rpx;
}
</style>
