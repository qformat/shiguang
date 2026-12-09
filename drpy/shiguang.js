// 拾光影院 · 自有首页（分类 + 筛选）
// 分类：电影 / 连续剧 / 动漫 / 综艺 / 纪录片 / 短剧 / 体育
// 筛选：类型（切换子分类）、年份、地区；年份/地区由本地多页过滤实现
var rule = {
    title: '拾光影院',
    host: 'https://api.wujinapi.me',
    homeUrl: '/api.php/provide/vod?ac=detail&t=6&pg=1',
    searchUrl: '/api.php/provide/vod?ac=detail&wd=**&pg=fypage',
    detailUrl: '/api.php/provide/vod?ac=detail&ids=fyid',
    searchable: 2,
    quickSearch: 1,
    filterable: 1,
    play_parse: false,
    lazy: '',
    multi: 1,
    timeout: 9000,
    limit: 6,
    url: '/api.php/provide/vod?ac=detail&cate=fyclass&pg=fypage',
    class_name: '电影&连续剧&动漫&综艺&纪录片&短剧&体育',
    class_url: 'movie&tv&anime&variety&doc&short&sport',

    filter_url: '/api.php/provide/vod?ac=detail&cate=fyclass&pg=fypage&t={{fl.cid}}&year={{fl.year}}&area={{fl.area}}',
    filter: {
        movie: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '6' }, { n: '动作', v: '6' }, { n: '喜剧', v: '7' },
                { n: '爱情', v: '8' }, { n: '科幻', v: '9' }, { n: '恐怖', v: '10' },
                { n: '剧情', v: '11' }, { n: '战争', v: '12' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' },
                { n: '2021', v: '2021' }, { n: '2020', v: '2020' }, { n: '2019', v: '2019' } ] },
            { key: 'area', name: '地区', value: [
                { n: '全部', v: '' }, { n: '大陆', v: '大陆' }, { n: '香港', v: '香港' },
                { n: '台湾', v: '台湾' }, { n: '美国', v: '美国' }, { n: '韩国', v: '韩国' },
                { n: '日本', v: '日本' }, { n: '英国', v: '英国' } ] }
        ],
        tv: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '13' }, { n: '国产', v: '13' }, { n: '香港', v: '14' },
                { n: '台湾', v: '15' }, { n: '美国', v: '16' }, { n: '韩国', v: '22' },
                { n: '日本', v: '23' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' },
                { n: '2021', v: '2021' } ] }
        ],
        anime: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '29' }, { n: '国产', v: '29' }, { n: '日韩', v: '30' },
                { n: '欧美', v: '31' }, { n: '港台', v: '42' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' } ] }
        ],
        variety: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '25' }, { n: '大陆', v: '25' }, { n: '日韩', v: '26' },
                { n: '港台', v: '27' }, { n: '欧美', v: '28' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' } ] }
        ],
        doc: [
            { key: 'cid', name: '类型', value: [ { n: '全部', v: '21' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' } ] }
        ],
        short: [
            { key: 'cid', name: '类型', value: [ { n: '全部', v: '41' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' } ] }
        ],
        sport: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '38' }, { n: '综合', v: '38' }, { n: '足球', v: '45' },
                { n: '篮球', v: '39' } ] }
        ]
    },

    推荐: 'json:list;vod_name;vod_pic;vod_remarks;vod_id',

    一级: `js:
        function getParam(url, name) {
            var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
            var s = url.split('?');
            if (s.length < 2) return '';
            var m = s[1].match(reg);
            return m ? decodeURIComponent(m[2]) : '';
        }
        var DEF = { movie:'6', tv:'13', anime:'29', variety:'25', doc:'21', short:'41', sport:'38' };
        var cate = getParam(input, 'cate') || 'movie';
        var pg = parseInt(getParam(input, 'pg') || '1');
        var t = getParam(input, 't') || DEF[cate] || '6';
        var year = getParam(input, 'year');
        var area = getParam(input, 'area');
        var BASE = 'https://api.wujinapi.me/api.php/provide/vod?ac=detail&t=' + t + '&pg=';
        var out = [];
        var seen = {};
        function push(it) {
            if (seen[it.vod_id]) return;
            seen[it.vod_id] = 1;
            out.push({ title: it.vod_name, img: it.vod_pic, desc: it.vod_remarks, url: it.vod_id });
        }
        function match(it) {
            if (year && String(it.vod_year) !== year) return false;
            if (area && String(it.vod_area).indexOf(area) < 0) return false;
            return true;
        }
        try {
            if (year || area) {
                // 有筛选：多翻几页，本地过滤
                for (var p = 0; p < 5; p++) {
                    var j = JSON.parse(request(BASE + (pg + p)));
                    var list = j.list || [];
                    if (list.length === 0) break;
                    for (var i = 0; i < list.length; i++) {
                        if (match(list[i])) push(list[i]);
                    }
                    if (out.length >= 30) break;
                }
            } else {
                var j = JSON.parse(request(BASE + pg));
                var list = j.list || [];
                for (var i = 0; i < list.length; i++) push(list[i]);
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