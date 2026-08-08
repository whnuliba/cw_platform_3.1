layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        laytpl = layui.laytpl,
        tree = layui.tree,
        //$ = layui.jquery,
        table = layui.table,
        httputil = layui.httputil,
        common = layui.common;
    //初始化父节点ID
    $(".my-cancel").click(function(){
        var index = parent.layer.getFrameIndex(window.name); //先得到当前iframe层的索引
        parent.layer.close(index); //再执行关闭
    });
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
            beforeRemove:beforeRemove,//点击删除时触发，用来提示用户是否确定删除（可以根据返回值 true|false 确定是否可以删除）
            beforeEditName: beforeEditName,//点击编辑时触发，用来判断该节点是否能编辑
            beforeRename:beforeRename,//编辑结束时触发，用来验证输入的数据是否符合要求(也是根据返回值 true|false 确定是否可以编辑完成)
            onRemove:onRemove,//(beforeRemove返回true之后可以进行onRemove)删除节点后触发，用户后台操作
            onRename:onRename,//编辑后触发，用于操作后台
            onClick:clickNode//点击节点触发的事件
            //beforeExpand:zTreeBeforeExpand, // 用于捕获父节点展开之前的事件回调函数，并且根据返回值确定是否允许展开操作

        }
    };
    let ztree = null;
    httputil.postDaemon({url:common.authPath("/role/func")},function (data){
        $(data).each(function(i,d){
            d["name"]=d.funcName;
            if(d.pid=="#" || d.pid=='0') d["open"]=true;
            d["check"]=true;
        });
        ztree =$.fn.zTree.init($("#funcInfo"), setting, data);
        //获取当前已经保存的权限
        var roleId = $("#roleId").val();
        httputil.postDaemon({url:common.authPath("/role/func_by_roleid"),data:JSON.stringify({data:roleId})},function(_data){
               if(typeof _data==="undefined" || typeof _data !="object")
                   return ;
              let treeObj = $.fn.zTree.getZTreeObj("funcInfo");
               $(_data).each(function(i,d){
                   var node = treeObj.getNodeByParam("id",d.funcId);
                   if(node !=null)
                      treeObj.checkNode(node, true, true );
               });
            }
        );

        // let treeObj = $.fn.zTree.getZTreeObj("funcInfo");
        // let node =treeObj.getNodes();
        // var nodes = treeObj.getCheckedNodes();
        // for (var i=0, l=nodes.length; i < l; i++) {
        //     treeObj.checkNode(nodes[i], true, true,true );
        // }
        // var nodess = treeObj.getNodeByParam("id","d31ed251181b4dd096de9662d066c046");
        // treeObj.checkNode(nodess, true, true );
        // //treeObj.checkAllNodes(true);
        // var nodes = treeObj.getCheckedNodes();
        // console.dir(nodes);
       // checkMaterial(ztree);
    });
    $("#save_btn").click(function(){
        var roleId = $("#roleId").val();
        let treeObj = $.fn.zTree.getZTreeObj("funcInfo");
        var nodes = treeObj.getCheckedNodes();
        var roleFuncs = [];
        $(nodes).each(function(i,d){
             var func = {funcId:d.id,roleId:roleId};
            roleFuncs.push(func);
        });
        httputil.postDaemon({url:common.authPath("/role/batch_save_func"),data:JSON.stringify({data:roleFuncs})},function (data){
            layer.alert("权限提交成功", { icon: 6 }, function (index) {
                layer.close(index);
                var _index = parent.layer.getFrameIndex(window.name); //先得到当前iframe层的索引
                parent.layer.close(_index); //再执行关闭
            });
        });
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

    function showCode(str) {
        var code = $("#code");
        code.empty();
        for (var i=0, l=str.length; i<l; i++) {
            code.append("<li>"+str[i]+"</li>");
        }
    }
    //选中节点
    // function checkMaterial(treeObj){
    //     var ret = getRoleMenuList(id)
    //    // var treeObj = $.fn.zTree.getZTreeObj("ztree");
    //     if(ret !='' && ret.length>0){
    //         var nodes = treeObj.getNodes();//获取所有子节点
    //         for(var i = 0; i < ret.length; i++){
    //             //通过id查找节点
    //             var node = treeObj.getNodeByParam("classId",ret[i].id,null);
    //             //先判断节点是否为空
    //             if(node !=null){
    //                 //选中该节点
    //                 treeObj.checkNode(node,true,true);
    //                 //获取该节点父节点
    //                 var parent = node.getParentNode();
    //                 if(!parent.open){//如果父节点没有展开则展开父节点
    //                     treeObj.expandNode(parent,true,true);
    //                 }
    //             }
    //         }
    //     }
    // }
    /**
     * 添加节点
     * @param obj
     */
    function addZTreeNode(obj) {
        var treeObj = $.fn.zTree.getZTreeObj("regionZTree");
        var parentZNode = treeObj.getSelectedNodes(); //获取父节点
        var newNode = obj;
        newNode.nodeFlg = 1;  // 可以自定义节点标识
        newNode = treeObj.addNodes(parentZNode[0], newNode,true);
    }
    /**
     * 修改子节点
     * @param obj
     */
    function editZTreeNode(obj) {
        var zTree = $.fn.zTree.getZTreeObj("regionZTree");
        var nodes = zTree.getSelectedNodes();
        for(var i = 0;i<nodes.length;i++)
        {
            nodes[i].name = obj;
            zTree.updateNode(nodes[i]);
        }
    }

    /**
     *  删除子节点 --选中节点
     * @param obj
     */
    function removeZTreeNodeBySelect() {
        var zTree = $.fn.zTree.getZTreeObj("regionZTree");
        var nodes = zTree.getSelectedNodes(); //获取选中节点
        for (var i=0;i<nodes.length; i++) {
            zTree.removeNode(nodes[i]);
        }
    }

    /**
     *  删除子节点 --勾选节点
     * @param obj
     */
    function removeZTreeNodeByChecked() {
        var zTree = $.fn.zTree.getZTreeObj("regionZTree");
        var nodes =  zTree.getCheckedNodes(true); //获取勾选节点
        for (var i=0;i<nodes.length; i++) {
            zTree.removeNode(nodes[i]);
        }
    }

    /**
     *  根据节点id 批量删除子节点
     * @param obj
     */
    function removeZTreeNodebPi(obj) {
        var idnodes = obj.split(",");
        var zTree = $.fn.zTree.getZTreeObj("regionZTree");
        var nodes = zTree.getSelectedNodes();
        for (var i=0;i<nodes.length; i++) {
            var nodes = zTree.getNodeByParam("id", nodes[i]);
            zTree.removeNode(nodes);
        }
    }
    /**
     * 选择节点
     * @param obj
     */
    function selectzTreeNode(obj) {
        var zTree = $.fn.zTree.getZTreeObj("regionZTree");
        var node = zTree.getNodeByParam("id",obj);
        if(node!=null) {
            zTree.selectNode(node, true);//指定选中ID的节点
        }
    }
    function beforeRemove(e,treeId,treeNode){
        return confirm("你确定要删除吗？");
    }
    function onRemove(e,treeId,treeNode){
        if(treeNode.isParent){
            var childNodes = zTree.removeChildNodes(treeNode);
            var paramsArray = new Array();
            for(var i = 0; i < childNodes.length; i++){
                paramsArray.push(childNodes[i].id);
            }
            alert("删除父节点的id为："+treeNode.id+"\r\n他的孩子节点有："+paramsArray.join(","));
            return;
        }
        alert("你点击要删除的节点的名称为："+treeNode.name+"\r\n"+"节点id为："+treeNode.id);
    }
    function beforeEditName(treeId,treeNode){
        /* if(treeNode.isParent){
            alert("不准编辑非叶子节点！");
            return false;
        } */
        return true;
    }
    function beforeRename(treeId,treeNode,newName,isCancel){
        if(newName.length < 3){
            alert("名称不能少于3个字符！");
            return false;
        }
        return true;
    }
    function onRename(e,treeId,treeNode,isCancel){
        alert("修改节点的id为："+treeNode.id+"\n修改后的名称为："+treeNode.name);
    }
    function beforeDrag(treeId,treeNodes){
        return false;
    }
    var newCount = 1;
    function addHoverDom(treeId,treeNode){
        var sObj = $("#" + treeNode.tId + "_span");
        if (treeNode.editNameFlag || $("#addBtn_"+treeNode.tId).length>0) return;
        var addStr = "<span class='button add' id='addBtn_" + treeNode.tId
            + "' title='添加子节点' onfocus='this.blur();'></span>";
        sObj.after(addStr);
        var btn = $("#addBtn_"+treeNode.tId);
        if (btn) btn.bind("click", function(){
            //在这里向后台发送请求保存一个新建的叶子节点，父id为treeNode.id,让后将下面的100+newCount换成返回的id
            //zTree.addNodes(treeNode, {id:(100 + newCount), pId:treeNode.id, name:"新建节点" + (newCount++)});
            alert("开始添加节点")
            return false;
        });
    }
    function removeHoverDom(treeId,treeNode){
        $("#addBtn_"+treeNode.tId).unbind().remove();
    }
})



// layui.use(['tree', 'util'], function() {
//     var tree = layui.tree;
//     var util = layui.util;
//     tree.render({
//         elem: '#dept_tree',
//         data: getData(),
//         id: 'treeId',
//         showCheckbox: true,     //是否显示复选框
//         onlyIconControl: true
//     });
// });
//
// function getData(){
//     var data = [];
//     $.ajax({
//         url: "dept/treeload",    //后台数据请求地址
//         type: "post",
//         async:false,
//         success: function(resut){
//             data = resut;
//         }
//     });
//     return data;

