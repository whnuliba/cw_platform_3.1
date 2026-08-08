layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        laytpl = layui.laytpl,
        tree = layui.tree,
        //$ = layui.jquery,
        table = layui.table,
        soulTable=layui.soulTable,
        httputil = layui.httputil,
        common = layui.common;

    var tableIns = table.render({
        elem: "#menuList",
        url: common.authPath("/menu/pid"),
        method: "post",
        where :{data:"#"},
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝", { icon: 6 });
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        rowDrag: {/*trigger: 'row',*/ done: function(obj) {
                // 完成时（松开时）触发
                let arr = [];
                $(obj.cache).each(function(idx,d){
                    arr.push({sort:idx+1,id:d.id})
                })
                layer.confirm('你确定需要调整菜单顺序吗？', { icon: 3, title: '提示信息' }, function (index) {
                    httputil.post({
                        url:common.authPath("/menu/menu-sort"),
                        data:JSON.stringify({data:arr})
                    },function(data){
                        location.reload();
                    },function(data){
                        location.reload();
                    });
                },function(){
                    location.reload();
                });
            }, numbers: false},
        contentType: "application/json",
        cols: [[
            { type: "checkbox", fixed: "left", width: 50 },
            { field: 'menuName', title: '菜单名称', minWidth: 100, align: "center" },
            { field: 'menuCode', title: '菜单编码', align: 'center' },
            { field: 'menuRoute', title: '路由', align: 'center' },
            { field: 'href', title: 'URL', align: 'center' },
            { field: 'component', title: '组件', align: 'center' },
            { field: 'sort', title: '排序号', align: 'center' },
            { field: 'menuGroup', title: '所属组', align: 'center' },
            {
                field: 'status', title: '使用状态', align: 'center', templet: function (d) {
                    return d.status == "0" ? "禁用" : "启用";
                }
            },
            {
                field: 'MenuType', title: '菜单类型', align: 'center', templet: function (d) {
                    if(d.menuType == 0) return "目录菜单";
                    if(d.menuType == 1) return "功能菜单";
                    if(d.menuType == 2) return "菜单组";
                    return d.menuType;
                }
            },
            { title: '操作', minWidth: 175, templet: '#userListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        ,done:function(){
            soulTable.render(this);
        }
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
            editNameSelectAll: false,
            showRemoveBtn : false,
            showRenameBtn : false,
            removeTitle : "remove",
            renameTitle : "rename",
            drag: {
                isCopy: false,//所有操作都是move
                isMove: true,
                prev: true,
                next: true,
                inner: true
            }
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
            beforeDrag: beforeDrag,
            onDrop:zTreeOnDrop,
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
    httputil.postDaemon({url:common.authPath("/menu/tree")},function (data){
    $(data).each(function(i,d){
        d["name"]=d.menuName;
       // if(d.id=="#")
        //d["open"]=true;
        if(d.id==='#') d["open"]=true;
    });
        ztree =jQuery.fn.zTree.init($("#menuInfo"), setting, data);
    });

    function clickNode(e,treeId,treeNode){
        $("#pid").val(treeNode.id);
        $("#pidName").val(treeNode.name);
        $("#menuGroup").val(treeNode.menuGroup);
        tableIns.reload({
            where: {"data":treeNode.id}
        }, 'data');
    }

    function showCode(str) {
        var code = $("#code");
        code.empty();
        for (var i=0, l=str.length; i<l; i++) {
            code.append("<li>"+str[i]+"</li>");
        }
    }

    /**
     * 添加菜单
     */
    function addMenu(edit) {
        var index = layui.layer.open({
            title: "添加菜单",
            type: 2,
            area:['1024px','600px'],
            content: "menuAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if(!edit){
                    body.find(".pid").val($(".pid").val());
                    body.find(".pidName").text($(".pidName").val());
                    body.find(".menuGroup").val($(".menuGroup").val());
                }
                if (edit) {
                    body.find(".id").val(edit.id);  //pid
                    body.find(".pid").val(edit.pid);  //pid
                    body.find(".menuName").val(edit.menuName);  //登录名
                    body.find(".menuCode").val(edit.menuCode);  //邮箱
                    body.find(".menuRoute").val(edit.menuRoute);  //密码
                    body.find(".href").val(edit.href);  //密码
                    body.find(".component").val(edit.component);  //密码
                    body.find(".sort").val(edit.sort);  //密码确认
                    body.find(".textIcon").val(edit.textIcon);  //密码确认
                    body.find(".status").val(edit.status);    //用户状态
                    body.find(".menuType").val(edit.menuType);    //用户状态
                    body.find(".menuGroup").val(edit.menuGroup);    //用户状态
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).bind("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }
    $(".addNews_btn").click(function () {
        if($(".pid").val()==='' || $(".pidName").val()==='')
        {
            layer.alert("请先选中一个目录", { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
            return false;
        }
        addMenu();
    })

    //列表操作
    table.on('tool(menuList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addMenu(data);
        } else if (layEvent === 'func') { //打开功能
            funcEdit(data);
        } else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此菜单及子菜单？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.authPath("/menu/menu_del"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    location.reload();
                });
                tableIns.reload();
                layer.close(index);
                // })
            });
        }
    });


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
        if(treeNodes.length>0){
            for (var i in treeNodes){
                if(treeNodes[i].menuType==2 )
                {
                    layer.alert("不能移动组目录", { icon: 6 }, function (index) {
                        //关闭当前frame
                        layer.close(index);
                        //location.reload();
                    });
                    return false;
                }
            }
        }
        return true;
    }
    function zTreeOnDrop(event, treeId, treeNodes, targetNode, moveType) {
        var org = [];
        if(treeNodes.length>0){
            // for (var i in treeNodes){
            //     if(treeNodes[i].menuType==2 )
            //     {
            //         layer.alert("不能移动组目录", { icon: 6 }, function (index) {
            //             //关闭当前frame
            //             layer.close(index);
            //             location.reload();
            //         },function (index){
            //             layer.close(index);
            //             location.reload();
            //         });
            //         return false;
            //     }
            // }
            org =treeNodes.map(c=>c.id);
        }
        var args = {pid:targetNode.id,menuGroup:targetNode.menuGroup,id:org}

        layer.confirm('你确定要调整当前目录吗？', { icon: 3, title: '提示信息' }, function (index) {
            httputil.post({url:common.authPath("/menu/reload-dir"),data:JSON.stringify({data:args})},function(data){
            },function (err){
                location.reload();
            });
            tableIns.reload();
            layer.close(index);
        },function(index){
            location.reload();
            tableIns.reload();
            layer.close(index);
        });
    };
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

