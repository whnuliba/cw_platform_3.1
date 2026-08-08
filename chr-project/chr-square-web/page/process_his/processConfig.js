layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        //$ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;

    var approvalBizCode='BS0001';
    var approvalModel='processapprovalmodel';
    if($("#status").val()==1){
        $("#submitButton").hide();
    }
    if($("#changeType").val()!=0){
          $("#paramChangeApplyBar").hide();
    }
    //获取工序
    httputil.post({
        url:common.fmsPath("/approval/guest/approval-getuser"),data:JSON.stringify({data:approvalBizCode})
    },function(data){
        var userIds = [];

        $(data).each(function(i,da){
            userIds.push(da.userId)
        });

        httputil.postDaemon({
            url:common.authPath("/user/get-all-ids"),data:JSON.stringify({data:userIds})
        },function(data){
            var userIds = [];

            $(data).each(function(i,dd){
                $(".approvalUser").append("<option value='"+dd.id+"'>"+dd.realName+"</option>>")
            });

            form.render('select' );
        });
    });
    //初始化工艺流程
    var setting = {
        view:{
            dblClickExpand: false,//双击节点时，是否自动展开父节点的标识
            showLine: true,//是否显示节点之间的连线
            fontCss:{'color':'black','font-weight':'bold'},//字体样式函数
            selectedMulti: true //设置是否允许同时选中多个节点
        },
        edit: {
            enable: true,
            editNameSelectAll: false,
            showRemoveBtn : false,
            showRenameBtn : false,
            removeTitle : "remove",
            renameTitle : "rename"
        },
        data: {
            simpleData: {
                enable: true,
                idKey: "id",
                pIdKey: "pid",
                rootPId: "0"
            }
        },
        check:{
            //  chkboxType: { "Y": "", "N": "" },
            //chkStyle: "checkbox",//复选框类型
            // enable: true //每个节点上是否显示 CheckBox
        },
        callback: {
            onClick:clickNode
        }
    };
    let ztree = null;
    httputil.postDaemon(
        {url:common.fmsPath("/process-flow-dts-his/guest/get-dts"),
            data: JSON.stringify({data:$("#flowId").val()})
        },function (data){
            $(data).each(function(i,d){
                d["pid"]=d.flowId;
                var sort = d.flowSort<10?'0'+d.flowSort:d.flowSort;
                var st = (d.status==2|| d.status==null)?"":"(跳站)";
                d["name"]="[工序"+sort+"]_"+d.processCode+"_"+d.processName+st;
            });
            var hed = {id:$("#flowId").val(),pid:0,name:$("#flowName").val(),open:true};
            data.splice(0,0,hed);
            ztree =jQuery.fn.zTree.init($("#process_flow_dts"), setting, data);
        });
    form.on("submit(addProcess)",function(data){
        // 实际使用时的提交信息
        httputil.post({
            url: common.fmsPath("/process/add"),
            data: JSON.stringify({data:data.field})
        },function(data){
            layer.closeAll("iframe");
            //刷新父页面
            parent.location.reload();
        });
        return false;
    })
     $("#paramChangeApply").bind("click",function(){
        var flowDtId = $("#flowDtId").val();
         httputil.post({
             url: common.fmsPath("/process-flow/process-flow-change-apply"),
             data: JSON.stringify({data: {bizId:flowDtId,changeType:1}}) //参数变更是1
         },function(data){
             layer.alert("提交完成", { icon: 6 }, function (index) {
                 //关闭当前frame
                 layer.close(index);
                 parent.location.reload();
             });
         },function (err){});
     });
    function clickNode(e,treeId,treeNode){
        if(typeof treeNode.template==="undefined" || treeNode.template==null || treeNode.template==""){
            $("#process-model-content").empty();
            $(".paramChangeApplyBar").hide();
            return;
        }
        if($("#changeType").val()!=0){
            $("#paramChangeApplyBar").hide();
        }else{
            $("#paramChangeApplyBar").show();
        }
        $("#flowDtId").val(treeNode.id);
        $("#processId").val(treeNode.processId);
        $.get(common.modelPath(treeNode.template,"html"),function(result){
            $("#process-model-content").empty().append($(result).html());
            $("#process-model-content").find("form").find("input").each(function (x,y,z) {
                $(this).attr("readonly","readonly");
            })
            $("#process-model-content").find("button").each(function () {
                 $(this).hide();
            })
            form.render('select');
            if($("#status").val()!=0 && $("#status").val()!=4){
                $(".process-flow-save").hide();
            }
            $.get(common.modelPath(treeNode.template,"js"),function(result){
            });
        });
    }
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