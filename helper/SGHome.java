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
import java.util.List;

import com.github.catvod.crawler.Spider;

/**
 * 拾光影院自有源
 * 分类 / 筛选（类型·年份·地区·排序）全部自定义
 * 数据直连上游；按分类预拉一批缓存到内存，之后筛选为纯内存操作（快）
 */
public class SGHome extends Spider {

    private static final String UP = "https://api.wujinapi.me/api.php/provide/vod?ac=detail";

    /** 分类：id, 名称, 类型项（名称$子分类id，逗号分隔） */
    private static final String[][] CLASSES = {
        {"1", "电影",   "动作$6,喜剧$7,爱情$8,科幻$9,恐怖$10,剧情$11,战争$12,悬疑$32,犯罪$34,奇幻$35"},
        {"2", "连续剧", "国产$13,香港$14,台湾$15,美国$16,韩国$22,日本$23,海外$24,泰国$37"},
        {"3", "动漫",   "国产$29,日韩$30,欧美$31,港台$42,海外$43,动画$53"},
        {"4", "综艺",   "大陆$25,日韩$26,港台$27,欧美$28,演唱会$44"},
        {"5", "纪录片", "全部$21"},
        {"6", "短剧",   "全部$41,重生$54,穿越$55,爽剧$56,言情$57,悬疑$58,古装$59,擦边$62,漫剧$63"},
        {"7", "体育",   "综合$38,篮球$39,足球$45"}
    };

    /** 预拉缓存：key = 分类id，value = 已抓取的条目（JSON 对象文本） */
    private static final HashMap<String, List<String>> POOL = new HashMap<String, List<String>>();
    private static final Object LOCK = new Object();

    @Override
    public void init(Context context) {
    }

    @Override
    public void init(Context context, String ext) {
    }

    // ---------------- 首页 ----------------

