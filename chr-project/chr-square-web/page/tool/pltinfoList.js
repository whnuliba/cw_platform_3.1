layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;


    //获取工序
    httputil.postDaemon({
        url:common.fmsPath("/process/getall")
    },function(data){
        $(".processId").append("<option value=''>当前工序</option>>")
        $(data).each(function(i,da){
            $(".processId").append("<option value='"+da.id+"'>"+da.processName+"</option>>")
        });
        form.render('select' );
    });

    var cellStates = [];
    httputil.postDaemon({url:common.fmsPath("/constant/cell-state")},function(data){
        cellStates = data;
    },function(err){

    });

    var tray = [];

    function  tableData(){
        var _tableIns =   table.render({
            elem: "#toolList",
            url:  common.fmsPath("/plt/get-plts"),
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
                { field: 'status', title: '状态', minWidth: 100, align: "center",templet:function (d){
                    if(d.status==0) return "正常组盘";
                    if(d.status==1) return "申请拆盘";
                    return d.status;
                    } },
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
                { field: 'createUser', title: '创建人',hide:true, align: 'center' },
                { field: 'processName', title: '当前工序',hide:true, minWidth: 100, align: "center" },
                { field: 'processCode', title: '当前工序',hide:true, minWidth: 100, align: "center" },
                { field: 'processId', title: '当前工序',hide:true, minWidth: 100, align: "center" },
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
        httputil.postDaemon({url:common.fmsPath("/constant/tool-type")},function(data){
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
        var processId =$(".processId").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {trayNo:trayNo,trayType:trayType,processId:processId}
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
            title: "手工绑盘",
            type: 2,
            area:['1024px','600px'],
            content: "createPltInfo.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".trayNo").val(edit.trayNo);
                    body.find(".trayType1").val(edit.trayType);
                    body.find(".trayType").val(edit.trayType);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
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
        form.val('example',{
            trayNo:'',
            trayType:'',
            processId:''
        })
    })


    var cellTables =table.render({
        elem: "#cellDtsList",
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                if(reData.length==0)
                    $(".right-cell-dts").fadeOut('linear');
                if(reData.length>0)
                    $(".right-cell-dts").fadeIn('linear');
                return {
                    "count": 0,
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
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'cellBarCode', title: '电芯条码', minWidth: 200, align: "center" },
            { field: 'channel', title: '通道', width: 60, align: "center" },
            { field: 'processName', title: '当前工序', minWidth: 100, align: "center" },
            { field: 'cellState', title: '状态', minWidth: 100, align: "center" ,templet: function (d) {
                    var a = common.parseValue(cellStates,d.cellState);
                    if(a) return a.name;
                    return d;
                }},
            { field: 'processCode', title: '当前工序',hide:true, minWidth: 100, align: "center" },
        ]]
        ,size:"sm"
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 20]
        ,loading:false
        , size : 'sm'
        , limit:20 //每页默认显示的数量
        ,done:function(res,curr,count){
        }
    });
    var flag = false;
    //监听行单击事件（双击事件为：rowDouble）
    table.on('row(toolList)', function(obj){
        if(flag){
            return false;
        }
        var data = obj.data;
        var trayNo = data.trayNo;
        cellTables.reload({
            url:  common.fmsPath("/cell/guest/get-cell-tray_no")
           , where:{data:trayNo}
        },"data");
        //$(".right-cell-dts").animate({right:"500px"},'slow');
        //标注选中样式
        //obj.tr.addClass('layui-table-click').siblings().removeClass('layui-table-click');
    });
    $(document).click(function (e) {
        var o = e.target;
        var str =$(e.target)[0].className;
        var reg = RegExp(/layui-table-view/);
         if(str.indexOf("layui")!=-1){
            return; //包含；
        }
         $(".right-cell-dts").fadeOut('linear');
    });
    function changeProc(edit){
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:['600px','300px'],
            title: "便跟工序工序：托盘:"+edit.trayNo,
            type: 2,
            content: "pltChangeProcess.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".trayNo").val(edit.trayNo);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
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
    //列表操作
    table.on('tool(toolList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            flag = true;
            delPall(data);
            // addProcessInfo(data);
        }
        else if (layEvent === 'change') { //编辑
            changeProc(data);
        }
        else if (layEvent === 'del') { //删除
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

    function delPall(data) {
        layer.confirm('是否确认拆盘！', {
            btn: ['确定','取消'] //按钮
            ,cancel:function(index, layero){
                flag = false;
            }
        }, function(){
            httputil.post({
                url: common.fmsPath("/plt/break-up"),
                data: JSON.stringify({data:data.id})
            },function(data) {
                window.location.reload();
                flag = false;
            },function () {
                layer.alert("解绑失败!");
            });
        }, function(){
            flag = false;
        });
    }
})
