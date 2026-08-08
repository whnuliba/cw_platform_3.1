layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;
    init();
    function init(){
        var id = $(".id").val();
        if(id!=null && id!='')
            $(".trayNo").attr("readonly","readonly")
        httputil.post({url:common.fmsPath("/constant/tool-type")},function(data){
            $(".trayType").empty();
            $(".trayType").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    $(".trayType").append("<option value='"+da.value+"'>"+da.name+"</option>");
                });
                form.render('select');
                $(".trayType").val($("#trayType1").val());
                form.render('select');
            }
        },function(data){
            layer.alert("类型初始化失败:"+data.data||data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }


    form.on("submit(addTool)",function(data){
        // 实际使用时的提交信息
        httputil.post({
            url: common.fmsPath("/tool/add"),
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