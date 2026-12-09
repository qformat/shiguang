package com.github.catvod.spider;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import com.github.catvod.crawler.Spider;

/**
 * 拾光影院自有源
 * 分类 + 筛选（类型/年份/地区/排序）全部自定义
 * 数据源支持服务器端筛选：一次请求直接拿到「某类型 + 某年 + 某地区」的结果
 */
public class SGHome extends Spider {

    private static final String HOST = "https://caiji.moduapi.cc";
    private static final String API = HOST + "/api.php/provide/vod";

    /** 分类：id, 名称, 类型项（名称$分类id）, "全部"对应的分类id（多选用逗号） */
    private static final String[][] CLASSES = {
        {"1", "电影",   "动作$10,喜剧$11,爱情$12,科幻$13,恐怖$14,剧情$15,战争$16,惊悚$17,悬疑$21,犯罪$22", "10,11,12,13,14,15,16,17,21,22"},
        {"2", "连续剧", "国产$26,香港$27,韩国$28,欧美$29,台湾$30,日本$31,海外$32,泰国$33", "26,27,28,29,30,31,32,33"},
        {"3", "动漫",   "国产$1,日韩$2,欧美$3,港台$4,动漫电影$5", "1,2,3,4,5"},
        {"4", "综艺",   "大陆$34,港台$35,日韩$36,欧美$37", "34,35,36,37"},
        {"5", "纪录片", "全部$24", "24"},
        {"6", "短剧",   "全部$38", "38"},
        {"7", "体育",   "足球$41", "41"}
    };

    private static final String[] YEARS = {"", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019"};
    private static final String[] AREAS = {"", "大陆", "香港", "台湾", "美国", "韩国", "日本", "英国", "法国", "泰国"};

    @Override
    public void init(Context context) {
    }

    @Override
    public void init(Context context, String ext) {
    }

    @Override
    public String homeContent(boolean filter) {
        StringBuilder sb = new StringBuilder("{\"class\":[");
        for (int i = 0; i < CLASSES.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"type_id\":\"").append(CLASSES[i][0])
              .append("\",\"type_name\":\"").append(CLASSES[i][1]).append("\"}");
        }
        sb.append("],\"filters\":{");
        for (int i = 0; i < CLASSES.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(CLASSES[i][0]).append("\":[");
            sb.append("{\"key\":\"cid\",\"name\":\"类型\",\"value\":[{\"n\":\"全部\",\"v\":\"\"}");
            for (String t : CLASSES[i][2].split(",")) {
                int d = t.indexOf('$');
                if (d < 0) continue;
                sb.append(",{\"n\":\"").append(t, 0, d).append("\",\"v\":\"").append(t.substring(d + 1)).append("\"}");
            }
            sb.append("]},");
            sb.append("{\"key\":\"year\",\"name\":\"年份\",\"value\":[");
            for (int y = 0; y < YEARS.length; y++) {
                if (y > 0) sb.append(",");
                String v = YEARS[y];
                sb.append("{\"n\":\"").append(v.length() == 0 ? "全部" : v).append("\",\"v\":\"").append(v).append("\"}");
            }
            sb.append("]},");
            sb.append("{\"key\":\"area\",\"name\":\"地区\",\"value\":[");
            for (int a = 0; a < AREAS.length; a++) {
                if (a > 0) sb.append(",");
                String v = AREAS[a];
                sb.append("{\"n\":\"").append(v.length() == 0 ? "全部" : v).append("\",\"v\":\"").append(v).append("\"}");
            }
            sb.append("]},");
            sb.append("{\"key\":\"by\",\"name\":\"排序\",\"value\":[{\"n\":\"时间\",\"v\":\"\"},{\"n\":\"人气\",\"v\":\"hits\"}]}");
            sb.append("]");
        }
        sb.append("},\"list\":[]}");
        return sb.toString();
    }

    @Override
    public String homeVideoContent() {
        return "{\"list\":[]}";
    }

