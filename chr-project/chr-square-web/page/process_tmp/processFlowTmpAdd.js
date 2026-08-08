layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;


    //出事化电芯类型
    init();
    function init(){
        var id = $(".id").val();
        if(id!=null && id!='')
            $(".flowCode").attr("readonly","readonly")
        httputil.post({url:common.fmsPath("/cell-type/guest/getall")},function(data){
            $(".cellId").empty();
            $(".cellId").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    console.log(da);
                    $(".cellId").append("<option value='"+da.id+"'>"+da.cellTypeName+"</option>");
                });
                form.render('select' );
            }
        },function(data){
            layer.alert("类型初始化失败:"+data.data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }

    form.on("submit(addProcess)",function(data){
        // 实际使用时的提交信息
        httputil.post({
            url: common.fmsPath("/process-flow-tmp/addflow"),
            data: JSON.stringify({data:data.field})
        },function(data){
            layer.closeAll("iframe");
            //刷新父页面
            parent.location.reload();
        },function(data){
            layer.alert("保存失败:"+data.data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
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