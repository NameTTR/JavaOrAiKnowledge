<template>
  <view class="container">
    <view class="title">JavaOrAI 登录</view>
    <input class="input" v-model="username" placeholder="用户名" />
    <input class="input" password v-model="password" placeholder="密码" />
    <button class="btn" @click="login">登录</button>
  </view>
</template>

<script setup>
import { ref } from "vue";
import { request } from "../../utils/request";

const username = ref("mobile");
const password = ref("mobile123456");

const login = async () => {
  const res = await request("/auth/login", "POST", {
    username: username.value,
    password: password.value
  });
  if (res?.data?.accessToken) {
    uni.setStorageSync("accessToken", res.data.accessToken);
    uni.navigateTo({ url: "/pages/feed/feed" });
  }
};
</script>

<style scoped>
.container {
  margin: 120rpx 40rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.title {
  font-size: 40rpx;
  font-weight: 700;
}
.input {
  height: 84rpx;
  border: 1px solid #cdd9f2;
  border-radius: 12rpx;
  padding: 0 20rpx;
  background: #fff;
}
.btn {
  background: #1f6fff;
  color: #fff;
}
</style>
