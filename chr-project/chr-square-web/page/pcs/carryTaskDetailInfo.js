layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;


    var taskGroupId = $("#taskGroupId").val();

    var tableIns = table.render({
        elem: "#carryTaskDetailInfoList",
        url:  common.wcsPath("/carrytaskinfo/guest/getcarrytaskpostdetail"),
        method: "post",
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
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                common.reloadLoginPage();
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",

        where: {
            data: taskGroupId
        },
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        cols: [[
            {field:'index', title: '序号', width: 60,align: "center", templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'detailId', title: 'detailId',hide:true, minWidth: 100, align: "center" },
            { field: 'groupId', title: 'groupId',hide:true, align: 'center' },
            { field: 'taskSortNum', title: '任务序号', minWidth: 100, align: "center" },
            { field: 'taskNum', title: '任务号', align: 'center' ,width:200},
            { field: 'carryType', title: '搬运类型', align: 'center' ,width:200},
            { field: 'carryPriority', title: '优先级', align: 'center' },
            { field: 'taskState', title: '任务状态', align: 'center' },
            { field: 'cmdType', title: '指令类型', align: 'center' },
            { field: 'forkNum', title: '使用货叉', align: 'center' },
            { field: 'fromLocType', title: '起始位置类型', align: 'center' },
            { field: 'fromLocCtrlCode', title: '起始位置调度号', align: 'center' },
            { field: 'toLocType', title: '目标位置类型', align: 'center' },
            { field: 'toLocCtrlCode', title: '目标位置调度号', align: 'center' },
            { field: 'fork1TaskId', title: '温度', align: 'center' ,hide:true},
            { field: 'fork2TaskId', title: '序列', align: 'center',hide:true },
            { field: 'fork1StateBefore', title: '1叉执行前', align: 'center' },
            { field: 'fork2StateBefore', title: '2叉执行前', align: 'center' },
            { field: 'fork1StateAfter', title: '1叉完成后', align: 'center' },
            { field: 'fork2StateAfter', title: '2叉完成后', align: 'center' },
            { field: 'postState', title: '下达状态', align: 'center' },
            { field: 'postCount', title: '下达次数', align: 'center' },
            { field: 'execState', title: '执行状态', align: 'center' },
            { field: 'createTime', title: '创建时间', align: 'center',width:200 },
            { field: 'postTime', title: '下达时间', align: 'center' ,width:200},
            { field: 'finishTime', title: '完成时间', align: 'center',width:200 },
            { title: '操作', minWidth: 175, templet: '#carryTaskDetailInfoListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit:24 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            where: {
                data: cellId
            }
        },'data')
    });
    function finish(edit){
        layer.confirm('是否确认取消任务？', {
            btn: ['确认', '取消'], //可以无限个按钮
        }, function(index, layero){
            httputil.post({
                url: common.wcsPath("/carrytaskinfo/guest/FinishTaskDetail"),
                data: JSON.stringify({
                    id:edit['detailId'],
                })
            },function(data){
                if(data === null || data === '' ){
                    layer.closeAll("iframe");
                    //刷新父页面
                    parent.location.reload();
                }else {
                    layer.alert("修改失败！  -  " + data)
                }

            },function(err){

            });
        }, function(index, layero){

        });
    }

    function rePost(edit){
        layer.confirm('是否确认取消任务？', {
            btn: ['确认', '取消'], //可以无限个按钮
        }, function(index, layero){
            httputil.post({
                url: common.wcsPath("/carrytaskinfo/guest/RePostTaskDetail"),
                data: JSON.stringify({
                    id:edit['detailId'],
                })
            },function(data){
                if(data === null || data === '' ){
                    layer.closeAll("iframe");
                    //刷新父页面
                    parent.location.reload();
                }else {
                    layer.alert("修改失败！  -  " + data)
                }

            },function(err){

            });
        }, function(index, layero){

        });
    }
    //列表操作
    table.on('tool(carryTaskDetailInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'finish')
        {
            finish(data);
        }else if(layEvent == 'rePost')
        {
            rePost(data);
        }
    });

})
