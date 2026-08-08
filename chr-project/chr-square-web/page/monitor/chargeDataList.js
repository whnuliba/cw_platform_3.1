layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        table = layui.table;
    var laydate = layui.laydate;




        var tableIns = table.render({
            elem: "#BomSubItemList",
            url: common.serverPath("/bus/monitor/charge/query/data"),
            method: "post",
            parseData: function (res) {
                var code = 0;
                if (res.code == 200) {
                    code = 0;
                    var reData = res.data.cells;
                    return {
                        "count": res.data.total,
                        "code": code, //解析接口状态
                        "data": reData //解析数据列表
                    }
                } else if (res.code == 401) {
                    layer.alert("访问拒绝" + res.data, {icon: 6});
                } else if (res.code == 402) {
                    common.reloadLoginPage();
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
            // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
            toolbar: true,
            defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
                title: '提示'
                , layEvent: 'LAYTABLE_TIPS'
                , icon: 'layui-icon-tips'
            }],
            cols: [[
                {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
                {field: 'ch', title: '通道',width:60, align: "center"},
                {field: 'ce', title: '电芯', width:220, align: "center"},
                {field: 'sp', title: '步次', width:60,align: "center"},
                {field: 'ds', title: '状态',width:120,align: "center"},
                {field: 'vo', title: '电压',width:100, align: "center"},
                {field: 'cu', title: '电流',width:100, align: "center"},
                {field: 'lv', title: '线压',width:100, align: "center"},
                {field: 'cp', title: '容量',width:100, align: "center"},
                {field: 'ey', title: '能量',width:100, align: "center"},
                {field: 'tm', title: '温度',width:60, align: "center"},
                {field: 'vm', title: '真空度',width:60, align: "center"},
                {field: 'st', title: '步次时间',width:60, align: "center"},
                {field: 'rt', title: '相对时间',width:60, align: "center", width:150},
                {field: 'at', title: '绝对时间', align: "center", width:150},
                {field: 'cy', title: '循环',width:60, align: "center"},
                {field: 'ss', title: '通道状态',width:120, align: "center"}
            ]]
            , size: 'sm'
        });


    function getWhere() {
        var cellId = $(".cellId").val();
        var data =
            {
                data: cellId.split('_')[1]
            }
        return data;
    }

    setInterval(function () {
        tableIns.reload();
    },10000)

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineNo = $(".lineNo").val();
        var orderNo = $(".orderNo").val();
        var lotNo = $(".lotNo").val();
        var cellBarCode = $(".cellBarCode").val();
        var lineState = $(".lineState").val();
        var cellState = $(".cellState").val();
        var trayNo = $(".trayNo").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: getWhere()
        }, 'data')
    });

    //流程明细
    function cellFlowDts(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '768px'],
            title: "流转明细",
            type: 2,
            content: "cellFlowList.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".cellId").val(edit.id);
                    body.find(".cellBarCode").val(edit.cellBarCode);
                    form.render();
                }
            }
        })
        //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }

    //列表操作
    table.on('tool(celluploadList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'flow') { //编辑
            cellFlowDts(data);
        }
    });

    $('body').on('keyup',function(e){
        //我这里是监控空格和回车键
        if(e.keyCode == 27)
        {
            parent.layer.closeAll();
        }});


})
