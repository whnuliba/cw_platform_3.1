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
    var users = [];
    var tableIns;
    httputil.post({
        url:common.authPath("/user/get-all")
    },function(data){
        users=data;
        $(data).each(function(i,da){
            $(".processId").append("<option value='"+da.id+"'>"+da.realName+"</option>>")
        });
        form.render('select' );
        tableIns = loadUser();
    });
    function filterUser(us,id){
        for(var i in us){
            if(users[i].id==id)
                return users[i];
        }
    }
    function loadUser(){
       return  table.render({
        elem: "#approvalUserLst",
        id: 'approvalUserLst',
        url:  common.fmsPath("/approval/guest/approval-getuser"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200 && res.data) {
                code = 0;
                var reData =res.data ;
                $(reData).each(function(i,d){
                    var u = filterUser(users,d.userId);
                    d["realName"]=u.realName;
                    d["userName"]=u.userName;

                });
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
        where:{data:$(".bizCode").val()},
        cols: [[
            { field: 'id', title: 'id',hide:true, minWidth: 100,width:100, align: "center" },
            { field: 'userId', title: '用户ID',hide:true, width: 60, align: "center" },
            { field: 'userName', title: '登录名',width: 200, unresize:true, align: "center" },
            { field: 'realName', title: '姓名',width: 150, align: 'center' },
            { field: 'createUser', title: '创建人',width: 100, align: 'center' },
            { field: 'createTime', title: '创建时间', align: 'center' },
            { field: 'templateCode', title: '模板',hide:true, align: 'center' },
            { title: '操作',  templet: '#approvalUserBar',width: 300, fixed: "right", align: "center" }
        ]]
        ,size:"sm"
        //, skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
    });
    }
    //添加用户
    $(".addNews_btn").click(function () {
        var userId = $(".processId").val();
        var bizId =  $(".id").val();
        layer.confirm('确定添加审批人', { icon: 3, title: '提示信息' }, function (index) {
            httputil.post({
                url:common.fmsPath("/approval/adduser"),
                data:JSON.stringify({data:{userId:userId,bizId:bizId}})
            },function(data){
                tableIns.reload();
            },function(data){
            });
        });

    })
    //列表操作
    table.on('tool(approvalUserLst)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'del') { //删除
            layer.confirm('确定删除此用户吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/approval/deluser"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                },function(data){});
            });
        }
    });

})
