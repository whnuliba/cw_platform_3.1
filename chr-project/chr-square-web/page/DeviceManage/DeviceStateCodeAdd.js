layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;
    init();
    function init(){
        var id = $(".id").val();
        httputil.post({url:common.fmsPath("/deviceinfo/getalldeviceinfo")},function (data) {
            $(".deviceNo").empty();
            $(".deviceNo").append("<option id=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    $(".deviceNo").append("<option id='"+da.id+"'>"+da.deviceNo+"</option>");
                });
                form.render('select');
                $(".deviceNo").val($("#deviceNo1").val());
                form.render('select');
            }
        },function(data){
            layer.alert("类型初始化失败:"+data.data||data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });

        httputil.post({url:common.fmsPath("/constant/device-state-type")},function(data){
            $(".deviceState").empty();
            $(".deviceState").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    $(".deviceState").append("<option value='"+da.value+"'>"+da.name+"</option>");
                });
                form.render('select');
                $(".deviceState").val($("#deviceState1").val());
                form.render('select');
            }
        },function(data){
            layer.alert("类型初始化失败:"+data.data||data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }
    form.on('select(deviceNo)', function(data) {
        $(".deviceId").val($(".deviceNo option:selected").attr("id"));

        });
    form.on("submit(addTool)",function(data){
        // 实际使用时的提交信息
        httputil.post({
            url: common.fmsPath("/devicestatecode/add"),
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