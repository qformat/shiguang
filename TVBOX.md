# 拾光影院 · TVBox 精选聚合配置

自动从上游拉取、按分类挑选、生成精简配置。**每天北京时间 04:00 自动更新**。

## 用法

在「拾光影院 / TVBox」里，设置 → 配置地址，填：

```
https://raw.githubusercontent.com/qformat/shiguang/main/tvbox.json
```

> 如果盒子访问 raw 很慢，可换成 gh-proxy 中转：
> `https://gh-proxy.com/https://raw.githubusercontent.com/qformat/shiguang/main/tvbox.json`

## 这份配置有什么

- **60 个站点**，单 jar（无守卫），启动不再卡 10 秒
- 分类配额：4K ×11 · 网盘 ×8 · 短剧 ×7 · 动漫 ×11 · 体育 ×5 · 影视 ×18
- 自动剔除：配置中心 / 本地播放 / 预告 / 推送 / 听书 / 音乐 / 教育 / 广告类站点
- 带守卫（guard）的 jar 会被拒绝，避免 Go 代理拖慢启动

## 怎么自动更新的

`build.py` 每天由 GitHub Actions 跑一次：

1. 拉取上游 `qist/tvbox` 的 `jsm.json`（161 站）
2. 按 `BLOCK` 黑名单剔除无效站点
3. 按 `QUOTA` 分类配额挑选，最多 60 个
4. 把 `./jar/spider.jar` 这类相对地址补成绝对地址
5. 输出 `tvbox.json`，由 workflow 提交回仓库

## 想调整选站规则

改 `build.py` 顶部三个常量即可：

| 常量 | 作用 |
|---|---|
| `SOURCES` | 上游配置地址列表，可以加更多仓（注意：每多一个仓就多一个 jar，内存会涨） |
| `BLOCK` | 站点名包含这些词就不收录 |
| `QUOTA` / `QUOTA_N` | 分类关键词 和 每类收录数量 |

改完提交，手动点一次 Actions 的 `Run workflow` 就会生效。

## 已知限制

- 上游站点会失效，`build.py` 目前**不做可用性探测**（探测 161 个站太慢）。如果发现某些站打不开，把它加进 `BLOCK` 即可。
- 网盘类站点（阿里/夸克/UC/百度…）需要登录对应账号才能播，这是站点本身的限制。