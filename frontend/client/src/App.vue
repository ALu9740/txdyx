<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { initTheme } from './utils/theme'

onLaunch(() => {
  // 主题初始化：读取持久化偏好（auto 按时间：18:00–6:00 深色），安置 html.dark
  initTheme()
})
</script>

<style>
/* ===== 同学带一下 · C端设计令牌（pastel-consumer 方向）=====
 * 主题：light / dark 双套令牌，html 根挂 .dark 类切换（H5）。
 * 暗色为纯黑 OLED（iOS 观感）：页面背景 #000，卡片 #1c1c1e 系，
 * 品牌蓝提亮一档保对比度，分隔线走 iOS 暗色 hairline 色。
 * 色彩预算：品牌蓝只出现在每屏唯一主动作与关键信息上。
 * 动效：全局统一 quintic 减速曲线（苹果系手感），按压 0.97 缩放快回弹。
 */

:root {
  color-scheme: light;
  --bg: #f5f6fa;
  --card: #ffffff;
  --card-edge: #ececf0;
  --divider: #f0f1f5;
  --text-1: #1f2937;
  --text-2: #4b5563;
  --text-3: #909399;
  --text-4: #c0c4cc;
  --brand: #2563eb;
  --brand-strong: #1d4ed8;
  --brand-weak: #e8f0fe;
  --brand-weak-ink: #1d4ed8;
  --ok: #67c23a;
  --ok-weak: #f0f9eb;
  --bad: #f56c6c;
  --bad-weak: #fef0f0;
  --warn: #e6a23c;
  --warn-weak: #fdf6ec;
  --mask: rgba(0, 0, 0, 0.5);
  --skeleton-sheen: rgba(255, 255, 255, 0.55);

  /* —— 动效令牌 —— */
  --ease-out-quint: cubic-bezier(0.22, 1, 0.36, 1);
  --ease-spring: cubic-bezier(0.34, 1.3, 0.64, 1);
  --dur-fast: 150ms;
  --dur-base: 250ms;
  --dur-slow: 400ms;
}

/* 暗色：纯黑 OLED（iOS 暗色观感） */
html.dark {
  color-scheme: dark;
  --bg: #000000;
  --card: #1c1c1e;
  --card-edge: #2c2c2e;
  --divider: #38383a;
  --text-1: #f5f5f7;
  --text-2: #aeaeb2;
  --text-3: #8e8e93;
  --text-4: #636366;
  --brand: #5b8def;
  --brand-strong: #7ba3f3;
  --brand-weak: #1e2c47;
  --brand-weak-ink: #8db4f8;
  --ok: #34c759;
  --ok-weak: #12261a;
  --bad: #ff453a;
  --bad-weak: #2a1512;
  --warn: #ff9f0a;
  --warn-weak: #2a1f12;
  --mask: rgba(0, 0, 0, 0.7);
  --skeleton-sheen: rgba(255, 255, 255, 0.08);
}

page {
  background-color: var(--bg);
  font-size: 28rpx;
  color: var(--text-1);
  /* 系统字体栈：不声明未加载的网络字体 */
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
  transition: background-color var(--dur-base) var(--ease-out-quint);
}

/* H5 overscroll 区域同色，避免暗色下露白 */
body,
uni-app,
uni-page,
uni-page-wrapper {
  background: var(--bg);
}

/* 输入框文字与占位符不低于 28rpx，避免低于 13px */
.uni-easyinput__content-input {
  font-size: 28rpx;
  color: var(--text-1);
}

/* uni-h5 的占位符是独立 div（.uni-input-placeholder），覆盖组件库 12px 默认 */
.uni-input-placeholder,
.uni-easyinput__placeholder-class {
  font-size: 28rpx !important;
  font-family: inherit !important;
  color: var(--text-3) !important;
}

/* uni-easyinput 深色修复：组件用行内 style 写死白底/浅边，必须 !important 压行内 */
html.dark .uni-easyinput__content,
html.dark .uni-easyinput__content.is-input-border,
html.dark .uni-easyinput__content.is-input-focus-border {
  background-color: var(--card) !important;
  border-color: var(--card-edge) !important;
}

