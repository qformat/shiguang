// 拾光影院 · 自有首页（带筛选）
// 分类：电影 / 连续剧 / 动漫 / 综艺 / 纪录片 / 短剧 / 体育
// 筛选：类型（子分类）、年份、地区 —— 数据源「量子资源」
var rule = {
    title: '拾光影院',
    host: 'https://cj.lziapi.com',
    homeUrl: '/api.php/provide/vod?ac=detail&t=6&pg=1',
    searchUrl: '/api.php/provide/vod?ac=detail&wd=**&pg=fypage',
    detailUrl: '/api.php/provide/vod?ac=detail&ids=fyid',
    searchable: 2,
    quickSearch: 1,
    filterable: 1,
    play_parse: false,
    lazy: '',
    multi: 1,
    timeout: 8000,
    limit: 6,
    url: '/api.php/provide/vod?ac=detail&cate=fyclass&pg=fypage',
    class_name: '电影&连续剧&动漫&综艺&纪录片&短剧&体育',
    class_url: 'movie&tv&anime&variety&doc&short&sport',


    推荐: 'json:list;vod_name;vod_pic;vod_remarks;vod_id',

    一级: `js:
        function getParam(url, name) {
            var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
            var m = url.split('?')[1].match(reg);
            return m ? decodeURIComponent(m[2]) : '';
        }
        var cate = getParam(input, 'cate') || 'movie';
        var pg = getParam(input, 'pg') || '1';
        var t = getParam(input, 't');
        var year = getParam(input, 'year');
        var area = getParam(input, 'area');
        var DEF = { movie:'6', tv:'13', anime:'29', variety:'25', doc:'20', short:'46', sport:'36' };
        if (!t) t = DEF[cate] || '6';
        var u = 'https://cj.lziapi.com/api.php/provide/vod?ac=detail&t=' + t + '&pg=' + pg;
        if (year) u += '&year=' + year;
        if (area) u += '&area=' + encodeURIComponent(area);
        var out = [];
        try {
            var j = JSON.parse(request(u));
            var list = j.list || [];
            for (var i = 0; i < list.length; i++) {
                var it = list[i];
                out.push({ title: it.vod_name, img: it.vod_pic, desc: it.vod_remarks, url: it.vod_id });
            }
        } catch (e) { }
        setResult(out);
    `,

    二级: `js:
        var j = JSON.parse(request(input));
        var list = j.list || [];
        if (list.length > 0) {
            VOD = list[0];
            if (VOD.vod_blurb) VOD.vod_blurb = VOD.vod_blurb.replace(/<[^>]*>/g, '');
            if (VOD.vod_content) VOD.vod_content = VOD.vod_content.replace(/<[^>]*>/g, '');
        }
    `,

    搜索: `js:
        var d = [];
        var j = JSON.parse(request(input));
        var list = j.list || [];
        for (var i = 0; i < list.length; i++) {
            var it = list[i];
            d.push({ title: it.vod_name, img: it.vod_pic, desc: it.vod_remarks, url: it.vod_id });
        }
        setResult(d);
    `
};