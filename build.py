#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
拾光影院 精选聚合配置生成器
- 从 qist 主仓拉取配置，按分类白名单挑选站点，最多 60 个
- 自动排除：配置中心 / 本地 / 预告 / 推送 / 听书 / 音乐 / 教育 / 广告类
- 剔除带守卫(guard)的 jar，避免启动卡 10 秒
- 生成 tvbox.json，供 TVBox / 影视仓 类壳子直接使用
"""
import json
import re
import ssl
import sys
import urllib.request

# ---------------- 配置 ----------------
SOURCES = [
    "https://raw.githubusercontent.com/qist/tvbox/master/jsm.json",
]
MAX_SITES = 60
OUT = "tvbox.json"

# 命中即排除（黑名单，优先级最高）
BLOCK = ["配置", "中心", "本地", "预告", "推送", "免费", "广告", "接口",
         "听书", "音乐", "FM", "广播", "DJ", "戏曲", "相声", "小品",
         "教育", "课堂", "教学", "知识", "养生", "儿童", "少儿", "播客",
         "搜索", "盘搜", "觅盘", "合集", "APP", "磁力"]

# 强制收录（不受 BLOCK 影响，固定排在站点列表最前面）
# 配置中心 = 网盘扫码登录入口(csp_Config)，没有它夸克/UC/百度等网盘源无法播放
FORCE_KEYS = ["配置中心"]

SPIDER_MIRROR = "https://cdn.jsdelivr.net/gh/qist/tvbox@master/jar/spider.jar"

# 我们自己的首页站点（drpy 脚本），固定放第一位 —— 首页 Tab 由它的分类决定
OUR_SITE = {
    "key": "shiguang",
    "name": "拾光影院",
    "type": 3,
    "api": "csp_Douban",
    "searchable": 0,
    "changeable": 1,
    "ext": "https://ghfast.top/https://raw.githubusercontent.com/gaotianliuyun/gao/master/json/douban.json",
}

# 分类配额（合计 = MAX_SITES）。顺序即挑选优先级
QUOTA = [
    ("4K",    ["4K"]),
    ("云盘",  ["云盘", "网盘"]),
    ("短剧",  ["短剧"]),
    ("动漫",  ["动漫", "動畫"]),
    ("体育",  ["体育", "看球"]),
    ("影视",  ["影视", "影院", "云播", "官源", "电影", "剧集", "追剧", "美剧"]),
]
QUOTA_N = {"4K": 11, "云盘": 8, "短剧": 7, "动漫": 11, "体育": 5, "影视": 18}

UA = {"User-Agent": "okhttp/3.12"}


def fetch(url: str) -> bytes:
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE
    req = urllib.request.Request(url, headers=UA)
    return urllib.request.urlopen(req, context=ctx, timeout=45).read()


def absolutize(base: str, ref: str) -> str:
    """把 ./xxx、xxx 之类的相对地址补成绝对地址（保留 ;md5; 后缀）"""
    if not ref:
        return ref
    part, *rest = ref.split(";", 1)
    suffix = ";" + rest[0] if rest else ""
    if part.startswith("http://") or part.startswith("https://"):
        return ref
    if part.startswith("./"):
        part = part[2:]
    root = base.rsplit("/", 1)[0]
    return f"{root}/{part}{suffix}"


def looks_guarded(spider_url: str) -> bool:
    """已知的守卫 jar 特征"""
    if not spider_url:
        return False
    low = spider_url.lower()
    markers = ["moji.com", "wexguard", "/wex", "kstore"]
    return any(m in low for m in markers)


def category_of(name: str):
    for cat, words in QUOTA:
        for w in words:
            if w in name:
                # 4K 优先：名字里同时有 影视/动漫 时按 4K 归类
                if w == "4K":
                    return "4K"
                if any(b in name for b in BLOCK):
                    return None
                return cat
    return None


def pick_sites(sites, limit):
    """按分类配额挑选，保持上游顺序；只按 key 去重（很多站共用同一个引擎 api，靠 ext 区分）"""
    buckets = {cat: [] for cat, _ in QUOTA}
    seen_key = set()
    for s in sites:
        name = str(s.get("name", ""))
        key = str(s.get("key", ""))
        api = str(s.get("api", ""))
        if not key or not api or any(b in name for b in BLOCK):
            continue
        cat = category_of(name)
        if not cat:
            continue
        if key in seen_key:
            continue
        seen_key.add(key)
        buckets[cat].append(s)

    out = []
    for cat, _ in QUOTA:
        out.extend(buckets[cat][:QUOTA_N[cat]])
    out = out[:limit]

    # 强制站点插到最前面（配置中心 = 网盘登录入口），并从后面挤掉等量站点
    forced, forced_keys = [], set()
    by_key = {str(s.get("key", "")): s for s in sites}
    for k in FORCE_KEYS:
        s = by_key.get(k)
        if s:
            s = dict(s)
            # 站点选择菜单只列 searchable=1 的站点，强制打开才能被选到
            s["searchable"] = 1
            s.pop("indexs", None)
            forced.append(s)
            forced_keys.add(k)
    out = [s for s in out if str(s.get("key", "")) not in forced_keys]
    # 强制站点放到列表末尾：菜单里仍能找到，但不占用首页第一个站点（首页 Tab 由第一个站点的分类决定）
    keep = max(0, limit - len(forced))
    # 强制站点紧跟首页，便于快速进入（配置中心 = 网盘登录入口）
    return forced + out[:keep]


def main():
    cfg = None
    src_url = None
    for url in SOURCES:
        try:
            cfg = json.loads(fetch(url).decode("utf-8-sig", "ignore"))
            src_url = url
            print(f"[OK] 拉取成功: {url}  站点 {len(cfg.get('sites', []))}")
            break
        except Exception as e:
            print(f"[!!] 拉取失败 {url}: {e}", file=sys.stderr)

    if not cfg:
        print("没有可用源，退出", file=sys.stderr)
        sys.exit(1)

    spider = absolutize(src_url, str(cfg.get("spider", "")))
    if looks_guarded(spider):
        print(f"[!!] 主 spider 疑似带守卫，已拒绝: {spider}", file=sys.stderr)
        sys.exit(2)

    sites = cfg.get("sites", [])
    chosen = pick_sites(sites, MAX_SITES - 1)
    chosen = [OUR_SITE] + chosen

    # 统计
    stat = {}
    for s in chosen:
        c = category_of(str(s.get("name", ""))) or "其他"
        stat[c] = stat.get(c, 0) + 1

    out = {
        "spider": "https://ghfast.top/" + spider,
        "wallpaper": cfg.get("wallpaper", ""),
        "logo": cfg.get("logo", ""),
        "sites": chosen,
        "parses": cfg.get("parses", []),
        "flags": cfg.get("flags", []),
        "rules": cfg.get("rules", []),
        "ads": cfg.get("ads", []),
    }
    # 直播地址（如果有）
    if cfg.get("lives"):
        out["lives"] = cfg["lives"]

    text = json.dumps(out, ensure_ascii=False, separators=(",", ":"))
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)

    print(f"[完成] 站点 {len(chosen)}/{MAX_SITES}  输出 {len(text)/1024:.1f}KB")
    print(f"       分类分布: {stat}")
    print(f"       spider: {spider[:90]}")
    print(f"       解析数: {len(out['parses'])}  规则数: {len(out['rules'])}")


if __name__ == "__main__":
    main()