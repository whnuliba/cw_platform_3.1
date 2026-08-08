layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        laydate=layui.laydate,
        table = layui.table;
    var d = new Date();
    var min = d.getMinutes()
    d.setMinutes(min - 10, 0, 0);
    laydate.render({
        elem: '#bTime',
        value: d,
        type: 'datetime'
    });
    d.setMinutes(min + 10, 0, 0);
    laydate.render({
        elem: '#eTime',
        type: 'datetime',
        value: new Date()
    });

    httputil.post({
        url:common.fmsPath("/line/guest/all")
    },function(data){
        $(".lineId").empty();
        $(data).each(function(i,da){
            $(".lineId").append("<option value='"+da.id+"'>"+da.lineNo+"</option>>")
        });
        form.render('select' );
    });
    var tableIns;
    // var cellStates = [];
    // httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
    //     cellStates = data;
    // }, function (err) {
    // });
    var initTable = false;
    var tableIns = table.render({
        elem: "#processList",
        // url:  common.fmsPath("/process/list"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "count":0,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                common.reloadLoginPage();
            }else{
                layer.alert("请求失败"+res.data,{ icon: 6 });
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        loading:false,
        contentType: "application/json",
        toolbar:true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'processCode',hide:true, title: '工序编码',  align: "center" },
            { field: 'processName', title: '工序名称', align: 'center' },
            { field: 'lineNo',title: '线体',  align: "center" },
            { field: 'ok',hide:true, title: '良品', align: 'center' },
            { field: 'okCount', title: '良品数量', align: 'center' },
            { field: 'ng',hide:true, title: 'NG', align: 'center' },
            { field: 'ngCount', title: 'NG数量', align: 'center' },
            { field: 'rt',hide:true, title: '复测', align: 'center' },
            { field: 'rtCount', title: '需复测数量', align: 'center' },
            { title: '操作',hide:true, minWidth: 175, templet: '#processListBar', fixed: "right", align: "center" }
        ]]
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 20]
        , size: 'sm'
        , limit:100 //每页默认显示的数量
    });

    tableIns.reload();
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineId =$(".lineId").val();
        var bTime =$(".bTime").val();
        var eTime =$(".eTime").val();
        var lineNo =$(".lineNo").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            where: {
                data: {lineId:lineId,bTime:bTime,eTime:eTime,lineNo:lineNo}
            },
            url: common.fmsPath("/report/guest/cell_state_count")
        },'data')
    });

    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加工序",
            type: 2,
            content: "processAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".processCode").val(edit.processCode);
                    body.find(".processName").val(edit.processName);
                    body.find(".useState").val(edit.useState);
                    body.find(".template").val(edit.template);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }
    $(".addNews_btn").click(function () {
        addProcessInfo();
    })
    //批量删除
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
    })
    //列表操作
    table.on('tool(processList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此电芯型号吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/process/del"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
    });

})