html.dark .uni-easyinput__content .uni-easyinput__content-input,
html.dark .uni-easyinput__content .uni-easyinput__content-textarea {
  color: var(--text-1) !important;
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

/* 卡片：平面卡 1px 边（20px 圆角，内部元素递减为 10/8/5px） */
.card {
  background-color: var(--card);
  border-radius: 40rpx;
  padding: 36rpx 32rpx;
  border: 1px solid var(--card-edge);
  margin-bottom: 24rpx;
  transition: background-color var(--dur-base) var(--ease-out-quint),
    border-color var(--dur-base) var(--ease-out-quint);
}

.form-item {
  margin-bottom: 32rpx;
}

.form-item:last-of-type {
  margin-bottom: 36rpx;
}

.form-label {
  font-size: 26rpx;
  color: var(--text-2);
  margin-bottom: 12rpx;
}

/* 每屏一个主按钮：品牌蓝药丸（按压 0.97 缩放快回弹，苹果手感） */
.btn-primary {
  background-color: var(--brand);
  color: #ffffff;
  border-radius: 999rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 30rpx;
  font-weight: 500;
  transition: background-color var(--dur-fast) var(--ease-out-quint),
    transform var(--dur-fast) var(--ease-spring), opacity var(--dur-fast) linear;
}

.btn-primary:active {
  background-color: var(--brand-strong);
  transform: scale(0.97);
}

.btn-primary.disabled {
  opacity: 0.55;
  transform: none;
}

.btn-plain {
  border: 2rpx solid var(--brand);
  color: var(--brand);
  border-radius: 999rpx;
  height: 88rpx;
  line-height: 84rpx;
  text-align: center;
  font-size: 30rpx;
  background-color: var(--card);
  transition: background-color var(--dur-fast) var(--ease-out-quint),
    color var(--dur-fast) var(--ease-out-quint), transform var(--dur-fast) var(--ease-spring);
}

.btn-plain:active {
  transform: scale(0.97);
}

.link {
  color: var(--brand);
  font-size: 26rpx;
}

/* ================= H5 原生壳暗色适配（!important 压制行内样式） ================= */

/* 导航栏：暗色下深灰卡纸底 + 浅色标题 */
html.dark .uni-page-head,
html.dark .uni-page-head-hd {
  background-color: var(--card) !important;
}

html.dark .uni-page-head .uni-page-head__title {
  color: var(--text-1) !important;
}

html.dark .uni-page-head .uni-btn-icon,
html.dark .uni-page-head .uni-page-head-btn {
  color: var(--brand) !important;
}

html.dark .uni-page-head-btn {
  background-color: transparent !important;
}

/* 返回箭头是行内 SVG（fill 硬编码 pages.json 的 titleColor 黑色），
 * 只能用 CSS fill 覆盖 presentation attribute */
html.dark .uni-page-head-btn svg path {
  fill: var(--text-1) !important;
}

/* tabbar：底色与过滤后图标底一致（#0d0c0a），顶边 hairline；图标 invert+hue-rotate 统一反相 */
html.dark .uni-tabbar,
html.dark .uni-tabbar .uni-tabbar__bd,
html.dark .uni-tabbar .uni-tabbar__item {
  background-color: #0d0c0a !important;
  border-top-color: var(--card-edge) !important;
}

html.dark .uni-tabbar .uni-tabbar__label,
html.dark .uni-tabbar .uni-tabbar__bd {
  color: var(--text-3) !important;
}

html.dark .uni-tabbar .uni-tabbar__item--active .uni-tabbar__label,
html.dark .uni-tabbar .uni-tabbar__item--active {
  color: var(--brand) !important;
}

html.dark .uni-tabbar img {
  filter: invert(1) hue-rotate(180deg);
}

/* picker 弹层（宿舍级联/性别/驿站等 selector 滚轮）：runtime CSS 写死白底黑字，深色全套覆盖 */
html.dark .uni-picker-container .uni-picker-custom,
html.dark .uni-picker-container .uni-picker-content,
html.dark .uni-picker-container .uni-picker-select {
  background-color: var(--card) !important;
}

html.dark .uni-picker-container .uni-picker-item {
  color: var(--text-1) !important;
}

html.dark .uni-picker-container .uni-picker-header:after {
  border-bottom-color: var(--card-edge) !important;
  color: var(--card-edge) !important;
}

html.dark .uni-picker-container .uni-picker-action-cancel {
  color: var(--text-3) !important;
}

html.dark .uni-picker-container .uni-picker-action-confirm {
  color: var(--brand) !important;
}

/* 滚轮上下渐隐遮罩：白色渐变改暗卡渐变 */
html.dark .uni-picker-view-mask {
  background-image: linear-gradient(180deg, rgba(28, 28, 30, 0.95), rgba(28, 28, 30, 0.6)),
    linear-gradient(0deg, rgba(28, 28, 30, 0.95), rgba(28, 28, 30, 0.6)) !important;
}

/* 滚轮选中指示线 */
html.dark .uni-picker-view-indicator:before,
html.dark .uni-picker-view-indicator:after {
  border-top-color: var(--divider) !important;
  border-bottom-color: var(--divider) !important;
  color: var(--divider) !important;
}

/* uni.showModal 弹框（退出登录等）：runtime CSS 写死白底/灰字/系统绿按钮，深色全套覆盖 */
html.dark .uni-modal {
  background-color: var(--card) !important;
}

html.dark .uni-modal .uni-modal__bd {
  color: var(--text-2) !important;
}

html.dark .uni-modal .uni-modal__title {
  color: var(--text-1) !important;
}

html.dark .uni-modal .uni-modal__btn {
  color: var(--brand) !important;
}

html.dark .uni-modal .uni-modal__btn_default {
  color: var(--text-2) !important;
}

html.dark .uni-modal .uni-modal__btn:active {
  background-color: var(--divider) !important;
}

html.dark .uni-modal .uni-modal__ft:after,
html.dark .uni-modal .uni-modal__btn:after {
  border-top-color: var(--card-edge) !important;
  border-left-color: var(--card-edge) !important;
  color: var(--card-edge) !important;
}

html.dark .uni-modal .uni-modal__textarea {
  background-color: var(--divider) !important;
  color: var(--text-1) !important;
}

/* ================= 动效包 ================= */

/* 骨架屏：按真实内容的样子摆 .sk 灰色占位块，容器 .skeleton 上盖一层半透明光，
 * 从左往右匀速平移扫过、一直重复；只动位移（transform，走 GPU 合成层）。
 * 扫一次 1500ms。 */
.sk {
  background: var(--divider);
  border-radius: 10rpx;
}

.skeleton {
  position: relative;
  overflow: hidden;
}

.skeleton::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, var(--skeleton-sheen), transparent);
  transform: translateX(-100%);
  animation: sweep 1500ms linear infinite;
  pointer-events: none;
}

@keyframes sweep {
  to {
    transform: translateX(100%);
  }
}

/* 图片模糊渐显：从模糊加透明开始，模糊程度和透明度一起回到正常，700ms */
.img-in {
  opacity: 0.6;
  filter: blur(12rpx);
  transition: opacity 700ms var(--ease-out-quint), filter 700ms var(--ease-out-quint);
}

.img-in.img-loaded {
  opacity: 1;
  filter: none;
}

/* 列表进场：上浮淡入（容器加 .rise-list，子项自动交错） */
@keyframes rise-in {
  from {
    opacity: 0;
    transform: translateY(16rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.rise-list > * {
  animation: rise-in var(--dur-slow) var(--ease-out-quint) backwards;
}

.rise-list > *:nth-child(2) { animation-delay: 40ms; }
.rise-list > *:nth-child(3) { animation-delay: 80ms; }
.rise-list > *:nth-child(4) { animation-delay: 120ms; }
.rise-list > *:nth-child(5) { animation-delay: 160ms; }
.rise-list > *:nth-child(n+6) { animation-delay: 200ms; }

/* 尊重系统减弱动态偏好 */
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
