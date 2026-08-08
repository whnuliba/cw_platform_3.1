layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        laytpl = layui.laytpl,
        httputil = layui.httputil,
        common = layui.common;
        table = layui.table;


        $(".test_btn").click(function(){
            httputil.post({url:common.taskPath("/demo/task"),data:JSON.stringify({data:"test"})},
                function(data){

            });
        });


    var tableIns = table.render({
        elem: "#roleList",
        url:common.authPath("/role/list"),
        method: "post",
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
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
                layer.alert("访问拒绝", { icon: 6 });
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
        cols: [[
            //{ type: "checkbox", fixed: "left", width: 50 },
            { field: 'id', title: 'Id',hide:true,minWidth: 100, align: "center" },
            { field: 'roleName', title: '角色名称', align: 'center' },
            { field: 'roleCode', title: '角色编码', align: 'center' },
            {
                field: 'useState', title: '启用状态', align: 'center', templet: function (d) {
                    return d.useState == "0" ? "启用" : "禁用";
                }
            },
            { title: '操作', minWidth: 175, templet: '#roleListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size : 'sm'
        , limit:15 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var userName =$(".searchVal").val();
        if ( userName!= '') {
            tableIns.reload("roleList", {
                page: {
                    curr: 1 //重新从第 1 页开始
                },
                where: {
                    userName: userName
                }
            })
        } else {
            layer.msg("请输入搜索的内容");
        }
    });

    //添加用户
    function addRole(edit) {
        var index = layui.layer.open({
            title: "添加角色",
            type: 2,
            area:['1024px','600px'],
            content: "roleAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".Id").val(edit.Id);
                    body.find(".roleName").val(edit.roleName);
                    body.find(".roleCode").val(edit.roleCode);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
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
    //编辑角色
    function roleEdit(edit) {
        var index = layui.layer.open({
            title: "修改角色",
            type: 2,
            content: "roleEdit.html",
            area:['1024px','600px'],
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".roleName").val(edit.roleName);
                    body.find(".roleCode").val(edit.roleCode);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
       // layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }

    //编辑角色
    function funcEdit(edit) {
        var index = layui.layer.open({
            title: edit.roleName,
            type: 2,
            area:['400px','700px'],
            content: "funcAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".roleId").val(edit.id);
                    body.find(".roleName").val(edit.roleName);
                    body.find(".roleCode").val(edit.roleCode);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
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
        addRole();
    })

    //批量删除
    $(".delAll_btn").click(function () {
        var checkStatus = table.checkStatus('roleListTable'),
            data = checkStatus.data,
            newsId = [];
        if (data.length > 0) {
            for (var i in data) {
                newsId.push(data[i].newsId);
            }
            layer.confirm('确定删除选中的用户？', { icon: 3, title: '提示信息' }, function (index) {
                // $.get("删除文章接口",{
                //     newsId : newsId  //将需要删除的newsId作为参数传入
                // },function(data){
                tableIns.reload();
                layer.close(index);
                // })
            })
        } else {
            layer.msg("请选择需要删除的用户");
        }
    })

    //列表操作
    table.on('tool(roleList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            roleEdit(data);
        } else if (layEvent === 'func') { //打开功能
            funcEdit(data);
        } else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此角色？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.authPath("/role/del_role_del"),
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
