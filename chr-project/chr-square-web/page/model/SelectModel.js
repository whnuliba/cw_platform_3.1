layui.use(['form','layer','httputil','table','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common=layui.common,
        table=layui.table,
        httputil=layui.httputil;
    var paramCode = "FMS_STEP";
    var selects = [];
    form.on('select(useState)', function(data){
    });
    form.on("submit(addSelectModelStepAndParam)",function(data){
        var protect=data.field;
        //console.log(protect);
        let checkParam = checkParamUpLow(protect);
        if(!checkParam){return false;}
        var postData = {
            pp:protect
        }
        var reqData = { data:{
                id:$("#id").val(),
                processId:$("#processId").val(),
                flowDtId:$("#flowDtId").val(),
                processContent:JSON.stringify(postData)
            }
        }
        //console.log(reqData);
        httputil.post({url:common.fmsPath("/process-dts-tmp/add"),data:JSON.stringify(reqData)},function(data){
            layer.alert("保存成功", { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
                layer.closeAll("iframe");
                //刷新父页面
                parent.location.reload();
            });
        },function(err){

        });
        return false;
    });


    function checkParamUpLow(protect) {
        if (parseInt(protect.voltageUp) < parseInt(protect.voltageLow)) {
            layer.msg('电压上限小于电压下限！');
            return false;
        }
        if (parseInt(protect.IRUp) < parseInt(protect.IRLow)) {
            layer.msg('内阻上限小于内阻下限！');
            return false;
        }
        if (parseInt(protect.capacityUp) < parseInt(protect.capacityLow)) {
            layer.msg('容量上限小于容量下限！');
            return false;
        }
        return true;
    }

    httputil.postDaemon({
        url: common.authPath("/sys/get-param-by-code"),
        data: JSON.stringify({data:paramCode})
    },function(data){
        $(data).each(function(i,dd){
            selects.push(dd);
        });
        //检查当前是否已经存在工艺，若存在则回显
        httputil.postDaemon({
            url: common.fmsPath($("#processFlowTmpUri").val()),
            data: JSON.stringify({data:$("#flowDtId").val()})
        },function(data){

            if(typeof data!="undefined" && data)
            {
                var param =  jQuery.parseJSON(data.processContent);
                $("#id").val(data.id);
                if(param){
                    form.val("Select-form-data-role",param.pp);
                }
            }
        },function (d){});
    },function (d){});

    window.checkNum = function(msg) {
        if (msg.val() < 0) {
            layer.msg('输入值小于零,已为您重置为零！');
            msg.val(0)
        }
    }
})