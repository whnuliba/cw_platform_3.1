layui.use(['form', 'layedit', 'laydate','form', 'layer', 'table', 'laytpl','httputil','common'], function() {
    var form = layui.form
        , layer = layui.layer
        , layedit = layui.layedit
        , $ = layui.jquery
        , httputil = layui.httputil
        , common = layui.common
        , table = layui.table
        , laydate = layui.laydate;

    //日期
    laydate.render({
        elem: '#date'
    });
    laydate.render({
        elem: '#date1'
    });
    httputil.postDaemon({
        url:common.fmsPath("/process/getall")
    },function(data){
        $(".processId").empty();
        $(".processId").append("<option value=''>当前工序</option>>")
        $(data).each(function(i,da){
            $(".processId").append("<option value='"+da.id+"'>"+da.processName+"</option>>")
        });
        $(".processId").val($(".processCode").val());
        form.render('select' );
    });
    form.on("submit(addCellBind)",function (){
        layer.confirm('你确定要变更电芯工序吗，便跟有风险，操作需谨慎', { icon: 3, title: '提示信息' }, function (index) {
            var cellBarCode = $("#cellBarCode").val();
            var processId = $(".processId").val();
            var reason = $(".reason").val();
            if(processId=="" ||processId==null
                ||cellBarCode=="" ||cellBarCode==null
                ||reason=="" ||reason==null
            )
            {
                layer.alert("输入参数不能为空", { icon: 6 }, function (index) {
                    //关闭当前frame
                    layer.close(index);
                });
                return;
            }
            var req = {cellBarCode:cellBarCode,stopProcessId:processId,reason:reason}
            httputil.post({
                url:common.fmsPath("/cell/cell-filter"),
                data:JSON.stringify({data:req})},function(data){
                parent.location.reload();
            },function(err){
            });
            layer.close(index);
        });
        return false;
    });

});