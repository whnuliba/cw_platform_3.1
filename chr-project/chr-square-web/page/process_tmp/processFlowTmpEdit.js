layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;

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