layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil=layui.httputil,
        common=layui.common;
    var id = $("#id").val();
    if(id!=null && id!=""){
        $("#pMenuName").hide();
    }

    if( $("#pid").val()!='#')
    {
        $(".menuGroup").attr("disabled","disabled");
        form.render("select");
    }
    $(".my-cancel").click(function(){
        var index = parent.layer.getFrameIndex(window.name); //先得到当前iframe层的索引
        parent.layer.close(index); //再执行关闭
    });

    form.on("submit(addMenu)",function(data){
        if(typeof data.field.textIcon!="undefined" &&  data.field.textIcon==='')
            data.field.textIcon="&#xe630;";
        // 实际使用时的提交信息
        httputil.post({
            url: common.authPath("/menu/add"),
            data: JSON.stringify({data:data.field})
        },function(data){
            layer.closeAll("iframe");
            //刷新父页面
            parent.location.reload();
        },function(err){});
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