layui.define(['jquery', 'layer', 'common', 'httputil'], function (exports) {

    var httputil = layui.httputil,
        common = layui.common;
    var array = {};
    httputil.post({
        url: common.wcsPath("/Const/guest/GetAllConst"),
        async: false
        // data: JSON.stringify({data:data.field})
    }, function (data) {
        array = data;
    }, function (err) {
    });
    var constPcs = {
        GetName: function (id, url) {
            for (var i = 0; i < array[url].length; i++) {
                if (array[url][i]['Id'] == id) {
                    return array[url][i]['Name'];
                }
            }
            return id;
        },
        GetArray:function () {
            return array;
        }
    };
    exports("constPcs", constPcs)
})