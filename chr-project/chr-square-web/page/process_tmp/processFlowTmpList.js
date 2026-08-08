layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;

       var tableIns;
       var approvalStates = [];
        function initTable(){
        return table.render({
            elem: "#processFlowList",
            id: 'processFlowList',
            url:  common.fmsPath("/process-flow-tmp/list"),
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
                    common.reloadLoginPage();
                }
                return {
                    "count": 0,
                    "code": 0, //解析接口状态
                    "data": [] //解析数据列表
                }
            },
            where: {
                requestData: {}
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
 /*           rowDrag: {/!*trigger: 'row',*!/ done: function(obj) {
                    // 完成时（松开时）触发
                    // 如果拖动前和拖动后无变化，则不会触发此方法

                }, numbers: false},*/
            cols: [[
                {field:'index', title: '序号', width: 60, align: "center" , templet: function(d) {
                        return d.LAY_INDEX;
                    }},
                { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
                { field: 'flowCode', title: '流程编码', minWidth: 100, align: "center" },
                { field: 'flowVersion', title: '版本号', minWidth: 150, align: "center" },
                { field: 'flowName', title: '流程名称', align: 'center' },
                { field: 'cellType', title: '电芯型号', align: 'center' },
                { field: 'createTime', title: '创建日期', align: 'center' },
                { field: 'createUser', title: '创建人', align: 'center'  },
                { field: 'changeType', title: '变更状态',hide:true, align: 'center'  },
                { field: 'changeTypeName', title: '变更状态', align: 'center', templet:function(d){
                        if(d.changeType===0)
                            return "新增";
                        if(d.changeType===1)
                            return "参数变更中";
                        if(d.changeType===2)
                            return "流程变更中";
                        if(d.changeType===3)
                            return "流程删除";

                    } },
                { field: 'status', title: '创建人', hide:true,align: 'center'  },
                {
                    field: 'statusName', title: '状态', align: 'center', templet: function (d) {
                        var a = common.parseValue(approvalStates,d.status);
                        if(a) return a.name;
                        return d;
                    }
                },
                {
                    field: 'flowType', title: '流程类型', align: 'center', templet: function (d) {
                        if(d.flowType == "0" ) return "正常流程";
                        if(d.flowType == "1" ) return "复测流程";
                    }
                },
                {
                    field: 'useState', title: '使用状态', align: 'center', templet: function (d) {
                        return d.useState == "0" ? "启用" : "禁用";
                    }
                },
                { title: '操作', minWidth: 300, templet: '#processFlowListBar', fixed: "right", align: "center" }
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , page: true //是否显示分页
            , limits: [10, 15, 20]
            , size : 'sm'
            , limit:15 //每页默认显示的数量
           /* ,done:function(){
                soulTable.render(this);
            }*/
        });
    }

    httputil.postDaemon({url:common.fmsPath("/constant/approve-state")},function(data){
        approvalStates = data;
        tableIns = initTable();
    },function(err){


    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var flowCode =$(".flowCode").val();
        var flowName =$(".flowName").val();
        var useState =$(".useState").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {flowCode:flowCode,flowName:flowName,useState:useState}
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
            area:['1024px','600px'],
            title: "添加工艺编辑",
            type: 2,
            content: edit?"processFlowTmpEdit.html":"processFlowTmpAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".flowCode").val(edit.flowCode);
                    body.find(".flowName").val(edit.flowName);
                    body.find(".cellType").val(edit.cellType);
                    body.find(".useState").val(edit.useState);
                    body.find(".flowType").val(edit.flowType);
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
     //编辑流程
    function addProcessFlowInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:['1366px','768px'],
            title: "编辑流程",
            type: 2,
            content: "processFlowDetailsTmpAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".flowCode").val(edit.flowCode);
                    body.find(".flowName").val(edit.flowName);
                    body.find(".cellType").val(edit.cellType);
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

    //编辑流程
    function addProcessFlowParamInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            //area:['1366px','768px'],
            title: "编辑流程",
            type: 2,
            content: "processTmpConfig.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".flowCode").val(edit.flowCode);
                    body.find(".flowName").val(edit.flowName);
                    body.find(".flowId").val(edit.id);
                    body.find(".flowName").val(edit.flowName);
                    body.find(".cellType").val(edit.cellType);
                    body.find(".useState").val(edit.useState);
                    body.find(".status").val(edit.status);
                    body.find(".processFlowTmpUri").val("/process-dts-tmp/guest/get-dts");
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

    //批量删除
    $(".delAll_btn").click(function () {
        form.val('example',{
            flowCode:'',
            flowName:'',
            useState:''
        })
    })
    table.on('edit(processFlowList)', function(obj){ //注：edit是固定事件名，test是table原始容器的属性 lay-filter="对应的值"

    });
    //列表操作
    table.on('tool(processFlowList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }
        else if(layEvent==='add-proc'){
            addProcessFlowInfo(data);
        }
        else if(layEvent==='add-param'){
            addProcessFlowParamInfo(data);
        }
        else if(layEvent==='cancel'){
            layer.confirm('取消后变更的工艺将会回滚到正常状态，你确定要取消吗？', { icon: 3, title: '提示信息' }, function (index) {
                if(data.status!=8)
                {
                    layer.alert("当前工艺不是更变状态，无法取消", { icon: 6 }, function (index) {
                    });
                    return false;
                }
                httputil.post({
                    url: common.fmsPath("/process-flow-tmp/process-flow-tmp-cancel"),
                    data: JSON.stringify({data: {flowId:data.id,status:data.status}}) //参数变更是1
                },function(data){
                    layer.alert("提交完成", { icon: 6 }, function (index) {
                        //关闭当前frame
                        layer.close(index);
                        location.reload();
                    });
                },function (err){});
            });
        }
        else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此流程吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/process-flow-tmp/del"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    tableIns.reload();
                    layer.close(index);
                },function(data){

                });
            });
        }
    });

})