    /**
     * 分类页：所有条件（类型/年份/地区）都发给服务器，一次到位
     */
    @Override
    public String categoryContent(String tid, String pg, boolean filter, HashMap<String, String> extend) {
        int idx = indexOf(tid);
        String cid = extend == null ? "" : nz(extend.get("cid"));
        String year = extend == null ? "" : nz(extend.get("year"));
        String area = extend == null ? "" : nz(extend.get("area"));
        String by = extend == null ? "" : nz(extend.get("by"));

        String ids = cid.length() > 0 ? cid : CLASSES[idx][3];
        String[] parts = ids.split(",");

        final List<String> all = Collections.synchronizedList(new ArrayList<String>());
        final int[] pagecount = {1};
        final int[] total = {0};

        List<Thread> ts = new ArrayList<Thread>();
        for (int i = 0; i < parts.length; i++) {
            final String t = parts[i].trim();
            if (t.length() == 0) continue;
            Thread th = new Thread(new Runnable() {
                public void run() {
                    StringBuilder u = new StringBuilder(API);
                    u.append("?ac=detail&t=").append(t).append("&pg=").append(pg);
                    if (year.length() > 0) u.append("&year=").append(enc(year));
                    if (area.length() > 0) u.append("&area=").append(enc(area));
                    if (by.length() > 0) u.append("&by=").append(enc(by));
                    String body = fetch(u.toString());
                    List<String> items = splitItems(listArray(body));
                    all.addAll(items);
                    int pc = intField(body, "pagecount");
                    int tt = intField(body, "total");
                    if (pc > pagecount[0]) pagecount[0] = pc;
                    if (tt > total[0]) total[0] = tt;
                }
            });
            th.start();
            ts.add(th);
        }
        long deadline = System.currentTimeMillis() + 8000;
        for (Thread th : ts) {
            long left = deadline - System.currentTimeMillis();
            if (left <= 0) break;
            try { th.join(left); } catch (Throwable ignored) { }
        }

        // 去重
        HashSet<String> seen = new HashSet<String>();
        StringBuilder arr = new StringBuilder();
        for (String it : all) {
            String id = jsonNum(it, "vod_id");
            if (id.length() > 0 && !seen.add(id)) continue;
            if (arr.length() > 0) arr.append(",");
            arr.append(it);
        }

        return "{\"code\":1,\"msg\":\"ok\",\"page\":" + pg + ",\"pagecount\":" + pagecount[0]
                + ",\"limit\":\"20\",\"total\":" + total[0] + ",\"list\":[" + arr + "]}";
    }

    @Override
    public String detailContent(List<String> ids) {
        try {
            return "{\"list\":" + limit(listArray(fetch(API + "?ac=detail&ids=" + ids.get(0))), 1) + "}";
        } catch (Throwable e) {
            return "{\"list\":[]}";
        }
    }

    @Override
    public String searchContent(String key, boolean quick) {
        return "{\"list\":" + limit(listArray(fetch(API + "?ac=detail&wd=" + enc(key) + "&pg=1")), 40) + "}";
    }

    @Override
    public String searchContent(String key, boolean quick, String pg) {
        return "{\"list\":" + limit(listArray(fetch(API + "?ac=detail&wd=" + enc(key) + "&pg=" + pg)), 40) + "}";
    }

    // ---------------- 工具 ----------------

    private static String nz(String s) { return s == null ? "" : s; }

    private static int indexOf(String tid) {
        for (int i = 0; i < CLASSES.length; i++) {
            if (CLASSES[i][0].equals(tid)) return i;
        }
        return 0;
    }

    private static int intField(String json, String key) {
        String s = jsonNum(json, key);
        try { return Integer.parseInt(s); } catch (Throwable e) { return 1; }
    }

    private static String jsonNum(String json, String key) {
        int i = json.indexOf("\"" + key + "\"");
        if (i < 0) return "";
        int c = json.indexOf(':', i);
        if (c < 0) return "";
        int k = c + 1;
        while (k < json.length() && (json.charAt(k) == ' ' || json.charAt(k) == '"')) k++;
        int s = k;
        while (k < json.length() && Character.isDigit(json.charAt(k))) k++;
        return s < k ? json.substring(s, k) : "";
    }

    private static String listArray(String json) {
        int i = json.indexOf("\"list\"");
        if (i < 0) return "[]";
        int s = json.indexOf('[', i);
        if (s < 0) return "[]";
        int depth = 0;
        boolean inStr = false;
        for (int k = s; k < json.length(); k++) {
            char c = json.charAt(k);
            if (c == '"' && (k == 0 || json.charAt(k - 1) != '\\')) inStr = !inStr;
            if (inStr) continue;
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return json.substring(s, k + 1);
            }
        }
        return "[]";
    }

    private static List<String> splitItems(String arr) {
        List<String> out = new ArrayList<String>();
        int depth = 0, start = -1;
        boolean inStr = false;
        for (int i = 0; i < arr.length(); i++) {
            char c = arr.charAt(i);
            if (c == '"' && (i == 0 || arr.charAt(i - 1) != '\\')) inStr = !inStr;
            if (inStr) continue;
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    out.add(arr.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return out;
    }

    private static String limit(String arr, int n) {
        StringBuilder out = new StringBuilder("[");
        List<String> items = splitItems(arr);
        for (int i = 0; i < items.size() && i < n; i++) {
            if (i > 0) out.append(",");
            out.append(items.get(i));
        }
        return out.append("]").toString();
    }

    private static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Throwable e) { return s; }
    }

    private static String fetch(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(6000);
            c.setReadTimeout(9000);
            c.setRequestProperty("User-Agent", "okhttp/3.12");
            InputStream in = c.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            c.disconnect();
            return new String(bo.toByteArray(), "UTF-8");
        } catch (Throwable e) {
            return "{\"list\":[]}";
        }
    }
}