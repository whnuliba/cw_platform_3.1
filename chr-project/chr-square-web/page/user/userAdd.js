layui.use(['form','layer','httputil'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil=layui.httputil;

    form.on("submit(addUser)",function(data){

        // 实际使用时的提交信息
        if(data.field.password!=data.field.password1)
        {
            layer.alert("输入密码不一致", { icon: 6 }, function (index) {
                layer.close(index);
            });
        }
        httputil.post({
            url: '/c-mes-auth/user/add',
            data: JSON.stringify({data:data.field})
        },function(data){
            layer.closeAll("iframe");
            //刷新父页面
            parent.location.reload();
        });
        return false;
    })

    //格式化时间
    function filterTime(val){
        if(val < 10){
            return "0" + val;
        }else{
            return val;
        }
    }
    //定时发布
    var time = new Date();
    var submitTime = time.getFullYear()+'-'+filterTime(time.getMonth()+1)+'-'+filterTime(time.getDate())+' '+filterTime(time.getHours())+':'+filterTime(time.getMinutes())+':'+filterTime(time.getSeconds());

})