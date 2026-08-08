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
            $(".deviceNo").attr("readonly","readonly")
        httputil.post({url:common.fmsPath("/constant/protocol-type")},function(data){
            $(".protocol").empty();
            $(".protocol").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    $(".protocol").append("<option value='"+da.value+"'>"+da.name+"</option>");
                });
                form.render('select');
                $(".protocol").val($("#protocol1").val());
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
            url: common.fmsPath("/deviceinfo/add"),
            data: JSON.stringify({data:data.field})
        },function(data){
            layer.closeAll("iframe");
            //刷新父页面
            parent.location.reload();
        });
        return false;
    })
    form.verify({
        ipVerify: [
            /^(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])$/
            ,'IP地址不符合规则'
        ]
    });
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