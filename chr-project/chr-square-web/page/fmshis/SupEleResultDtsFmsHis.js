layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;


    var cellId = $("#cellId").val();

    var tableIns = table.render({
        elem: "#supEleResultDtsList",
        url:  common.fmsHisPath("/supeleresultdtsfmshis/list"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                console.log(reData)
                return {
                    "count": reData.total,
                    "code": code, //解析接口状态
                    "data": reData.data //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                common.reloadLoginPage();
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",

        where: {
              requestData: {hedId: cellId}
        },
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        // toolbar:true,
        // defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
        //     title: '提示'
        //     ,layEvent: 'LAYTABLE_TIPS'
        //     ,icon: 'layui-icon-tips'
        // }],
        cols: [[
            {field:'index', title: '序号', width: 60,align: "center", templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'hedId', title: 'hedId',hide:true, align: 'center' },
            { field: 'flowCode', title: '流程', minWidth: 100, align: "center" },
            { field: 'startTime', title: '开始时间', align: 'center' ,width:200},
            { field: 'stopTime', title: '结束时间', align: 'center' ,width:200},
            { field: 'startCapacity', title: '开始容量', align: 'center' },
            { field: 'stopCapacity', title: '结束容量', align: 'center' },
            { field: 'startVoltage', title: '开始电压', align: 'center' },
            { field: 'stopVoltage', title: '结束电压', align: 'center' },
            { field: 'startCurrent', title: '开始电流', align: 'center' },
            { field: 'stopCurrent', title: '结束电流', align: 'center' },
            { field: 'startEnergy', title: '开始能量', align: 'center' },
            { field: 'stopEnergy', title: '结束能量', align: 'center' },
            { field: 'temperature', title: '温度', align: 'center' },
            { field: 'sequence', title: '序列', align: 'center' },
            { field: 'vacuum', title: '真空度', align: 'center' },
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , size: 'sm'
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit:99999 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            where: {
                data: cellId
            }
        },'data')
    });

})
