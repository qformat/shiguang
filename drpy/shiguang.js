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

    // 筛选地址模板（drpy 用 {{fl.xxx}} 填充）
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
                { n: '韩国', v: '15' }, { n: '欧美', v: '16' }, { n: '台湾', v: '21' },
                { n: '日本', v: '22' }, { n: '海外', v: '23' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' },
                { n: '2021', v: '2021' }, { n: '2020', v: '2020' }, { n: '2019', v: '2019' } ] }
        ],
        anime: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '29' }, { n: '国产', v: '29' }, { n: '日韩', v: '30' },
                { n: '欧美', v: '31' }, { n: '港台', v: '32' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' },
                { n: '2021', v: '2021' } ] }
        ],
        variety: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '25' }, { n: '大陆', v: '25' }, { n: '港台', v: '26' },
                { n: '日韩', v: '27' }, { n: '欧美', v: '28' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' } ] }
        ],
        doc: [
            { key: 'cid', name: '类型', value: [ { n: '全部', v: '20' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' }, { n: '2022', v: '2022' } ] }
        ],
        short: [
            { key: 'cid', name: '类型', value: [ { n: '全部', v: '46' } ] },
            { key: 'year', name: '年份', value: [
                { n: '全部', v: '' }, { n: '2026', v: '2026' }, { n: '2025', v: '2025' },
                { n: '2024', v: '2024' }, { n: '2023', v: '2023' } ] }
        ],
        sport: [
            { key: 'cid', name: '类型', value: [
                { n: '全部', v: '36' }, { n: '综合', v: '36' }, { n: '足球', v: '37' },
                { n: '篮球', v: '38' }, { n: '网球', v: '39' }, { n: '斯诺克', v: '40' } ] }
        ]
    },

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