layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;

    var tableIns = table.render({
        elem: "#approvalList",
        url:  common.fmsPath("/approval/list"),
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
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        toolbar:true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
/*        rowDrag: {/!*trigger: 'row',*!/ done: function(obj) {
                // 完成时（松开时）触发
                // 如果拖动前和拖动后无变化，则不会触发此方法

            }, numbers: false},*/
        cols: [[
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'bizCode', title: '业务编码', minWidth: 100, align: "center" },
            { field: 'bizName', title: '业务名称', align: 'center' },
            { field: 'createTime', title: '创建日期', align: 'center' },
            { field: 'createUser', title: '创建人', align: 'center' },
            { field: 'uri', title: '地址模板', align: 'center' },
            { title: '操作', minWidth: 175, templet: '#approvalListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size : 'sm'
        , limit:15 //每页默认显示的数量
        ,done:function(){
            soulTable.render(this);
        }
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var bizCode =$(".bizCode").val();
        var bizName =$(".bizName").val();
        var status =$(".status").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {bizCode:bizCode,bizName:bizName,status:status}
            }
        },'data')
    });

    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:['1024px','600px'],
            title: "添加审批类型",
            type: 2,
            content: "approvalAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".uri").val(edit.processCode);
                    body.find(".bizName").val(edit.processName);
                    body.find(".bizCode").val(edit.processName);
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

    function addUser(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:['1366px','768px'],
            title: "管理审批用户",
            type: 2,
            content: "approvalUser.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".bizCode").val(edit.bizCode);
                    body.find(".bizName").val(edit.bizName);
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
        $(".bizCode").val('');
        $(".bizName").val('');
    })
    //列表操作
    table.on('tool(approvalList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }  else if(layEvent==='appUser'){
            addUser(data);
        }
        else if (layEvent === 'del') { //删除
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