    @Override
    public String homeContent(boolean filter) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"class\":[");
        for (int i = 0; i < CLASSES.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"type_id\":\"").append(CLASSES[i][0])
              .append("\",\"type_name\":\"").append(CLASSES[i][1]).append("\"}");
        }

        String years = "[{\"n\":\"全部\",\"v\":\"\"},{\"n\":\"2026\",\"v\":\"2026\"},{\"n\":\"2025\",\"v\":\"2025\"}," +
                "{\"n\":\"2024\",\"v\":\"2024\"},{\"n\":\"2023\",\"v\":\"2023\"},{\"n\":\"2022\",\"v\":\"2022\"}," +
                "{\"n\":\"2021\",\"v\":\"2021\"},{\"n\":\"2020\",\"v\":\"2020\"},{\"n\":\"2019\",\"v\":\"2019\"}]";
        String areas = "[{\"n\":\"全部\",\"v\":\"\"},{\"n\":\"大陆\",\"v\":\"大陆\"},{\"n\":\"香港\",\"v\":\"香港\"}," +
                "{\"n\":\"台湾\",\"v\":\"台湾\"},{\"n\":\"美国\",\"v\":\"美国\"},{\"n\":\"韩国\",\"v\":\"韩国\"}," +
                "{\"n\":\"日本\",\"v\":\"日本\"},{\"n\":\"英国\",\"v\":\"英国\"}]";
        String sorts = "[{\"n\":\"时间\",\"v\":\"\"},{\"n\":\"人气\",\"v\":\"hot\"}]";

        sb.append("],\"filters\":{");
        for (int i = 0; i < CLASSES.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(CLASSES[i][0]).append("\":[");
            // 类型
            sb.append("{\"key\":\"cid\",\"name\":\"类型\",\"value\":[{\"n\":\"全部\",\"v\":\"\"}");
            String[] types = CLASSES[i][2].split(",");
            for (String t : types) {
                int d = t.indexOf('$');
                if (d < 0) continue;
                sb.append(",{\"n\":\"").append(t, 0, d).append("\",\"v\":\"").append(t.substring(d + 1)).append("\"}");
            }
            sb.append("]},");
            sb.append("{\"key\":\"year\",\"name\":\"年份\",\"value\":").append(years).append("},");
            sb.append("{\"key\":\"area\",\"name\":\"地区\",\"value\":").append(areas).append("},");
            sb.append("{\"key\":\"by\",\"name\":\"排序\",\"value\":").append(sorts).append("}");
            sb.append("]");
        }
        sb.append("},\"list\":[]}");
        return sb.toString();
    }

    @Override
    public String homeVideoContent() {
        return "{\"list\":[]}";
    }

    // ---------------- 分类页 ----------------

    @Override
    public String categoryContent(String tid, String pg, boolean filter, HashMap<String, String> extend) {
        int idx = indexOf(tid);
        String cid = extend == null ? "" : nz(extend.get("cid"));
        String year = extend == null ? "" : nz(extend.get("year"));
        String area = extend == null ? "" : nz(extend.get("area"));

        // 只按类型筛：直连上游，每页合并两页（40 条），并透传真实总页数
        if (cid.length() > 0 && year.length() == 0 && area.length() == 0) {
            int p = safeInt(pg);
            String b1 = fetch(UP + "&t=" + cid + "&pg=" + (p * 2 - 1));
            String b2 = fetch(UP + "&t=" + cid + "&pg=" + (p * 2));
            java.util.List<String> items = new ArrayList<String>();
            items.addAll(splitItems(listArray(b1)));
            items.addAll(splitItems(listArray(b2)));
            int upPages = intField(b1, "pagecount");
            int upTotal = intField(b1, "total");
            int pagecount = Math.max(1, (upPages + 1) / 2);
            StringBuilder sb = new StringBuilder();
            for (String it : items) {
                if (sb.length() > 0) sb.append(",");
                sb.append(it);
            }
            return "{\"code\":1,\"msg\":\"ok\",\"page\":" + p + ",\"pagecount\":" + pagecount
                    + ",\"limit\":\"40\",\"total\":" + upTotal + ",\"list\":[" + sb + "]}";
        }

        List<String> items = pool(CLASSES[idx][0], cid);

        // 内存过滤：类型已在取池时限定，这里只过滤年份/地区
        List<String> hit = new ArrayList<String>();
        for (String it : items) {
            if (cid.length() > 0 && !cid.equals(jsonNum(it, "type_id"))) continue;
            if (year.length() > 0 && !jsonStr(it, "vod_year").startsWith(year)) continue;
            if (area.length() > 0 && jsonStr(it, "vod_area").indexOf(area) < 0) continue;
            hit.add(it);
        }

        // 分页：每页 60 条
        int page = safeInt(pg);
        int per = 60;
        int from = (page - 1) * per;
        int to = Math.min(hit.size(), from + per);
        StringBuilder arr = new StringBuilder();
        if (from < hit.size()) {
            for (int i = from; i < to; i++) {
                if (arr.length() > 0) arr.append(",");
                arr.append(hit.get(i));
            }
        }
        int pagecount = Math.max(1, (hit.size() + per - 1) / per);
        return "{\"code\":1,\"msg\":\"ok\",\"page\":" + page + ",\"pagecount\":" + pagecount
                + ",\"limit\":\"" + per + "\",\"total\":" + hit.size() + ",\"list\":[" + arr + "]}";
    }

    /**
     * 取缓存池：并行抓多个子分类 × 多页，缓存后筛选就很快
     */
    private static List<String> pool(final String tid, final String cid) {
        final String key = tid;
        synchronized (LOCK) {
            List<String> cached = POOL.get(key);
            if (cached != null) return cached;
        }

        final List<String> subs = allSubs(tid);
        final List<String> out = Collections.synchronizedList(new ArrayList<String>());
        List<Thread> ts = new ArrayList<Thread>();
        for (final String sub : subs) {
            for (int p = 1; p <= 2; p++) {
                final int page = p;
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        String body = fetch(UP + "&t=" + sub + "&pg=" + page);
                        out.addAll(splitItems(listArray(body)));
                    }
                });
                t.start();
                ts.add(t);
            }
        }
        long deadline = System.currentTimeMillis() + 7000;
        for (Thread t : ts) {
            long left = deadline - System.currentTimeMillis();
            if (left <= 0) break;
            try { t.join(left); } catch (Throwable ignored) { }
        }
        synchronized (LOCK) {
            POOL.put(key, out);
        }
        return out;
    }

    /** 该分类下所有子分类 id */
    private static List<String> allSubs(String tid) {
        List<String> out = new ArrayList<String>();
        String[] types = CLASSES[indexOf(tid)][2].split(",");
        for (String s : types) {
            int d = s.indexOf('$');
            if (d >= 0) out.add(s.substring(d + 1));
        }
        return out;
    }

    /** 选出该分类（可限定类型）下要抓的子分类 id */
    private static List<String> subsFor(String tid, String cid) {
        List<String> out = new ArrayList<String>();
        int idx = indexOf(tid);
        String[] types = CLASSES[idx][2].split(",");
        if (cid.length() > 0) {
            out.add(cid);
            return out;
        }
        for (int i = 0; i < types.length && out.size() < 3; i++) {
            int d = types[i].indexOf('$');
            if (d >= 0) out.add(types[i].substring(d + 1));
        }
        return out;
    }

    private static int indexOf(String tid) {
        for (int i = 0; i < CLASSES.length; i++) {
            if (CLASSES[i][0].equals(tid)) return i;
        }
        return 0;
    }

    // ---------------- 详情 / 搜索 ----------------

    @Override
    public String detailContent(List<String> ids) {
        try {
            return "{\"list\":" + limit(listArray(fetch(UP + "&ids=" + ids.get(0))), 1) + "}";
        } catch (Throwable e) {
            return "{\"list\":[]}";
        }
    }

    @Override
    public String searchContent(String key, boolean quick) {
        return "{\"list\":" + limit(listArray(fetch(UP + "&wd=" + enc(key) + "&pg=1")), 40) + "}";
    }

    @Override
    public String searchContent(String key, boolean quick, String pg) {
        return "{\"list\":" + limit(listArray(fetch(UP + "&wd=" + enc(key) + "&pg=" + pg)), 40) + "}";
    }

    // ---------------- 工具 ----------------

    private static String nz(String s) { return s == null ? "" : s; }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (Throwable e) { return 1; }
    }

    private static String jsonStr(String json, String key) {
        int i = json.indexOf("\"" + key + "\"");
        if (i < 0) return "";
        int c = json.indexOf(':', i);
        if (c < 0) return "";
        int q1 = json.indexOf('"', c + 1);
        if (q1 < 0) return "";
        int q2 = json.indexOf('"', q1 + 1);
        if (q2 < 0) return "";
        return json.substring(q1 + 1, q2);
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

    /** 把上游原始 JSON 包装成本 App 需要的格式 */
    private static String wrapList(String body, String pg, int per) {
        String arr = listArray(body);
        int n = splitItems(arr).size();
        int pagecount = Math.max(1, (n + per - 1) / per);
        return "{\"code\":1,\"msg\":\"ok\",\"page\":" + pg + ",\"pagecount\":" + pagecount
                + ",\"limit\":\"" + per + "\",\"total\":" + n + ",\"list\":" + arr + "}";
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