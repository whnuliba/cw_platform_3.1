layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        laytpl = layui.laytpl,
        tree = layui.tree,
        //$ = layui.jquery,
        table = layui.table,
        httputil = layui.httputil,
        common = layui.common;
    $(".my-cancel").click(function(){
        var index = parent.layer.getFrameIndex(window.name); //先得到当前iframe层的索引
        parent.layer.close(index); //再执行关闭
    });
    //初始化父节点ID
    $(".pid").val("#");
    var setting = {
        view:{
            dblClickExpand: false,//双击节点时，是否自动展开父节点的标识
            showLine: true,//是否显示节点之间的连线
            fontCss:{'color':'black','font-weight':'bold'},//字体样式函数
            selectedMulti: true //设置是否允许同时选中多个节点
        },
        edit: {
            enable: true,
            editNameSelectAll: true,
            showRemoveBtn : true,
            showRenameBtn : true,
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
            chkboxType: { "Y": "p", "N": "s" },
            autoCheckTrigger: true,
            chkStyle: "checkbox",//复选框类型
            enable: true //每个节点上是否显示 CheckBox
        },
        callback: {
            beforeDrag: beforeDrag,
            onClick:clickNode//点击节点触发的事件

        }
    };
    let ztree = null;
    httputil.postDaemon({url:common.authPath("/role/role_all")},function (data){
        $(data).each(function(i,d){
            d["name"]=d.roleName;
            d["open"]=true;
            d["check"]=true;
        });
        ztree =$.fn.zTree.init($("#roleInfo"), setting, data);
        //获取当前已经保存的权限
        var userId = $("#userId").val();
        var roleId = $("#roleId").val()||"";
        var roleIds = roleId.split(',');
        let treeObj = $.fn.zTree.getZTreeObj("roleInfo");
        $(roleIds).each(function(i,da){
            var node = treeObj.getNodeByParam("id",da);
            if(node!=null)
               treeObj.checkNode(node, true, true );
        });
    });
    $("#save_btn").click(function(){
        var userId = $("#userId").val();
        let treeObj = $.fn.zTree.getZTreeObj("roleInfo");
        var nodes = treeObj.getCheckedNodes();
        var userRoles = [];
        $(nodes).each(function(i,d){
            var userRole = {roleId:d.id,userId:userId};
            userRoles.push(userRole);
        });
        httputil.post({url:common.authPath("/user/batch_save_user_role"),data:JSON.stringify({data:userRoles})},function (data){
            layer.alert("用户角色提交成功", { icon: 6 }, function (index) {
                layer.close(index);
                layer.closeAll("iframe");
                //刷新父页面
                parent.location.reload();
            },function (d){
            });
        },function(d){});
    });
    function clickNode(e,treeId,treeNode){
        $("#pid").val(treeNode.id);
        $("#pidName").val(treeNode.name);
        tableIns.reload({
            where: {"data":treeNode.id}
        }, 'data');
    }
    function beforeDrag(treeId, treeNodes) {
        return true;
    }

})
