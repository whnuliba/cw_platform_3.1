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
    var returnData = {};
        var tableIns = table.render({
            elem: "#celluploadList",
            url: common.fmsPath("/bom/list"),
            method: "post",
            parseData: function (res) {
                console.log(res)
                returnData = res;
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
                {
                    field: 'index', title: '序号', width: 60, align: "center", templet: function (d) {
                        return d.LAY_INDEX;
                    }
                },
                {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
                {field: 'bomName', title: 'BOM名称', align: "center"},
                {field: 'bomRevision', title: 'BOM版本', align: "center"},
                {field: 'bomTypeName', title: 'BOM类型名称', align: "center"},
                {field: 'createTime', title: '创建时间', align: "center"},
                {title: '操作', minWidth: 175, templet: '#celluploadListBar', fixed: "right", align: "center"}
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , size: 'sm'
            , page: true //是否显示分页
            , limits: [10, 15, 20, 24, 36]
            , limit: 15 //每页默认显示的数量
        });

    window.ss = function () {
        return returnData;
    }

    function getWhere() {
        var bomName = $(".bomName").val();
        var bomRevision = $(".bomRevision").val();
        var bomTypeName = $(".bomTypeName").val();
        var data =
            {
                requestData: {
                    bomName:bomName,
                    bomRevision:bomRevision,
                    bomTypeName:bomTypeName
                }
            }
        return data;
    }

    $(".delAll_btn").click(function () {
        $(".quoteBox .layui-input").val("");
    })

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: getWhere()
        }, 'data')
    });

    //流程明细
    function cellFlowDts(edit) {
        returnData = edit['itemList'];
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '768px'],
            title: "主数据详细",
            type: 2,
            content: "BomItemList.html",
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

})
