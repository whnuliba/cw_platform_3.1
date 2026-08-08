layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate', 'constPcs'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        constPcs = layui.constPcs,
        table = layui.table;
    var laydate = layui.laydate;
    //执行laydate实例
    var d = new Date();
    var min = d.getMinutes()
    d.setMinutes(min - 10, 0, 0);
    laydate.render({
        elem: '#bTime',
        value: d,
        type: 'datetime'
    });
    laydate.render({
        elem: '#eTime',
        type: 'datetime'
    });

    /*   var GetLocType;
       httputil.post({
           url: common.wcsPath("/Const/guest/GetLocType"),
           async: false
           // data: JSON.stringify({data:data.field})
       }, function (data) {
           GetLocType = data;
       }, function (err) {
       });*/

    function GetLocType(id) {
        for (var i = 0; i < GetLocType.length; i++) {
            if (GetLocType[i]['Id'] === id) {
                return useState[i]['Name'];
            }
        }
        return id;
    }

    var tableIns = table.render({
        elem: "#pltProcTimeViewList",
        id: 'pltProcTimeViewList',
        url: common.wcsPath("/pltproctimeview/list"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data.data;
                return {
                    "count": res.data.total,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝" + res.data, {icon: 6});
            } else if (res.code == 402) {
                common.reloadLoginPage();
            } else if (res.code == 500) {
                layer.alert('请求失败！' + res.data)
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",
        request: {
            pageName: 'current',
            limitName: 'pageSize'
        },
        where: getWhere(),
        cols: [[
            {field: 'JobId', title: 'JobId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            {field: 'TimeId', title: 'TimeId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            // { field: 'taskGroupId', title: 'taskGroupId',rowspan: 2 ,hide:true, minWidth: 100, align: "center" },
            {field: 'pltCode', title: '托盘条码', align: 'center', width: 105},
            {field: 'pltCateName', title: '托盘类型', align: 'center', width: 105},
            {
                field: 'carryState', title: '搬运状态', align: 'left', width: 100, templet: function (data) {
                    return constPcs.GetName(data['carryState'], "GetPltCarryState");
                }
            },
            {field: 'locName', title: '当前位置', align: 'left', width: 200},
            {
                field: 'matlState', title: '电池状态', align: 'left', width: 200, templet: function (data) {
                    return constPcs.GetName(data['matlState'], "GetMatlState");
                }
            },
            {
                field: 'mesState', title: '接口状态', align: 'left', width: 180, templet: function (data) {
                    return constPcs.GetName(data['mesState'], "GetMesState");
                }
            },
            {
                field: 'loadState', title: '载货状态', align: 'left', width: 100, templet: function (data) {
                    return constPcs.GetName(data['loadState'], "GetPltLoadState");
                }
            },
            {field: 'matlCount', title: '电芯数量', align: 'center', width: 150},
            {field: 'wareName', title: '所在仓库', align: 'left', width: 100},
            {field: 'laneName', title: '所在巷道', align: 'left', width: 100},
            {
                field: 'toMatlState', title: '下一状态', align: 'left', width: 200, templet: function (data) {
                    return constPcs.GetName(data['toMatlState'], "GetMatlState");
                }
            },
            {field: 'readyTime', title: '到位时间', align: 'center', width: 150},
            {field: 'finishTime', title: '完成时间', align: 'center', width: 150},
            {field: 'timeOut', title: '超时时间', align: 'center', width: 150},
            {field: 'differenceTime', title: '剩余时间', align: 'right', width: 220, fixed: "right"},
            // {title: '操作', width: 400, templet: '#palletInfoListBar', fixed: "right", align: "center"}
        ]]
        , size: 'sm'
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit: 15 //每页默认显示的数量
        , done: function (res, curr, count) {
            soulTable.render(this);
            $(".layui-table-main tr").each(function (index, val) {
                $($(".layui-table-fixed-l .layui-table-body tbody tr")[index]).height($(val).height());
                $($(".layui-table-fixed-r .layui-table-body tbody tr")[index]).height($(val).height());
            });
        }
    });

    function getWhere() {
        var pltCode = $(".pltCode").val();
        var pltCateName = $(".pltCateName").val();
        var carryState = $(".carryState").val();
        var loadState = $(".loadState").val();
        var MatlState = $(".MatlState").val();
        var bTime = $(".bTime").val();
        var eTime = $(".eTime").val();
        var data =
            {
                requestData: {
                    pltCode: pltCode,
                    pltCateName: pltCateName,
                    carryState: carryState,
                    loadState: loadState,
                    bTime: bTime,
                    eTime: eTime,
                    matlState: MatlState
                }
            }
        return data;
    }

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: getWhere()
        }, 'data')
    });

    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
        $(".carryState option:first").prop("selected", 'selected');
        $(".loadState option:first").prop("selected", 'selected');
        $(".MatlState option:first").prop("selected", 'selected');
    })


    var constPcsArray = constPcs.GetArray();
    for (var i = 0; i < constPcsArray['GetPltCarryState'].length; i++) {
        $('#carryState').append('<option value=' + constPcsArray['GetPltCarryState'][i]['Id'] + '>' + constPcsArray['GetPltCarryState'][i]['Name'] + '</option>')
    }
    for (var i = 0; i < constPcsArray['GetPltLoadState'].length; i++) {
        $('#loadState').append('<option value=' + constPcsArray['GetPltLoadState'][i]['Id'] + '>' + constPcsArray['GetPltLoadState'][i]['Name'] + '</option>')
    }
    for (var i = 0; i < constPcsArray['GetMatlState'].length; i++) {
        $('#MatlState').append('<option value=' + constPcsArray['GetMatlState'][i]['Id'] + '>' + constPcsArray['GetMatlState'][i]['Name'] + '</option>')
    }
    form.render();

})