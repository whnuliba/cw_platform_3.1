layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;
    var paramId =$(".paramId").val();
    var tableIns = table.render({
        elem: "#processList",
        url:  common.authPath("/sys-p/list"),
        method: "post",
        where:{
            requestData: {paramId:paramId}
        },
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
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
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
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
            }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'paramKey', title: '参数编码', minWidth: 100, align: "center" },
            { field: 'paramValue', title: '参数值', align: 'center' },
            { field: 'createTime', title: '创建日期', align: 'center' },
            { field: 'createUser', title: '创建人', align: 'center' },
            { field: 'paramDsc', title: '描述', align: 'center' },
            {
                field: 'status', title: '使用状态', align: 'center', templet: function (d) {
                    return d.status == "0" ? "启用" : "禁用";
                }
            },
            { title: '操作', minWidth: 175, templet: '#processListBar', fixed: "right", align: "center" }
        ]]
        ,size:"sm"
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit:15 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var paramKey =$(".paramKey").val();
        var paramName =$(".paramName").val();
        var useState =$(".useState").val();
        var paramId =$(".paramId").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {paramKey:paramKey,paramName:paramName,status:useState,paramId:paramId}
            }
        },'data')
        // } else {
        //  layer.msg("请输入搜索的内容");
        // }
    });

    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加详细参数",
            type: 2,
            area: ['1366px', '768px'],
            content: "parameterDtsAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                var paramId = $('.paramId').val();
                body.find(".paramId").val(paramId);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".paramKey").val(edit.paramKey);
                    body.find(".paramValue").val(edit.paramValue);
                    body.find(".useState").val(edit.status);
                    body.find(".paramDsc").val(edit.paramDsc);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回系统参数详细列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        //layui.layer.full(index);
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
        $(".paramKey").val('');
        $(".paramValue").val('');
        $(".useState").val('');
    })
    //列表操作
    table.on('tool(processList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此系统参数详细吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.authPath("/sys-p/del"),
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
