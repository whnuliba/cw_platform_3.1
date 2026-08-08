layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;

    var tableIns = table.render({
        elem: "#processFlowDts",
        id: 'processFlowDts',
        url:  common.fmsPath("/process-flow-tmp-dts/guest/get-dts"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "count": res.data.total,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                window.location.href = "/page/login/login.html";
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        where:{data:$(".id").val()},
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        rowDrag: {/*trigger: 'row',*/ done: function(obj) {
                // 完成时（松开时）触发
                // 如果拖动前和拖动后无变化，则不会触发此方法
                let arr = [];
                $(obj.cache).each(function(idx,d){
                    arr.push({flowSort:idx+1,id:d.id})
                })
                layer.confirm('你确定需要调整工艺流程吗？', { icon: 3, title: '提示信息' }, function (index) {
                    httputil.post({
                        url:common.fmsPath("/process-flow-tmp-dts/reload-sort"),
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
        cols: [[
            { field: 'id', title: 'id',hide:true, minWidth: 100,width:100, align: "center" },
            { field: 'flowSort', title: '流程', width: 60, align: "center" },
            { field: 'processId', title: '流程编码',width: 200,hide:true, unresize:true, align: "center" },
            { field: 'processCode', title: '流程编码',width: 200, unresize:true, align: "center" },
            { field: 'processName', title: '工序名称',width: 150, align: 'center' },
            { field: 'createUser', title: '创建人',width: 100, align: 'center' },
            { field: 'createTime', title: '创建时间', align: 'center' },
            { field: 'status',title: '跳站',align: 'center',templet:function(d){
                var cbx = " <div class='layui-inline'><input type='checkbox' id='"+d.id+"' status='"+d.status+"' processCode='"+d.processCode+"' name='process-skip'  lay-skin='skip-"+d.processCode+"' lay-filter='process-skip'></div>"
                return cbx;
            }},
            { field: 'templateCode', title: '模板',hide:true, align: 'center' },
            { title: '操作',  templet: '#processFlowDtsListBar',width: 300, fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        ,done:function(res, curr, count){
            soulTable.render(this);
            var chargeStep = res.data;
            $(res.data).each(function(i,dd){
                var status = dd.status;
                var id = dd.id;
                if(status==2)
                  $("#"+id).prop("checked", false);
                if(status==1)
                    $("#"+id).prop("checked", true);
                form.render('checkbox');
            });
        }
    });
    //获取工序
    httputil.post({
        url:common.fmsPath("/process/getall")
    },function(data){
        $(data).each(function(i,da){
            $(".processId").append("<option value='"+da.id+"'>"+da.processName+"</option>>")
        });
        form.render('select' );
    });
    //添加用户
    $(".addNews_btn").click(function () {
       var processId = $(".processId").val();
       var flowId =  $(".id").val();
        layer.confirm('确定要新增工序明细吗？', { icon: 3, title: '提示信息' }, function (index) {
            httputil.postDaemon({
                url:common.fmsPath("/process-flow-tmp-dts/guest/get-max-flowsort"),
                data:JSON.stringify({data:$(".id").val()})
            },function(data){
                httputil.post({
                    url:common.fmsPath("/process-flow-tmp-dts/add"),
                    data:JSON.stringify({data:{processId:processId,flowId:flowId,status:2,flowSort:parseInt(data)+1}})
                },function(data){
                    layer.close(index);
                    tableIns.reload();
                },function(err){
                });
            },function(data){

            });
        });

    })
    form.on('checkbox(process-skip)', function(data){
        var vl = $(data.elem).attr("id");
        var processCode = $(data.elem).attr("processCode");
        var state = $(data.elem).attr("status");
        layer.confirm('你确定要跳过次工序吗，跳过后，改工序将不会再过站？', { icon: 3, title: '提示信息' }, function (index) {
            var status = 1;
            if(!data.elem.checked){
                status = 2;
            }
            if(data.elem.checked)
                status=1;
            var skipProcess = {
                id:vl,
                status:status,
                state:state
            }
            httputil.post({
                url:common.fmsPath("/process-flow-tmp-dts/flow-skip-process"),
                data:JSON.stringify({data:skipProcess})
            },function(data){
                layer.close(index);
            },function(data){
                 if(state==2){
                     $("#"+vl).prop("checked", false);
                     form.render('checkbox');
                 }
                if(state==1){
                    $("#"+vl).prop("checked", true);
                    form.render('checkbox');
                }
                layer.close(index);
            });
        },function(){
            if(state==2)
                $("#"+vl).prop("checked", false);
            if(state==1)
                $("#"+vl).prop("checked", true);
            form.render('checkbox');
        });
    })
    //添加用户
    function processConfig(edit) {
        var index = layui.layer.open({
            area:['1024px','600px'],
            fix: false, //不固定
            //maxmin: true,
            shadeClose: true,
            title: "添加工序",
            type: 2,
            content: "processConfig.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".processId").val(edit.processId);
                    body.find(".flowId").val(edit.processId);
                    body.find(".processCode").val(edit.processCode);
                    body.find(".templateCode").val(edit.templateCode);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }

    //批量删除
    $(".delAll_btn").click(function () {
        $(".flowCode").val('');
        $(".flowName").val('');
        $(".useState").val('');
    })
    //列表操作
    table.on('tool(processFlowDts)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        }
        else if (layEvent==='processArg'){
            processConfig(data);
        }
        else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此流程吗？已经配置的工艺参数将会被一起删除！请谨慎', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/process-flow-tmp-dts/del"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                },function(data){});
            });
        }
    });

})
