var rule = {
    title: '拾光影院',
    host: 'https://api.wujinapi.me',
    url: '/api.php/provide/vod?ac=detail&t=fyclass&pg=fypage',
    searchUrl: '/api.php/provide/vod?ac=detail&wd=**&pg=fypage',
    detailUrl: '/api.php/provide/vod?ac=detail&ids=fyid',
    searchable: 2,
    quickSearch: 1,
    filterable: 0,
    class_name: '电影&连续剧&动漫&综艺&纪录片&短剧&体育',
    class_url: '6&13&29&25&21&41&38',
    一级: 'json:list;vod_name;vod_pic;vod_remarks;vod_id',
    二级: 'json:list;vod_name;vod_pic;vod_remarks;vod_id',
    搜索: 'json:list;vod_name;vod_pic;vod_remarks;vod_id'
};