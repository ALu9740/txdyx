<script>
export default {
  onLaunch() {},
  onShow() {},
  onHide() {}
}
</script>

<style>
/* pastel-consumer（seed 1246144637）：大圆角平卡 + 浅色瓷砖 + 安静金钱极性 */
page {
  background-color: #f5f6fa;
  font-size: 28rpx;
  color: #1f2937;
  /* 系统字体栈：不声明未加载的网络字体 */
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
}

/* 输入框文字与占位符不低于 28rpx，避免低于 13px */
.uni-easyinput__content-input {
  font-size: 28rpx;
}

/* uni-h5 的占位符是独立 div（.uni-input-placeholder），覆盖组件库 12px 默认 */
.uni-input-placeholder,
.uni-easyinput__placeholder-class {
  font-size: 28rpx !important;
  font-family: inherit !important;
  color: #6b7280 !important;
}

/* 原生控件继承页面字体栈，不走 UA 默认 */
input,
button,
textarea,
picker {
  font-family: inherit;
}

.page {
  padding: 32rpx;
  box-sizing: border-box;
}

/* 卡片：白底 1px 边的平面卡，无阴影（20px 圆角，内部元素递减为 10/8/5px） */
.card {
  background-color: #ffffff;
  border-radius: 40rpx;
  padding: 36rpx 32rpx;
  border: 1px solid #ececf0;
  margin-bottom: 24rpx;
}

.form-item {
  margin-bottom: 32rpx;
}

.form-item:last-of-type {
  margin-bottom: 36rpx;
}

.form-label {
  font-size: 26rpx;
  color: #4b5563;
  margin-bottom: 12rpx;
}

/* 每屏一个主按钮：品牌蓝药丸 */
.btn-primary {
  background-color: #2563eb;
  color: #ffffff;
  border-radius: 999rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 30rpx;
  font-weight: 500;
}

.btn-primary:active {
  background-color: #1d4ed8;
}

.btn-primary.disabled {
  opacity: 0.55;
}

.btn-plain {
  border: 2rpx solid #2563eb;
  color: #2563eb;
  border-radius: 999rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 30rpx;
  background-color: #ffffff;
}

.link {
  color: #2563eb;
  font-size: 26rpx;
}
</style>
