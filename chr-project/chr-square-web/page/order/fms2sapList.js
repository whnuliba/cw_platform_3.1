layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable','laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        table = layui.table;
    var cron = {};

    var laydate = layui.laydate;

    laydate.render({
        elem: '#startTime',
        type:'datetime'
    });
    laydate.render({
        elem: '#endTime',
        type:'datetime'
    });

    var tableIns = table.render({
        elem: "#fms2sapList",
        url: common.fmsPath("/fmssubmitworktosap/list"),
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
                window.location.href = "/page/login/login.html";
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
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        cols: [[
            {
                field: 'index', title: '序号', width: 80, templet: function (d) {
                    return d.LAY_INDEX;
                }, align: "center"
            },
            {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
            {field: 'cellBarCode', title: '电芯编码', align: 'center', width: 220},
        /*    {field: 'workHour1', title: '机械工时', align: 'center', width: 150},
            {field: 'workHour2', title: '人工工时', align: 'center', width: 150},
            {field: 'workHour3', title: '等待工时',  align: 'center', width: 150},*/
            {field: 'processCode', title: '工序编码', align: 'center'},
            {field: 'lineNo', title: '线体', align: 'center', width: 150},
            {field: 'workSpace', title: '工厂', align: 'center'},
            {field: 'orderTypeName', title: '工单类型', align: 'center'},
            {field: 'lotNo', title: '批次', align: 'center'},
            {field: 'subState', title: '提交状态', align: 'center'},
            // {field: 'rowNo', title: '行项目', align: 'center'},
            // {field: 'moveType', title: '移动类型', align: 'center'},
            // {field: 'unit', title: '单位', align: 'center'},
            {field: 'wipSpace', title: '单签所在位置', align: 'center'},
            {field: 'rackCode', title: '货架号', align: 'center'},
            {field: 'orderNo', title: '工单', align: 'center'},
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size: 'sm'
        , limit: 20 //每页默认显示的数量
    });

    /**重置参数*/
    $(".delAll_btn").click(function () {
        form.val('example', {
            orderNo: '',
            lineNo: '',
            orderTypeName: '',
            cellBarCode: '',
            startTime: '',
            endTime: ''
        })
    })


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var orderNo = $(".orderNo").val();
        var lineNo = $(".lineNo").val();
        var orderTypeName = $(".orderTypeName").val();
        var cellBarCode = $(".cellBarCode").val();
        var startTime = $(".startTime").val();
        var endTime = $(".endTime").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {orderNo: orderNo, lineNo: lineNo, orderTypeName: orderTypeName
                    , cellBarCode: cellBarCode, startTime: startTime, endTime: endTime}
            }
        }, 'data')
    });

    table.on('edit(fms2sapList)', function (obj) { //注：edit是固定事件名，test是table原始容器的属性 lay-filter="对应的值"
        cron = obj.data;
    });

    $(".addNews_btn").click(function () {
        addProcessInfo();
    })


})
