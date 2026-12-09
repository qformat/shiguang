package com.github.catvod.spider;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;

import com.github.catvod.crawler.Spider;

/**
 * 拾光影院自有源
 * 分类、筛选全部由我们自己定；内容通过本机聚合接口 http://127.0.0.1:8899/vod 获取
 */
public class SGHome extends Spider {

    private static final String API = "http://127.0.0.1:8899/vod";

    @Override
    public void init(Context context) {
    }

    @Override
    public void init(Context context, String ext) {
    }

    private static String q(StringBuilder sb, String k, String v) {
        if (v == null || v.length() == 0) return sb.toString();
        return null;
    }

    /** 分类 + 筛选面板 */
    @Override
    public String homeContent(boolean filter) {
        String[][] cls = {
                {"1", "电影"}, {"2", "连续剧"}, {"3", "动漫"}, {"4", "综艺"},
                {"5", "纪录片"}, {"6", "短剧"}, {"7", "体育"}
        };
        StringBuilder sb = new StringBuilder();
        sb.append("{\"class\":[");
        for (int i = 0; i < cls.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"type_id\":\"").append(cls[i][0])
              .append("\",\"type_name\":\"").append(cls[i][1]).append("\"}");
        }
        sb.append("],\"filters\":{");

        String years = "[{\"n\":\"全部\",\"v\":\"\"},{\"n\":\"2026\",\"v\":\"2026\"},{\"n\":\"2025\",\"v\":\"2025\"}," +
                "{\"n\":\"2024\",\"v\":\"2024\"},{\"n\":\"2023\",\"v\":\"2023\"},{\"n\":\"2022\",\"v\":\"2022\"}," +
                "{\"n\":\"2021\",\"v\":\"2021\"},{\"n\":\"2020\",\"v\":\"2020\"},{\"n\":\"2019\",\"v\":\"2019\"}]";
        String areas = "[{\"n\":\"全部\",\"v\":\"\"},{\"n\":\"大陆\",\"v\":\"大陆\"},{\"n\":\"香港\",\"v\":\"香港\"}," +
                "{\"n\":\"台湾\",\"v\":\"台湾\"},{\"n\":\"美国\",\"v\":\"美国\"},{\"n\":\"韩国\",\"v\":\"韩国\"}," +
                "{\"n\":\"日本\",\"v\":\"日本\"},{\"n\":\"英国\",\"v\":\"英国\"}]";
        String sorts = "[{\"n\":\"时间\",\"v\":\"\"},{\"n\":\"人气\",\"v\":\"hot\"}]";

        for (int i = 0; i < cls.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(cls[i][0]).append("\":[")
              .append("{\"key\":\"year\",\"name\":\"年份\",\"value\":").append(years).append("},")
              .append("{\"key\":\"area\",\"name\":\"地区\",\"value\":").append(areas).append("},")
              .append("{\"key\":\"by\",\"name\":\"排序\",\"value\":").append(sorts).append("}");
            sb.append("]");
        }
        sb.append("}}");
        return sb.toString();
    }

    /** 分类列表，带筛选参数 */
    @Override
    public String categoryContent(String tid, String pg, boolean filter, HashMap<String, String> extend) {
        StringBuilder url = new StringBuilder(API);
        url.append("?ac=detail&t=").append(tid).append("&pg=").append(pg);
        if (extend != null) {
            String year = extend.get("year");
            String area = extend.get("area");
            if (year != null && year.length() > 0) url.append("&year=").append(enc(year));
            if (area != null && area.length() > 0) url.append("&area=").append(enc(area));
        }
        return fetch(url.toString());
    }

    @Override
    public String detailContent(List<String> ids) {
        try {
            return fetch(API + "?ac=detail&ids=" + ids.get(0));
        } catch (Throwable e) {
            return "{\"list\":[]}";
        }
    }

    @Override
    public String searchContent(String key, boolean quick) {
        return fetch(API + "?ac=detail&wd=" + enc(key) + "&pg=1");
    }

    @Override
    public String searchContent(String key, boolean quick, String pg) {
        return fetch(API + "?ac=detail&wd=" + enc(key) + "&pg=" + pg);
    }

    private static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Throwable e) { return s; }
    }

    private static String fetch(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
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
            return "{\"list\":[],\"msg\":\"" + e.getClass().getSimpleName() + "\"}";
        }
    }
}