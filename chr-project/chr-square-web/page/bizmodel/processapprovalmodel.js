layui.use(['form','layer','httputil','common'],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        //$ = layui.jquery,
        common=layui.common,
        httputil=layui.httputil;

    var approvalBizCode='BS0001';
    $("#processFlowTmpUri").val("/process-dts-tmp/guest/get-dts");
    //获取工序
    /*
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
    */



    $("#approvalUser").click(function(e){
        var status=$("#approvalStatus").val();
        var bizId=$("#flowId").val();
        var req = {
            flowId:$("#sourceId").val(),
            bizId:$("#bizId").val(),
            status:status
        }
        layer.confirm('确定提交此流程吗？', { icon: 3, title: '提示信息' }, function (index) {
            httputil.postDaemon({
                url:common.fmsPath("/process-flow-tmp/process-flow-approval-sb"),data:JSON.stringify({data:req})
            },function(data){
                layer.alert("提交完成", { icon: 6 }, function (index) {
                    //关闭当前frame
                    layer.close(index);
                    parent.location.reload();
                });
            },function (err){
                layer.alert("提交失败", { icon: 6 }, function (index) {
                    //关闭当前frame
                    layer.close(index);
                });
            });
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
    httputil.post({
        url:common.fmsPath("/process-flow-tmp/guest/process-flow-by-id"),data:JSON.stringify({data:$("#sourceId").val()})
    },function(data){
      if(data){
          $("#flowCode").val(data.flowCode);
          $("#flowName").val(data.flowName);
          $("#flowId").val(data.id);
          loadProcess();
      }
    },function(err){

    });
    let ztree = null;
    function loadProcess(){
        httputil.postDaemon(
            {url:common.fmsPath("/process-flow-tmp-dts/guest/get-dts"),
                data: JSON.stringify({data:$("#flowId").val()})
            },function (data){
                $(data).each(function(i,d){
                    d["pid"]=d.flowId;
                    var sort = d.flowSort<10?'0'+d.flowSort:d.flowSort;
                    d["name"]="[工序"+sort+"]_"+d.processCode+"_"+d.processName;

                });
                var hed = {id:$("#flowId").val(),pid:0,name:$("#flowName").val(),open:true};
                data.splice(0,0,hed);
                ztree =jQuery.fn.zTree.init($("#process_flow_dts"), setting, data);
            });
    }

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


    function clickNode(e,treeId,treeNode){
        if(typeof treeNode.template==="undefined" || treeNode.template==null || treeNode.template==""){
            $("#process-model-content").empty()
            return;
        }
        $("#flowDtId").val(treeNode.id);
        $("#processId").val(treeNode.processId);
        $.get(common.modelPath(treeNode.template,"html"),function(result){
            $("#process-model-content").empty().append($(result).html());
            form.render('select');
            $(".process-flow-save").hide();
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