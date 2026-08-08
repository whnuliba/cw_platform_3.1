layui.use(['form','layer','laydate','table','laytpl','httputil'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        laydate = layui.laydate,
        laytpl = layui.laytpl,
        httputil=layui.httputil,
        table = layui.table;
    var currentUser =layui.data("currentUser").currentUserInfo || "匿名用户";
    $(".userName").val(currentUser.username);
    //添加验证规则
    form.verify({
        newPwd : function(value, item){
            if(value.length < 6){
                return "密码长度不能小于6位";
            }
        },
        confirmPwd : function(value, item){
            if($("#newPassword0").val()!=value){
                return "两次输入密码不一致，请重新输入！";
            }
            if($("#password").val()==value){
                return "新密码和旧密码不能一样！";
            }
        }
    })

    form.on("submit(changePwd)",function(data){
        httputil.post({
            url: '/c-mes-auth/user/update-pwd',
            data: JSON.stringify({data:data.field})
        },function(data){
            window.sessionStorage.clear();
            window.localStorage.clear();
            parent.location.reload();
        },function(data){

        });
        return false;
    })

    //控制表格编辑时文本的位置【跟随渲染时的位置】
    $("body").on("click",".layui-table-body.layui-table-main tbody tr td",function(){
        $(this).find(".layui-table-edit").addClass("layui-"+$(this).attr("align"));
    });

})