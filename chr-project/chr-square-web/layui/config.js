//config的设置是全局的
layui.config({
    dir:'/layui/',
    base: '/layui/ext/' //假设这是你存放拓展模块的根目录
    ,version: true
}).extend({ //设定模块别名
    httputil: 'httputil', //如果 mymod.js 是在根目录，也可以不用设定别名
    common: 'common',
    bodyTab: "bodyTab",
    constPcs: "constPcs",
    soulTable: 'soulTable'
});

//你也可以忽略 base 设定的根目录，直接在 extend 指定路径（主要：该功能为 layui 2.2.0 新增）
// layui.extend({
//     mod2: '{/}http://cdn.xxx.com/lib/mod2' // {/}的意思即代表采用自有路径，即不跟随 base 路径
// })

