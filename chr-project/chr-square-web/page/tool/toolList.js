layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;

    var tray = [];

    function  tableData(){
        var _tableIns =   table.render({
            elem: "#toolList",
            url:  common.fmsPath("/tool/list"),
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
                { field: 'trayNo', title: '托盘编码', minWidth: 100, align: "center" },
                { field: 'trayType', title: '托盘类型',hide:true, minWidth: 100, align: "center" },
                { field: 'cellNumber', title: '电芯数量', minWidth: 100, align: "center" },
                { field: 'length', title: '长', minWidth: 100, align: "center" },
                { field: 'width', title: '宽', minWidth: 100, align: "center" },
                { field: 'trayTypeName', title: '托盘类型', align: 'center',templet:function(d){
                    var result = "";
                        if(typeof tray ==="object"){
                            $(tray).each(function(i,da){
                                if(d.trayType==da.value)
                                 {result = da.name;}
                            });
                        }
                        return result;
                    }},
                { field: 'createTime', title: '创建日期', align: 'center' },
                { field: 'createUser', title: '创建人', align: 'center' },
                {
                    field: 'useState', title: '使用状态', align: 'center', templet: function (d) {
                        return d.useState == "0" ? "启用" : "禁用";
                    }
                },
                { title: '操作', minWidth: 175, templet: '#toolListBar', fixed: "right", align: "center" }
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , page: true //是否显示分页
            , limits: [10, 15, 20]
            , size : 'sm'
            , limit:20 //每页默认显示的数量
        });
        return _tableIns;
    }
    var tableIns = {};

    init();
    function init(){
        httputil.post({url:common.fmsPath("/constant/tool-type")},function(data){
            $(".trayType").empty();
            $(".trayType").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    tray.push(da);
                    $(".trayType").append("<option value='"+da.value+"'>"+da.name+"</option>");
                });
                form.render('select' );
                tableIns =  tableData();
            }

        },function(data){
            layer.alert("类型初始化失败:"+data.data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var trayNo =$(".trayNo").val();
        var trayType =$(".trayType").val();
        var useState =$(".useState").val();
        var cellNumber =$(".cellNumber").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {trayNo:trayNo,trayType:trayType,useState:useState,cellNumber:cellNumber}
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
            title: "添加工装",
            type: 2,
            content: "toolAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".trayNo").val(edit.trayNo);
                    body.find(".width").val(edit.width);
                    body.find(".length").val(edit.length);
                    body.find(".trayType").val(edit.trayType);
                    body.find(".trayType1").val(edit.trayType);
                    body.find(".useState").val(edit.useState);
                    body.find(".cellNumber").val(edit.cellNumber);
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
        form.val('example', {
            "trayNo": '',
            "trayType": '',
            "useState": ''
        });
    })
    //列表操作
    table.on('tool(toolList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此托盘工装吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/tool/del"),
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
