# 拾光影院 · 自有源

## 配置地址（盒子必须走镜像）

```
https://ghfast.top/https://raw.githubusercontent.com/qformat/shiguang/main/tvbox.json
```

> 盒子上 `raw.githubusercontent.com` 会 SSL 握手失败（实测），必须加 `ghfast.top` 前缀。
> 备选镜像：`https://cdn.jsdelivr.net/gh/qformat/shiguang@main/tvbox.json`（缓存 12h）。

## 首页：自有 spider（class = csp_SGHome）

spider 类 `com.github.catvod.spider.SGHome` 已编进 APK（classes3.dex），不依赖任何外部服务。

- 分类：电影 / 连续剧 / 动漫 / 综艺 / 纪录片 / 短剧 / 体育
- 筛选：年份（2026~2019）、地区（大陆/香港/台湾/美国/韩国/日本/英国）、排序
- 数据：spider 直连上游并做子分类合并 + 本地年份/地区过滤

源码见 `helper/SGHome.java`，编译产物为 APK 内的 `classes3.dex`。

## 站点列表

1. 拾光影院（自有）
2. 配置 • 中心（网盘扫码登录入口）
3. …其余 58 个站点

## 每日自动更新

`.github/workflows/update.yml` 每天 04:00 跑 `build.py`，重新挑选站点并提交 `tvbox.json`。