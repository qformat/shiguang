// 拾光影院 · 自有首页聚合脚本
// 分类完全由我们定义：电影 / 连续剧 / 动漫 / 综艺 / 纪录片 / 短剧 / 体育
// 每个分类内部聚合「无尽资源」的多个子分类，翻页由 fypage 控制
var rule = {
    title: '拾光影院',
    host: 'https://api.wujinapi.me',
    homeUrl: '/api.php/provide/vod?ac=detail&t=6&pg=1',
    searchUrl: '/api.php/provide/vod?ac=detail&wd=**&pg=fypage',
    detailUrl: '/api.php/provide/vod?ac=detail&ids=fyid',
    searchable: 2,
    quickSearch: 1,
    filterable: 0,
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
        var MAP = {
            movie:   [6, 7, 8, 9, 10, 11, 12, 32, 34, 35],
            tv:      [13, 14, 15, 16, 22, 23, 24, 37],
            anime:   [29, 30, 31, 42, 43, 53],
            variety: [25, 26, 27, 28, 44],
            doc:     [21],
            short:   [41, 54, 55, 56, 57, 58, 59, 62, 63],
            sport:   [38, 39, 45]
        };
        function getParam(url, name) {
            var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
            var m = url.split('?')[1].match(reg);
            return m ? decodeURIComponent(m[2]) : '';
        }
        var cate = getParam(input, 'cate') || 'movie';
        var pg = getParam(input, 'pg') || '1';
        var ids = MAP[cate] || MAP.movie;
        var BASE = 'https://api.wujinapi.me/api.php/provide/vod?ac=detail&t=';
        var out = [];
        // 每页取前 3 个子分类，保证速度（3 次请求 ≈ 60 条）
        var use = ids.slice(0, 3);
        for (var i = 0; i < use.length; i++) {
            try {
                var j = JSON.parse(request(BASE + use[i] + '&pg=' + pg));
                var list = j.list || [];
                for (var k = 0; k < list.length; k++) {
                    var it = list[k];
                    out.push({
                        title: it.vod_name,
                        img: it.vod_pic,
                        desc: it.vod_remarks,
                        url: it.vod_id
                    });
                }
            } catch (e) { }
        }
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
        var wanted = [6,7,8,9,10,11,12,32,34,35,13,14,15,16,22,23,24,37,29,30,31,42,43,53,25,26,27,28,44,21,41,54,55,56,57,58,59,62,63,38,39,45];
        var j = JSON.parse(request(input));
        var list = j.list || [];
        for (var i = 0; i < list.length; i++) {
            var it = list[i];
            if (wanted.indexOf(parseInt(it.type_id)) < 0) continue;
            d.push({
                title: it.vod_name,
                img: it.vod_pic,
                desc: it.vod_remarks,
                url: it.vod_id
            });
        }
        setResult(d);
    `
};