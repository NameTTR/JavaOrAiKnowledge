const BASE_URL = "http://localhost/api";

export const request = (url, method = "GET", data = null) => {
  const token = uni.getStorageSync("accessToken");
  return new Promise((resolve, reject) => {
    uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: token ? { Authorization: `Bearer ${token}` } : {},
      success: (res) => resolve(res.data),
      fail: (err) => reject(err)
    });
  });
};
