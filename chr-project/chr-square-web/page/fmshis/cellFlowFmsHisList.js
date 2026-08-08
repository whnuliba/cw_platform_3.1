layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;


    var cellId = $("#cellId").val();
    var cellBarCode = $("#cellBarCode").val();

    var tableIns = table.render({
        elem: "#cellFlowList",
        url:  common.fmsHisPath("/celluploadviewhis/guest/getcells_process_flows_by_code"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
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
            data: cellBarCode
        },
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        toolbar:true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            {field:'index', title: '序号', width: 60,align: "center", templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'cellBarCode', title: '电芯条码', minWidth: 200, align: "center" },
            { field: 'processCode', title: '工序编码',align: 'center' },
            { field: 'processNameType', title: '工序名称',minWidth: 150,  align: 'center' },
            { field: 'inStation', title: '入站时间',minWidth: 150, align: 'center' },
            { field: 'outStation', title: '出站时间',minWidth: 150, align: 'center' },
            { field: 'cellState', title: '电芯状态', align: 'center' },
            { field: 'workShift', title: '班次',minWidth: 150, align: 'center' },
            { field: 'workPeople', title: '操作人员',minWidth: 150, align: 'center' },
            { field: 'deviceNo', title: '设备编码', align: 'center' },
            { field: 'totalCapacity', title: '容量',minWidth: 150, align: 'center' },
            { field: 'endVoltage', title: '结束电压',minWidth: 150, align: 'center' },
            { field: 'ocv', title: 'ocv',minWidth: 150, align: 'center' },
            { field: 'imp', title: 'imp',minWidth: 150, align: 'center' },
            { field: 'DCIRValue', title: 'DCIR值',minWidth: 150, align: 'center' },
            { field: 'rackHeRate', title: '注液量',minWidth: 100, align: 'center' },
            { title: '操作',hide:true, minWidth: 175, templet: '#cellFlowListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        ,size: 'sm'
        , limit:24 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            where: {
                data: cellBarCode
            }
        },'data')
    });
    //列表操作
    table.on('tool(cellFlowList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'query-device') { //编辑
            //addProcessInfo(data);
        }
    });

})
